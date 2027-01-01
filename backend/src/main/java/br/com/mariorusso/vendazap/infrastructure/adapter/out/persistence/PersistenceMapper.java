package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.OrderItem;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.vo.Email;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.IdempotencyKey;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.CategoryEntity;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.OrderEntity;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.OrderItemEntity;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.ProductEntity;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.StoreEntity;
import br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity.UserEntity;

import java.util.List;

public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static User toDomain(UserEntity e) {
        return User.reconstitute(e.id, e.name, Email.of(e.email), e.passwordHash, e.createdAt);
    }

    public static UserEntity toEntity(User u) {
        UserEntity e = new UserEntity();
        e.id = u.getId();
        e.name = u.getName();
        e.email = u.getEmail().value();
        e.passwordHash = u.getPasswordHash();
        e.createdAt = u.getCreatedAt();
        return e;
    }

    public static Store toDomain(StoreEntity e) {
        return Store.reconstitute(
                e.id,
                e.ownerId,
                e.name,
                Slug.of(e.slug),
                PhoneNumber.of(e.whatsapp),
                e.description,
                e.logoUrl,
                HexColor.of(e.primaryColor),
                Money.ofCents(e.deliveryFeeCents),
                e.pixKey,
                e.isOpen,
                e.plan,
                e.planExpiresAt,
                e.createdAt
        );
    }

    public static void copyToEntity(Store s, StoreEntity e) {
        e.id = s.getId();
        e.ownerId = s.getOwnerId();
        e.name = s.getName();
        e.slug = s.getSlug().value();
        e.whatsapp = s.getWhatsapp().digits();
        e.description = s.getDescription();
        e.logoUrl = s.getLogoUrl();
        e.primaryColor = s.getPrimaryColor().value();
        e.deliveryFeeCents = s.getDeliveryFee().cents();
        e.pixKey = s.getPixKey();
        e.isOpen = s.isOpen();
        e.plan = s.getPlan();
        e.planExpiresAt = s.getPlanExpiresAt();
        e.createdAt = s.getCreatedAt();
    }

    public static Category toDomain(CategoryEntity e) {
        return Category.reconstitute(e.id, e.storeId, e.name, e.sortOrder, e.createdAt);
    }

    public static void copyToEntity(Category c, CategoryEntity e) {
        e.id = c.getId();
        e.storeId = c.getStoreId();
        e.name = c.getName();
        e.sortOrder = c.getSortOrder();
        e.createdAt = c.getCreatedAt();
    }

    public static Product toDomain(ProductEntity e) {
        return Product.reconstitute(
                e.id,
                e.storeId,
                e.categoryId,
                e.name,
                e.description,
                Money.ofCents(e.priceCents),
                e.imageUrl,
                e.isAvailable,
                e.sortOrder,
                e.createdAt
        );
    }

    public static void copyToEntity(Product p, ProductEntity e) {
        e.id = p.getId();
        e.storeId = p.getStoreId();
        e.categoryId = p.getCategoryId();
        e.name = p.getName();
        e.description = p.getDescription();
        e.priceCents = p.getPrice().cents();
        e.imageUrl = p.getImageUrl();
        e.isAvailable = p.isAvailable();
        e.sortOrder = p.getSortOrder();
        e.createdAt = p.getCreatedAt();
    }

    public static Order toDomain(OrderEntity e) {
        List<OrderItem> items = e.items.stream()
                .map(i -> new OrderItem(
                        i.id,
                        i.productId,
                        i.productName,
                        Money.ofCents(i.unitPriceCents),
                        i.quantity,
                        i.notes
                ))
                .toList();

        return Order.reconstitute(
                e.id,
                e.storeId,
                e.code,
                IdempotencyKey.ofNullable(e.idempotencyKey),
                e.customerName,
                e.customerPhone == null ? null : PhoneNumber.of(e.customerPhone),
                e.deliveryType,
                e.address,
                e.paymentMethod,
                e.changeForCents == null ? null : Money.ofCents(e.changeForCents),
                e.notes,
                items,
                Money.ofCents(e.subtotalCents),
                Money.ofCents(e.deliveryFeeCents),
                Money.ofCents(e.totalCents),
                e.status,
                e.createdAt
        );
    }

    public static OrderEntity toNewEntity(Order o) {
        OrderEntity e = new OrderEntity();
        e.id = o.getId();
        e.storeId = o.getStoreId();
        e.code = o.getCode();
        e.idempotencyKey = o.getIdempotencyKey() == null ? null : o.getIdempotencyKey().value();
        e.customerName = o.getCustomerName();
        e.customerPhone = o.getCustomerPhone() == null ? null : o.getCustomerPhone().digits();
        e.deliveryType = o.getDeliveryType();
        e.address = o.getAddress();
        e.paymentMethod = o.getPaymentMethod();
        e.changeForCents = o.getChangeFor() == null ? null : o.getChangeFor().cents();
        e.notes = o.getNotes();
        e.subtotalCents = o.getSubtotal().cents();
        e.deliveryFeeCents = o.getDeliveryFee().cents();
        e.totalCents = o.getTotal().cents();
        e.status = o.getStatus();
        e.createdAt = o.getCreatedAt();

        for (OrderItem item : o.getItems()) {
            OrderItemEntity ie = new OrderItemEntity();
            ie.id = item.id();
            ie.order = e;
            ie.productId = item.productId();
            ie.productName = item.productName();
            ie.unitPriceCents = item.unitPrice().cents();
            ie.quantity = item.quantity();
            ie.notes = item.notes();
            e.items.add(ie);
        }
        return e;
    }
}
