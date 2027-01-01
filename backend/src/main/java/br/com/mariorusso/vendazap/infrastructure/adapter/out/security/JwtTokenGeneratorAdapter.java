package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.port.out.PlatformAdminPolicy;
import br.com.mariorusso.vendazap.domain.port.out.TokenGenerator;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@ApplicationScoped
public class JwtTokenGeneratorAdapter implements TokenGenerator {

    private final String issuer;
    private final long ttlHours;
    private final PlatformAdminPolicy platformAdminPolicy;

    public JwtTokenGeneratorAdapter(
            @ConfigProperty(name = "mp.jwt.verify.issuer", defaultValue = "vendazap") String issuer,
            @ConfigProperty(name = "vendazap.jwt.ttl-hours", defaultValue = "12") long ttlHours,
            PlatformAdminPolicy platformAdminPolicy
    ) {
        this.issuer = issuer;
        this.ttlHours = ttlHours;
        this.platformAdminPolicy = platformAdminPolicy;
    }

    @Override
    public String generateAccessToken(User user, Store store) {
        Set<String> groups = new HashSet<>();
        groups.add("MERCHANT");
        if (platformAdminPolicy.isSuperAdmin(user.getEmail())) {
            groups.add("SUPER_ADMIN");
        }
        return Jwt.issuer(issuer)
                .subject(user.getId().toString())
                .upn(user.getEmail().value())
                .groups(groups)
                .claim("storeId", store.getId().toString())
                .claim("storeSlug", store.getSlug().value())
                .expiresIn(Duration.ofHours(ttlHours))
                .sign();
    }
}
