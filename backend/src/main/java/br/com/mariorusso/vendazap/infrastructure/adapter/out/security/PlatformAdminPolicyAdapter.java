package br.com.mariorusso.vendazap.infrastructure.adapter.out.security;

import br.com.mariorusso.vendazap.domain.port.out.PlatformAdminPolicy;
import br.com.mariorusso.vendazap.domain.vo.Email;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class PlatformAdminPolicyAdapter implements PlatformAdminPolicy {

    private final Set<String> adminEmails;

    public PlatformAdminPolicyAdapter(
            @ConfigProperty(name = "vendazap.platform.admin-emails") Optional<String> rawAdminEmails
    ) {
        this.adminEmails = rawAdminEmails
                .map(raw -> Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(s -> s.toLowerCase(Locale.ROOT))
                        .collect(Collectors.toUnmodifiableSet()))
                .orElseGet(Set::of);
    }

    @Override
    public boolean isSuperAdmin(Email email) {
        return email != null && adminEmails.contains(email.value());
    }
}
