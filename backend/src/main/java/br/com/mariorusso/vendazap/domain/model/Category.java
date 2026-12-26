package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.time.Instant;
import java.util.UUID;

public final class Category {

    private final UUID id;
    private final UUID storeId;
    private String name;
    private int sortOrder;
    private final Instant createdAt;

    private Category(UUID id, UUID storeId, String name, int sortOrder, Instant createdAt) {
        if (id == null || storeId == null) {
            throw new InvalidDomainValueException("IDs da categoria e loja são obrigatórios.");
        }
        this.id = id;
        this.storeId = storeId;
        this.name = validateName(name);
        this.sortOrder = Math.max(0, sortOrder);
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static Category create(UUID storeId, String name, int sortOrder) {
        return new Category(UUID.randomUUID(), storeId, name, sortOrder, Instant.now());
    }

    public static Category reconstitute(UUID id, UUID storeId, String name, int sortOrder, Instant createdAt) {
        return new Category(id, storeId, name, sortOrder, createdAt);
    }

    public void update(String name, int sortOrder) {
        this.name = validateName(name);
        this.sortOrder = Math.max(0, sortOrder);
    }

    public void assertBelongsTo(UUID expectedStoreId) {
        if (!this.storeId.equals(expectedStoreId)) {
            throw new ForbiddenOperationException("Categoria não pertence à sua loja.");
        }
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 80) {
            throw new InvalidDomainValueException("Nome da categoria deve ter entre 1 e 80 caracteres.");
        }
        return name.trim();
    }

    public UUID getId() { return id; }
    public UUID getStoreId() { return storeId; }
    public String getName() { return name; }
    public int getSortOrder() { return sortOrder; }
    public Instant getCreatedAt() { return createdAt; }
}
