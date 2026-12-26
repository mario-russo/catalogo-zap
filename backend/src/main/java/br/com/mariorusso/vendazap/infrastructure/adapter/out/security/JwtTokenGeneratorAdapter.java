package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.util.Set;

@ApplicationScoped
public class JwtTokenGeneratorAdapter implements TokenGenerator {

    @Override
    public String generateAccessToken(User user, Store store) {
        return Jwt.issuer("vendazap")
                .subject(user.getId().toString())
                .upn(user.getEmail().value())
                .groups(Set.of("MERCHANT"))
                .claim("storeId", store.getId().toString())
                .claim("storeSlug", store.getSlug().value())
                .expiresIn(Duration.ofHours(24))
                .sign();
    }
}
