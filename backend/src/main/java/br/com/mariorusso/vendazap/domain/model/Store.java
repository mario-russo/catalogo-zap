package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Plan;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import br.com.mariorusso.vendazap.domain.vo.StoreImagePath;

import java.time.Instant;
import java.util.UUID;

public final class Store {

    private final UUID id;
    private final UUID ownerId;
    private String name;
    private Slug slug;
    private PhoneNumber whatsapp;
    private String description;
    private String logoUrl;
    private HexColor primaryColor;
    private Money deliveryFee;
    private String pixKey;
    private boolean open;
    private Plan plan;
    private final Instant createdAt;

    private Store(
            UUID id,
            UUID ownerId,
            String name,
            Slug slug,
            PhoneNumber whatsapp,
            String description,
            String logoUrl,
            HexColor primaryColor,
            Money deliveryFee,
            String pixKey,
            boolean open,
            Plan plan,
            Instant createdAt
    ) {
        if (id == null || ownerId == null) {
            throw new InvalidDomainValueException("IDs da loja e proprietário são obrigatórios.");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.name = validateName(name);
        this.slug = requireNonNull(slug, "Slug é obrigatório.");
        this.whatsapp = requireNonNull(whatsapp, "WhatsApp é obrigatório.");
        this.description = normalizeOptional(description, 400);
        this.logoUrl = StoreImagePath.validateOptional(id, logoUrl);
        this.primaryColor = primaryColor != null ? primaryColor : HexColor.DEFAULT;
        this.deliveryFee = deliveryFee != null ? deliveryFee : Money.zero();
        this.pixKey = normalizeOptional(pixKey, 140);
        this.open = open;
        this.plan = plan != null ? plan : Plan.FREE;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public static Store create(UUID ownerId, String name, Slug slug, PhoneNumber whatsapp) {
        return new Store(
                UUID.randomUUID(),
                ownerId,
                name,
                slug,
                whatsapp,
                null,
                null,
                HexColor.DEFAULT,
                Money.zero(),
                null,
                true,
                Plan.FREE,
                Instant.now()
        );
    }

    public static Store reconstitute(
            UUID id,
            UUID ownerId,
            String name,
            Slug slug,
            PhoneNumber whatsapp,
            String description,
            String logoUrl,
            HexColor primaryColor,
            Money deliveryFee,
            String pixKey,
            boolean open,
            Plan plan,
            Instant createdAt
    ) {
        return new Store(id, ownerId, name, slug, whatsapp, description, logoUrl, primaryColor, deliveryFee, pixKey, open, plan, createdAt);
    }

    public void updateSettings(
            String name,
            Slug slug,
            PhoneNumber whatsapp,
            String description,
            String logoUrl,
            HexColor primaryColor,
            Money deliveryFee,
            String pixKey,
            boolean open
    ) {
        this.name = validateName(name);
        this.slug = requireNonNull(slug, "Slug é obrigatório.");
        this.whatsapp = requireNonNull(whatsapp, "WhatsApp é obrigatório.");
        this.description = normalizeOptional(description, 400);
        this.logoUrl = StoreImagePath.validateOptional(id, logoUrl);
        this.primaryColor = primaryColor != null ? primaryColor : HexColor.DEFAULT;
        this.deliveryFee = deliveryFee != null ? deliveryFee : Money.zero();
        this.pixKey = normalizeOptional(pixKey, 140);
        this.open = open;
    }

    public void assertOpenForOrders() {
        if (!open) {
            throw new BusinessRuleException("STORE_CLOSED", "Esta loja está fechada no momento e não está aceitando pedidos.");
        }
    }

    public void assertCanAddProduct(long currentProductCount) {
        if (!plan.allowsAdditionalProduct(currentProductCount)) {
            throw new BusinessRuleException(
                    "PRODUCT_LIMIT_EXCEEDED",
                    "Limite de " + plan.maxProducts() + " produtos atingido no plano " + plan.name() + ". Faça upgrade para o plano PRO."
            );
        }
    }

    public void assertOwnedBy(UUID userId) {
        if (!this.ownerId.equals(userId)) {
            throw new ForbiddenOperationException("Você não tem permissão para gerenciar esta loja.");
        }
    }

    public void upgradeToPro() {
        this.plan = Plan.PRO;
    }

    public boolean hasPixConfigured() {
        return pixKey != null && !pixKey.isBlank();
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank() || name.trim().length() > 100) {
            throw new InvalidDomainValueException("Nome da loja deve ter entre 1 e 100 caracteres.");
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

    private static <T> T requireNonNull(T value, String msg) {
        if (value == null) {
            throw new InvalidDomainValueException(msg);
        }
        return value;
    }

    public UUID getId() { return id; }
    public UUID getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public Slug getSlug() { return slug; }
    public PhoneNumber getWhatsapp() { return whatsapp; }
    public String getDescription() { return description; }
    public String getLogoUrl() { return logoUrl; }
    public HexColor getPrimaryColor() { return primaryColor; }
    public Money getDeliveryFee() { return deliveryFee; }
    public String getPixKey() { return pixKey; }
    public boolean isOpen() { return open; }
    public Plan getPlan() { return plan; }
    public Instant getCreatedAt() { return createdAt; }
}
