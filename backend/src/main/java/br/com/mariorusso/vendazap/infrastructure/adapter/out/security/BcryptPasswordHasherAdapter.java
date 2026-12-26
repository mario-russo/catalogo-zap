package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.port.out.PasswordHasher;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BcryptPasswordHasherAdapter implements PasswordHasher {

    @Override
    public String hash(String rawPassword) {
        return BcryptUtil.bcryptHash(rawPassword, 10);
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        return BcryptUtil.matches(rawPassword, passwordHash);
    }
}
