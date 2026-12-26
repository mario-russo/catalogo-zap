package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.ProductEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class ProductRepositoryAdapter implements ProductRepository {

    @Inject
    EntityManager em;

    @Override
    public Product save(Product product) {
        ProductEntity existing = em.find(ProductEntity.class, product.getId());
        if (existing == null) {
            ProductEntity entity = new ProductEntity();
            PersistenceMapper.copyToEntity(product, entity);
            em.persist(entity);
            em.flush();
            return PersistenceMapper.toDomain(entity);
        }
        PersistenceMapper.copyToEntity(product, existing);
        em.flush();
        return PersistenceMapper.toDomain(existing);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return Optional.ofNullable(em.find(ProductEntity.class, id))
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Product> findAllByStoreIdAndIds(UUID storeId, Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return em.createQuery(
                        "SELECT p FROM ProductEntity p WHERE p.storeId = :storeId AND p.id IN :ids",
                        ProductEntity.class)
                .setParameter("storeId", storeId)
                .setParameter("ids", ids)
                .getResultList()
                .stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public long countByStoreId(UUID storeId) {
        return em.createQuery("SELECT COUNT(p) FROM ProductEntity p WHERE p.storeId = :storeId", Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();
    }

    @Override
    public PageResult<Product> findPageByStore(
            UUID storeId,
            UUID categoryId,
            String search,
            boolean availableOnly,
            PageQuery pageQuery
    ) {
        StringBuilder where = new StringBuilder(" WHERE p.storeId = :storeId");
        Map<String, Object> params = new HashMap<>();
        params.put("storeId", storeId);

        if (availableOnly) {
            where.append(" AND p.isAvailable = true");
        }
        if (categoryId != null) {
            where.append(" AND p.categoryId = :categoryId");
            params.put("categoryId", categoryId);
        }
        if (search != null && !search.isBlank()) {
            // Leverages PostgreSQL pg_trgm GIN index (idx_products_name_trgm)
            where.append(" AND p.name ILIKE :pattern");
            params.put("pattern", "%" + search.trim() + "%");
        }

        TypedQuery<Long> countQuery = em.createQuery("SELECT COUNT(p) FROM ProductEntity p" + where, Long.class);
        params.forEach(countQuery::setParameter);
        long total = countQuery.getSingleResult();

        if (total == 0) {
            return PageResult.of(List.of(), pageQuery, 0);
        }

        TypedQuery<ProductEntity> dataQuery = em.createQuery(
                "SELECT p FROM ProductEntity p" + where + " ORDER BY p.sortOrder ASC, p.name ASC",
                ProductEntity.class);
        params.forEach(dataQuery::setParameter);
        dataQuery.setFirstResult(pageQuery.offset());
        dataQuery.setMaxResults(pageQuery.size());

        List<Product> items = dataQuery.getResultList().stream()
                .map(PersistenceMapper::toDomain)
                .toList();

        return PageResult.of(items, pageQuery, total);
    }

    @Override
    public void clearCategoryReferences(UUID storeId, UUID categoryId) {
        em.createQuery("UPDATE ProductEntity p SET p.categoryId = NULL WHERE p.storeId = :storeId AND p.categoryId = :categoryId")
                .setParameter("storeId", storeId)
                .setParameter("categoryId", categoryId)
                .executeUpdate();
    }

    @Override
    public void deleteById(UUID id) {
        ProductEntity entity = em.find(ProductEntity.class, id);
        if (entity != null) {
            em.remove(entity);
            em.flush();
        }
    }
}
