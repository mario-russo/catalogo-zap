package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.vo.IdempotencyKey;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.OrderEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class OrderRepositoryAdapter implements OrderRepository {

    @Inject
    EntityManager em;

    @Override
    public Order save(Order order) {
        OrderEntity existing = em.find(OrderEntity.class, order.getId());
        if (existing == null) {
            OrderEntity entity = PersistenceMapper.toNewEntity(order);
            em.persist(entity);
            em.flush();
            return PersistenceMapper.toDomain(entity);
        }
        existing.status = order.getStatus();
        em.flush();
        return findById(existing.id).orElseThrow();
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return em.createQuery(
                        "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items WHERE o.id = :id",
                        OrderEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public void lockIdempotencyKey(UUID storeId, IdempotencyKey idempotencyKey) {
        String lockKey = storeId + ":" + idempotencyKey.value();
        em.createNativeQuery(
                        "SELECT 1 FROM (SELECT pg_advisory_xact_lock(hashtextextended(:lockKey, 0))) AS t",
                        Integer.class)
                .setParameter("lockKey", lockKey)
                .getSingleResult();
    }

    @Override
    public Optional<Order> findByStoreIdAndIdempotencyKey(UUID storeId, IdempotencyKey idempotencyKey) {
        return em.createQuery(
                        "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items " +
                                "WHERE o.storeId = :storeId AND o.idempotencyKey = :idempotencyKey",
                        OrderEntity.class)
                .setParameter("storeId", storeId)
                .setParameter("idempotencyKey", idempotencyKey.value())
                .getResultStream()
                .findFirst()
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public long nextOrderCodeForStore(UUID storeId) {
        Long seq = em.createNativeQuery(
                        "UPDATE stores SET order_seq = order_seq + 1 WHERE id = :storeId RETURNING order_seq",
                        Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();
        return seq;
    }

    @Override
    public PageResult<Order> findPageByStore(UUID storeId, OrderStatus status, PageQuery pageQuery) {
        String where = status == null
                ? " WHERE o.storeId = :storeId"
                : " WHERE o.storeId = :storeId AND o.status = :status";

        TypedQuery<Long> countQuery = em.createQuery("SELECT COUNT(o) FROM OrderEntity o" + where, Long.class)
                .setParameter("storeId", storeId);
        if (status != null) {
            countQuery.setParameter("status", status);
        }
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return PageResult.of(List.of(), pageQuery, 0);
        }

        // Two-step fetch: paginate IDs via index first, then JOIN FETCH items (zero N+1, zero in-memory paging)
        TypedQuery<UUID> idQuery = em.createQuery(
                        "SELECT o.id FROM OrderEntity o" + where + " ORDER BY o.createdAt DESC, o.code DESC",
                        UUID.class)
                .setParameter("storeId", storeId);
        if (status != null) {
            idQuery.setParameter("status", status);
        }
        idQuery.setFirstResult(pageQuery.offset());
        idQuery.setMaxResults(pageQuery.size());

        List<UUID> pageIds = idQuery.getResultList();
        if (pageIds.isEmpty()) {
            return PageResult.of(List.of(), pageQuery, total);
        }

        List<Order> orders = em.createQuery(
                        "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items " +
                                "WHERE o.id IN :ids ORDER BY o.createdAt DESC, o.code DESC",
                        OrderEntity.class)
                .setParameter("ids", pageIds)
                .getResultList()
                .stream()
                .map(PersistenceMapper::toDomain)
                .toList();

        return PageResult.of(orders, pageQuery, total);
    }

    @Override
    public DashboardMetrics getDashboardMetrics(UUID storeId, Instant todayStart, Instant monthStart) {
        Object[] orderRow = em.createNativeQuery("""
                        SELECT
                            COUNT(*) FILTER (WHERE created_at >= :todayStart AND status <> 'CANCELED') AS orders_today,
                            COUNT(*) FILTER (WHERE created_at >= :monthStart AND status <> 'CANCELED') AS orders_month,
                            COALESCE(SUM(total_cents) FILTER (WHERE created_at >= :todayStart AND status <> 'CANCELED'), 0) AS rev_today,
                            COALESCE(SUM(total_cents) FILTER (WHERE created_at >= :monthStart AND status <> 'CANCELED'), 0) AS rev_month
                        FROM orders
                        WHERE store_id = :storeId
                          AND created_at >= :monthStart
                        """, Object[].class)
                .setParameter("storeId", storeId)
                .setParameter("todayStart", todayStart)
                .setParameter("monthStart", monthStart)
                .getSingleResult();

        Object[] productRow = em.createNativeQuery("""
                        SELECT
                            COUNT(*) FILTER (WHERE is_available = TRUE) AS active_products,
                            COUNT(*) AS total_products
                        FROM products
                        WHERE store_id = :storeId
                        """, Object[].class)
                .setParameter("storeId", storeId)
                .getSingleResult();

        return new DashboardMetrics(
                ((Number) orderRow[0]).longValue(),
                ((Number) orderRow[1]).longValue(),
                Money.ofCents(((Number) orderRow[2]).longValue()),
                Money.ofCents(((Number) orderRow[3]).longValue()),
                ((Number) productRow[0]).longValue(),
                ((Number) productRow[1]).longValue()
        );
    }
}
