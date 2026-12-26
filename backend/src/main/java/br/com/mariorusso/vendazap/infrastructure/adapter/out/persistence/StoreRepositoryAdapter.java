package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.StoreEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class StoreRepositoryAdapter implements StoreRepository {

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
}
