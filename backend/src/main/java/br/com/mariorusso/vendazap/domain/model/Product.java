package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.StoreImagePath;

import java.time.Instant;
import java.util.UUID;

public final class Product {

    private final UUID id;
    private final UUID storeId;
    private UUID categoryId;
    private String name;
    private String description;
    private Money price;
    private String imageUrl;
    private boolean available;
    private int sortOrder;
    private final Instant createdAt;

    private Product(
            UUID id,
            UUID storeId,
            UUID categoryId,
            String name,
            String description,
            Money price,
            String imageUrl,
            boolean available,
            int sortOrder,
            Instant createdAt
    ) {
        if (id == null || storeId == null) {
            throw new InvalidDomainValueException("IDs do produto e loja são obrigatórios.");
        }
        this.id = id;
        this.storeId = storeId;
        this.categoryId = categoryId;
        this.name = validateName(name);
        this.description = normalizeOptional(description, 600);
        if (price == null) {
            throw new InvalidDomainValueException("Preço do produto é obrigatório.");
        }
        this.price = price;
        this.imageUrl = StoreImagePath.validateOptional(storeId, imageUrl);
        this.available = available;
        this.sortOrder = Math.max(0, sortOrder);
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static Product create(
            UUID storeId,
            UUID categoryId,
            String name,
            String description,
            Money price,
            String imageUrl,
            boolean available,
            int sortOrder
    ) {
        return new Product(
                UUID.randomUUID(),
                storeId,
                categoryId,
                name,
                description,
                price,
                imageUrl,
                available,
                sortOrder,
                Instant.now()
        );
    }

    public static Product reconstitute(
            UUID id,
            UUID storeId,
            UUID categoryId,
            String name,
            String description,
            Money price,
            String imageUrl,
            boolean available,
            int sortOrder,
            Instant createdAt
    ) {
        return new Product(id, storeId, categoryId, name, description, price, imageUrl, available, sortOrder, createdAt);
    }

    public void update(
            UUID categoryId,
            String name,
            String description,
            Money price,
            String imageUrl,
            boolean available,
            int sortOrder
    ) {
        this.categoryId = categoryId;
        this.name = validateName(name);
        this.description = normalizeOptional(description, 600);
        if (price == null) {
            throw new InvalidDomainValueException("Preço do produto é obrigatório.");
        }
        this.price = price;
        this.imageUrl = StoreImagePath.validateOptional(storeId, imageUrl);
        this.available = available;
        this.sortOrder = Math.max(0, sortOrder);
    }

    public void assertBelongsTo(UUID expectedStoreId) {
        if (!this.storeId.equals(expectedStoreId)) {
            throw new ForbiddenOperationException("Produto não pertence à sua loja.");
        }
    }

    public void assertAvailable() {
        if (!available) {
            throw new BusinessRuleException("PRODUCT_UNAVAILABLE", "O produto '" + name + "' está indisponível no momento.");
        }
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 120) {
            throw new InvalidDomainValueException("Nome do produto deve ter entre 1 e 120 caracteres.");
        }
        return name.trim();
    }

    private static String normalizeOptional(String val, int maxLen) {
        if (val == null || val.isBlank()) {
            return null;
        }
        String trimmed = val.trim();
        if (trimmed.length() > maxLen) {
            throw new InvalidDomainValueException("Campo excede o limite de " + maxLen + " caracteres.");
        }
        return trimmed;
    }

    public UUID getId() { return id; }
    public UUID getStoreId() { return storeId; }
    public UUID getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Money getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public boolean isAvailable() { return available; }
    public int getSortOrder() { return sortOrder; }
    public Instant getCreatedAt() { return createdAt; }
}
