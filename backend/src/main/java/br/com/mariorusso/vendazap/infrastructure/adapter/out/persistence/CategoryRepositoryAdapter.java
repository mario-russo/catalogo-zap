package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.CategoryEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class CategoryRepositoryAdapter implements CategoryRepository {

    @Inject
    EntityManager em;

    @Override
    public Category save(Category category) {
        CategoryEntity existing = em.find(CategoryEntity.class, category.getId());
        if (existing == null) {
            CategoryEntity entity = new CategoryEntity();
            PersistenceMapper.copyToEntity(category, entity);
            em.persist(entity);
            em.flush();
            return PersistenceMapper.toDomain(entity);
        }
        PersistenceMapper.copyToEntity(category, existing);
        em.flush();
        return PersistenceMapper.toDomain(existing);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return Optional.ofNullable(em.find(CategoryEntity.class, id))
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Category> findAllByStoreId(UUID storeId) {
        return em.createQuery(
                        "SELECT c FROM CategoryEntity c WHERE c.storeId = :storeId ORDER BY c.sortOrder ASC, c.name ASC",
                        CategoryEntity.class)
                .setParameter("storeId", storeId)
                .getResultList()
                .stream()
                .map(PersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        CategoryEntity entity = em.find(CategoryEntity.class, id);
        if (entity != null) {
            em.remove(entity);
            em.flush();
        }
    }
}
