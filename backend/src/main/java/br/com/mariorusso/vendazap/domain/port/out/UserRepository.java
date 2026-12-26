package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.vo.Email;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findByEmail(Email email);
    Optional<User> findById(UUID id);
    boolean existsByEmail(Email email);
}
