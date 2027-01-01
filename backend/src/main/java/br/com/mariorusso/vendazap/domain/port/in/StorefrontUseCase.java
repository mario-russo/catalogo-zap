package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;

import java.util.List;
import java.util.UUID;

public interface StorefrontUseCase {

    Store getStoreHeader(String slug);

    StorefrontCatalog getPublicCatalog(String slug, UUID categoryId, String search, PageQuery pageQuery);

    PlacedOrderResult placeOrder(String slug, PlaceOrderCommand command);

    record StorefrontCatalog(
            Store store,
            List<Category> categories,
            PageResult<Product> products
    ) {}

    record PlaceOrderItemCommand(UUID productId, int quantity, String notes) {}

    record PlaceOrderCommand(
            String customerName,
            String customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Long changeForCents,
            String notes,
            List<PlaceOrderItemCommand> items,
            String idempotencyKey
    ) {}

    record PlacedOrderResult(
            Order order,
            String whatsappUrl,
            String whatsappMessage,
            String pixPayload
    ) {}
}
