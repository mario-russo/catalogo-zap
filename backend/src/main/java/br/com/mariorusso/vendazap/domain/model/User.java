package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.vo.Email;

import java.time.Instant;
import java.util.UUID;

public final class User {

    private final UUID id;
    private final String name;
    private final Email email;
    private final String passwordHash;
    private final Instant createdAt;

    private User(UUID id, String name, Email email, String passwordHash, Instant createdAt) {
        if (id == null) {
            throw new InvalidDomainValueException("ID do usuário é obrigatório.");
        }
        if (name == null || name.isBlank() || name.trim().length() > 120) {
            throw new InvalidDomainValueException("Nome deve ter entre 1 e 120 caracteres.");
        }
        if (email == null) {
            throw new InvalidDomainValueException("E-mail é obrigatório.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new InvalidDomainValueException("Hash de senha é obrigatório.");
        }
        this.id = id;
        this.name = name.trim();
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static User register(String name, Email email, String passwordHash) {
        return new User(UUID.randomUUID(), name, email, passwordHash, Instant.now());
    }

    public static User reconstitute(UUID id, String name, Email email, String passwordHash, Instant createdAt) {
        return new User(id, name, email, passwordHash, createdAt);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
