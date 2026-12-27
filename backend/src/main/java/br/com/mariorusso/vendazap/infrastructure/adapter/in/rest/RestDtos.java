package br.com.mariorusso.vendazap.infrastructure.adapter.in.rest;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.OrderItem;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.AuthUseCase;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RegisterForReflection(targets = {
        RestDtos.ApiErrorResponse.class,
        RestDtos.PageResponse.class,
        RestDtos.RegisterRequest.class,
        RestDtos.LoginRequest.class,
        RestDtos.UserResponse.class,
        RestDtos.StoreResponse.class,
        RestDtos.AuthResponse.class,
        RestDtos.UpdateStoreRequest.class,
        RestDtos.UploadResponse.class,
        RestDtos.DashboardResponse.class,
        RestDtos.CategoryRequest.class,
        RestDtos.CategoryResponse.class,
        RestDtos.ProductRequest.class,
        RestDtos.ProductResponse.class,
        RestDtos.OrderItemResponse.class,
        RestDtos.OrderResponse.class,
        RestDtos.UpdateOrderStatusRequest.class,
        RestDtos.StorefrontCatalogResponse.class,
        RestDtos.PlaceOrderItemRequest.class,
        RestDtos.PlaceOrderRequest.class,
        RestDtos.PlacedOrderResponse.class
})
public final class RestDtos {

    private RestDtos() {}

    public record ApiErrorResponse(String code, String message, int status, Instant timestamp) {}

    public record PageResponse<T>(
            List<T> items,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean hasNext
    ) {
        public static <T> PageResponse<T> from(PageResult<T> result) {
            return new PageResponse<>(
                    result.items(),
                    result.page(),
                    result.size(),
                    result.totalElements(),
                    result.totalPages(),
                    result.hasNext()
            );
        }
    }

    // --- Auth ---

    public record RegisterRequest(
            @NotBlank @Size(max = 120) String ownerName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank @Size(max = 100) String storeName,
            String storeSlug,
            @NotBlank String whatsapp
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record UserResponse(UUID id, String name, String email) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getName(), u.getEmail().value());
        }
    }

    public record StoreResponse(
            UUID id,
            String name,
            String slug,
            String whatsapp,
            String description,
            String logoUrl,
            String primaryColor,
            long deliveryFeeCents,
            String pixKey,
            boolean hasPixConfigured,
            boolean open,
            String plan,
            int maxProducts,
            boolean showsWatermark
    ) {
        public static StoreResponse from(Store s) {
            return new StoreResponse(
                    s.getId(),
                    s.getName(),
                    s.getSlug().value(),
                    s.getWhatsapp().digits(),
                    s.getDescription(),
                    s.getLogoUrl(),
                    s.getPrimaryColor().value(),
                    s.getDeliveryFee().cents(),
                    s.getPixKey(),
                    s.hasPixConfigured(),
                    s.isOpen(),
                    s.getPlan().name(),
                    s.getPlan().maxProducts(),
                    s.getPlan().showsWatermark()
            );
        }

        public static StoreResponse publicFrom(Store s) {
            // Public storefront omits raw pixKey unless generated in checkout payload
            return new StoreResponse(
                    s.getId(),
                    s.getName(),
                    s.getSlug().value(),
                    s.getWhatsapp().digits(),
                    s.getDescription(),
                    s.getLogoUrl(),
                    s.getPrimaryColor().value(),
                    s.getDeliveryFee().cents(),
                    null,
                    s.hasPixConfigured(),
                    s.isOpen(),
                    s.getPlan().name(),
                    s.getPlan().maxProducts(),
                    s.getPlan().showsWatermark()
            );
        }
    }

    public record AuthResponse(String accessToken, UserResponse user, StoreResponse store) {
        public static AuthResponse from(AuthUseCase.AuthResult result) {
            return new AuthResponse(
                    result.accessToken(),
                    UserResponse.from(result.user()),
                    StoreResponse.from(result.store())
            );
        }
    }

    // --- Store & Dashboard ---

    public record UpdateStoreRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(min = 3, max = 60) String slug,
            @NotBlank String whatsapp,
            @Size(max = 400) String description,
            @Size(max = 500) String logoUrl,
            String primaryColor,
            @Min(0) long deliveryFeeCents,
            @Size(max = 140) String pixKey,
            boolean open
    ) {}

    public record UploadResponse(String url) {}

    public record DashboardResponse(
            long ordersToday,
            long ordersThisMonth,
            long revenueTodayCents,
            long revenueThisMonthCents,
            long averageTicketThisMonthCents,
            long activeProductsCount,
            long totalProductsCount
    ) {
        public static DashboardResponse from(DashboardMetrics m) {
            return new DashboardResponse(
                    m.ordersToday(),
                    m.ordersThisMonth(),
                    m.revenueToday().cents(),
                    m.revenueThisMonth().cents(),
                    m.averageTicketThisMonth().cents(),
                    m.activeProductsCount(),
                    m.totalProductsCount()
            );
        }
    }

    // --- Catalog ---

    public record CategoryRequest(
            @NotBlank @Size(max = 80) String name,
            @Min(0) int sortOrder
    ) {}

    public record CategoryResponse(UUID id, String name, int sortOrder) {
        public static CategoryResponse from(Category c) {
            return new CategoryResponse(c.getId(), c.getName(), c.getSortOrder());
        }
    }

    public record ProductRequest(
            UUID categoryId,
            @NotBlank @Size(max = 120) String name,
            @Size(max = 600) String description,
            @Min(0) long priceCents,
            @Size(max = 500) String imageUrl,
            boolean available,
            @Min(0) int sortOrder
    ) {}

    public record ProductResponse(
            UUID id,
            UUID categoryId,
            String name,
            String description,
            long priceCents,
            String imageUrl,
            boolean available,
            int sortOrder
    ) {
        public static ProductResponse from(Product p) {
            return new ProductResponse(
                    p.getId(),
                    p.getCategoryId(),
                    p.getName(),
                    p.getDescription(),
                    p.getPrice().cents(),
                    p.getImageUrl(),
                    p.isAvailable(),
                    p.getSortOrder()
            );
        }
    }

    // --- Orders & Storefront ---

    public record OrderItemResponse(
            UUID id,
            UUID productId,
            String productName,
            long unitPriceCents,
            int quantity,
            long lineTotalCents,
            String notes
    ) {
        public static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
                    item.id(),
                    item.productId(),
                    item.productName(),
                    item.unitPrice().cents(),
                    item.quantity(),
                    item.lineTotal().cents(),
                    item.notes()
            );
        }
    }

    public record OrderResponse(
            UUID id,
            long code,
            String customerName,
            String customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Long changeForCents,
            String notes,
            long subtotalCents,
            long deliveryFeeCents,
            long totalCents,
            OrderStatus status,
            Instant createdAt,
            List<OrderItemResponse> items
    ) {
        public static OrderResponse from(Order o) {
            return new OrderResponse(
                    o.getId(),
                    o.getCode(),
                    o.getCustomerName(),
                    o.getCustomerPhone() == null ? null : o.getCustomerPhone().digits(),
                    o.getDeliveryType(),
                    o.getAddress(),
                    o.getPaymentMethod(),
                    o.getChangeFor() == null ? null : o.getChangeFor().cents(),
                    o.getNotes(),
                    o.getSubtotal().cents(),
                    o.getDeliveryFee().cents(),
                    o.getTotal().cents(),
                    o.getStatus(),
                    o.getCreatedAt(),
                    o.getItems().stream().map(OrderItemResponse::from).toList()
            );
        }
    }

    public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}

    public record StorefrontCatalogResponse(
            StoreResponse store,
            List<CategoryResponse> categories,
            PageResponse<ProductResponse> products
    ) {
        public static StorefrontCatalogResponse from(StorefrontUseCase.StorefrontCatalog catalog) {
            return new StorefrontCatalogResponse(
                    StoreResponse.publicFrom(catalog.store()),
                    catalog.categories().stream().map(CategoryResponse::from).toList(),
                    PageResponse.from(catalog.products().map(ProductResponse::from))
            );
        }
    }

    public record PlaceOrderItemRequest(
            @NotNull UUID productId,
            @Min(1) @Max(99) int quantity,
            @Size(max = 200) String notes
    ) {}

    public record PlaceOrderRequest(
            @NotBlank @Size(max = 120) String customerName,
            String customerPhone,
            @NotNull DeliveryType deliveryType,
            @Size(max = 300) String address,
            @NotNull PaymentMethod paymentMethod,
            @Min(0) Long changeForCents,
            @Size(max = 400) String notes,
            @NotEmpty @Size(max = 50) @Valid List<PlaceOrderItemRequest> items
    ) {}

    public record PlacedOrderResponse(
            OrderResponse order,
            String whatsappUrl,
            String whatsappMessage,
            String pixPayload
    ) {
        public static PlacedOrderResponse from(StorefrontUseCase.PlacedOrderResult res) {
            return new PlacedOrderResponse(
                    OrderResponse.from(res.order()),
                    res.whatsappUrl(),
                    res.whatsappMessage(),
                    res.pixPayload()
            );
        }
    }
}
