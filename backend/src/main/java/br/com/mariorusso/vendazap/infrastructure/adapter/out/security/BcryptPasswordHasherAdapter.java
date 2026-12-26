package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.port.out.PasswordHasher;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Arrays;

@ApplicationScoped
public class BcryptPasswordHasherAdapter implements PasswordHasher {

    @Override
    public String hash(String rawPassword) {
        char[] passwordChars = rawPassword.toCharArray();
        try {
            return BcryptUtil.bcryptHash(passwordChars, 10);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        char[] passwordChars = rawPassword.toCharArray();
        try {
            return BcryptUtil.matches(passwordChars, passwordHash);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
