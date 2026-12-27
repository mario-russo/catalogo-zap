package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.Set;

@ApplicationScoped
public class JwtTokenGeneratorAdapter implements TokenGenerator {

    private final String issuer;
    private final long ttlHours;

    public JwtTokenGeneratorAdapter(
            @ConfigProperty(name = "mp.jwt.verify.issuer", defaultValue = "vendazap") String issuer,
            @ConfigProperty(name = "vendazap.jwt.ttl-hours", defaultValue = "12") long ttlHours
    ) {
        this.issuer = issuer;
        this.ttlHours = ttlHours;
    }

    @Override
    public String generateAccessToken(User user, Store store) {
        return Jwt.issuer(issuer)
                .subject(user.getId().toString())
                .upn(user.getEmail().value())
                .groups(Set.of("MERCHANT"))
                .claim("storeId", store.getId().toString())
                .claim("storeSlug", store.getSlug().value())
                .expiresIn(Duration.ofHours(ttlHours))
                .sign();
    }
}
