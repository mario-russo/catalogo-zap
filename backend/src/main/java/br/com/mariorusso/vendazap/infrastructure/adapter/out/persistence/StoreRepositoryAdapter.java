package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.PlatformOverview;
import br.com.mariorusso.vendazap.domain.model.PlatformStoreSummary;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.vo.Plan;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.StoreEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class StoreRepositoryAdapter implements StoreRepository {

    private static final long SECONDS_PER_DAY = 86_400L;

    @Inject
    EntityManager em;

    @Override
    public Store save(Store store) {
        StoreEntity existing = em.find(StoreEntity.class, store.getId());
        if (existing == null) {
            StoreEntity entity = new StoreEntity();
            PersistenceMapper.copyToEntity(store, entity);
            entity.orderSeq = 1000L;
            em.persist(entity);
            em.flush();
            return PersistenceMapper.toDomain(entity);
        }
        PersistenceMapper.copyToEntity(store, existing);
        em.flush();
        return PersistenceMapper.toDomain(existing);
    }

    @Override
    public Optional<Store> findById(UUID id) {
        return Optional.ofNullable(em.find(StoreEntity.class, id))
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Store> findByOwnerId(UUID ownerId) {
        return em.createQuery("SELECT s FROM StoreEntity s WHERE s.ownerId = :ownerId", StoreEntity.class)
                .setParameter("ownerId", ownerId)
                .getResultStream()
                .findFirst()
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<Store> findBySlug(Slug slug) {
        return em.createQuery("SELECT s FROM StoreEntity s WHERE s.slug = :slug", StoreEntity.class)
                .setParameter("slug", slug.value())
                .getResultStream()
                .findFirst()
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public boolean existsBySlug(Slug slug) {
        Long count = em.createQuery("SELECT COUNT(s) FROM StoreEntity s WHERE s.slug = :slug", Long.class)
                .setParameter("slug", slug.value())
                .getSingleResult();
        return count > 0;
    }

    @Override
    public boolean existsBySlugExcludingStore(Slug slug, UUID excludedStoreId) {
        Long count = em.createQuery(
                        "SELECT COUNT(s) FROM StoreEntity s WHERE s.slug = :slug AND s.id <> :excludedId", Long.class)
                .setParameter("slug", slug.value())
                .setParameter("excludedId", excludedStoreId)
                .getSingleResult();
        return count > 0;
    }

    @Override
    public PlatformOverview getPlatformOverview(Instant now, Instant warningThreshold) {
        Object[] row = em.createNativeQuery("""
                        SELECT
                            COUNT(*) AS total_stores,
                            COUNT(*) FILTER (WHERE plan = 'PRO' AND (plan_expires_at IS NULL OR plan_expires_at > :now)) AS active_pro,
                            COUNT(*) FILTER (WHERE plan = 'PRO' AND plan_expires_at IS NOT NULL AND plan_expires_at > :now AND plan_expires_at <= :warningThreshold) AS expiring_soon,
                            COUNT(*) FILTER (WHERE plan = 'FREE' OR (plan = 'PRO' AND plan_expires_at IS NOT NULL AND plan_expires_at <= :now)) AS free_effective
                        FROM stores
                        """, Object[].class)
                .setParameter("now", now)
                .setParameter("warningThreshold", warningThreshold)
                .getSingleResult();

        return new PlatformOverview(
                ((Number) row[0]).longValue(),
                ((Number) row[1]).longValue(),
                ((Number) row[2]).longValue(),
                ((Number) row[3]).longValue()
        );
    }

    @Override
    public PageResult<PlatformStoreSummary> findPlatformStores(
            String search,
            String filter,
            Instant now,
            Instant warningThreshold,
            PageQuery pageQuery
    ) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        boolean needsNow = false;
        boolean needsWarning = false;

        switch (filter) {
            case "PRO_ACTIVE" -> {
                where.append(" AND s.plan = 'PRO' AND (s.plan_expires_at IS NULL OR s.plan_expires_at > :now)");
                needsNow = true;
            }
            case "EXPIRING_SOON" -> {
                where.append(" AND s.plan = 'PRO' AND s.plan_expires_at IS NOT NULL AND s.plan_expires_at > :now AND s.plan_expires_at <= :warningThreshold");
                needsNow = true;
                needsWarning = true;
            }
            case "EXPIRED" -> {
                where.append(" AND s.plan = 'PRO' AND s.plan_expires_at IS NOT NULL AND s.plan_expires_at <= :now");
                needsNow = true;
            }
            case "FREE" -> {
                where.append(" AND (s.plan = 'FREE' OR (s.plan = 'PRO' AND s.plan_expires_at IS NOT NULL AND s.plan_expires_at <= :now))");
                needsNow = true;
            }
            default -> {
                // ALL
            }
        }

        if (search != null) {
            where.append(" AND (s.name ILIKE :pattern OR s.slug ILIKE :pattern OR u.name ILIKE :pattern OR u.email ILIKE :pattern)");
        }

        String fromClause = " FROM stores s INNER JOIN users u ON u.id = s.owner_id" + where;

        TypedQuery<Long> countQuery = em.createNativeQuery("SELECT COUNT(*)" + fromClause, Long.class);
        bindPlatformParams(countQuery, search, needsNow, needsWarning, now, warningThreshold);
        long total = countQuery.getSingleResult();
        if (total == 0) {
            return PageResult.of(List.of(), pageQuery, 0);
        }

        String selectSql = """
                SELECT
                    s.id,
                    s.name,
                    s.slug,
                    s.whatsapp,
                    u.name AS owner_name,
                    u.email AS owner_email,
                    s.plan,
                    s.plan_expires_at,
                    (SELECT COUNT(*) FROM products p WHERE p.store_id = s.id) AS products_count,
                    s.created_at
                """ + fromClause + " ORDER BY s.created_at DESC";

        TypedQuery<Object[]> dataQuery = em.createNativeQuery(selectSql, Object[].class);
        bindPlatformParams(dataQuery, search, needsNow, needsWarning, now, warningThreshold);
        dataQuery.setFirstResult(pageQuery.offset());
        dataQuery.setMaxResults(pageQuery.size());

        List<PlatformStoreSummary> items = dataQuery.getResultList().stream()
                .map(row -> toPlatformSummary(row, now))
                .toList();

        return PageResult.of(items, pageQuery, total);
    }

    private static void bindPlatformParams(
            TypedQuery<?> query,
            String search,
            boolean needsNow,
            boolean needsWarning,
            Instant now,
            Instant warningThreshold
    ) {
        if (needsNow) {
            query.setParameter("now", now);
        }
        if (needsWarning) {
            query.setParameter("warningThreshold", warningThreshold);
        }
        if (search != null) {
            query.setParameter("pattern", "%" + search + "%");
        }
    }

    private static PlatformStoreSummary toPlatformSummary(Object[] row, Instant now) {
        UUID storeId = row[0] instanceof UUID u ? u : UUID.fromString(row[0].toString());
        String storeName = (String) row[1];
        String slug = (String) row[2];
        String whatsapp = (String) row[3];
        String ownerName = (String) row[4];
        String ownerEmail = (String) row[5];
        Plan storedPlan = Plan.valueOf(row[6].toString());
        Instant planExpiresAt = toInstant(row[7]);
        long productsCount = ((Number) row[8]).longValue();
        Instant createdAt = toInstant(row[9]);

        boolean activePro = storedPlan == Plan.PRO && (planExpiresAt == null || planExpiresAt.isAfter(now));
        Plan effectivePlan = activePro ? Plan.PRO : Plan.FREE;
        boolean proExpired = storedPlan == Plan.PRO && planExpiresAt != null && !planExpiresAt.isAfter(now);

        Integer daysUntilExpiration = null;
        if (activePro && planExpiresAt != null) {
            long secs = Duration.between(now, planExpiresAt).getSeconds();
            daysUntilExpiration = secs <= 0 ? 0 : (int) ((secs + SECONDS_PER_DAY - 1) / SECONDS_PER_DAY);
        }
        boolean expiringSoon = daysUntilExpiration != null && daysUntilExpiration <= Store.RENEWAL_WARNING_DAYS;

        return new PlatformStoreSummary(
                storeId,
                storeName,
                slug,
                whatsapp,
                ownerName,
                ownerEmail,
                storedPlan,
                effectivePlan,
                planExpiresAt,
                proExpired,
                expiringSoon,
                daysUntilExpiration,
                productsCount,
                createdAt
        );
    }

    private static Instant toInstant(Object val) {
        if (val == null) return null;
        if (val instanceof Instant i) return i;
        if (val instanceof OffsetDateTime odt) return odt.toInstant();
        if (val instanceof Timestamp ts) return ts.toInstant();
        return Instant.parse(val.toString());
    }
}
