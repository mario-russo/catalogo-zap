package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.port.out.UserRepository;
import br.com.mariorusso.vendazap.domain.vo.Email;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.UserEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class UserRepositoryAdapter implements UserRepository {

    @Inject
    EntityManager em;

    @Override
    public User save(User user) {
        UserEntity existing = em.find(UserEntity.class, user.getId());
        if (existing == null) {
            UserEntity entity = PersistenceMapper.toEntity(user);
            em.persist(entity);
            em.flush();
            return PersistenceMapper.toDomain(entity);
        }
        existing.name = user.getName();
        existing.email = user.getEmail().value();
        existing.passwordHash = user.getPasswordHash();
        em.flush();
        return PersistenceMapper.toDomain(existing);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return em.createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class)
                .setParameter("email", email.value())
                .getResultStream()
                .findFirst()
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(em.find(UserEntity.class, id))
                .map(PersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        Long count = em.createQuery("SELECT COUNT(u) FROM UserEntity u WHERE u.email = :email", Long.class)
                .setParameter("email", email.value())
                .getSingleResult();
        return count > 0;
    }
}
