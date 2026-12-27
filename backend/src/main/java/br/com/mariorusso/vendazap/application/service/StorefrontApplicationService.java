package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.Category;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.OrderItem;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.policy.PixPayloadGenerator;
import br.com.mariorusso.vendazap.domain.policy.WhatsAppMessageFormatter;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class StorefrontApplicationService implements StorefrontUseCase {

    private final StoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final TransactionPort transactionPort;

    public StorefrontApplicationService(
            StoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            TransactionPort transactionPort
    ) {
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.transactionPort = transactionPort;
    }

    @Override
    public Store getStoreHeader(String rawSlug) {
        Slug slug = Slug.of(rawSlug);
        return storeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
    }

    @Override
    public StorefrontCatalog getPublicCatalog(String rawSlug, UUID categoryId, String search, PageQuery pageQuery) {
        Store store = getStoreHeader(rawSlug);
        List<Category> categories = categoryRepository.findAllByStoreId(store.getId());
        String trimmedSearch = (search == null || search.isBlank()) ? null : search.trim();
        String normalizedSearch = (trimmedSearch != null && trimmedSearch.length() > 80)
                ? trimmedSearch.substring(0, 80)
                : trimmedSearch;
        PageResult<Product> products = productRepository.findPageByStore(
                store.getId(),
                categoryId,
                normalizedSearch,
                true,
                pageQuery
        );
        return new StorefrontCatalog(store, categories, products);
    }

    @Override
    public PlacedOrderResult placeOrder(String rawSlug, PlaceOrderCommand command) {
        if (command == null || command.items() == null || command.items().isEmpty()) {
            throw new InvalidDomainValueException("O pedido deve conter ao menos um item.");
        }

        Slug slug = Slug.of(rawSlug);

        return transactionPort.runInTransaction(() -> {
            Store store = storeRepository.findBySlug(slug)
                    .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
            store.assertOpenForOrders();

            Set<UUID> requestedIds = command.items().stream()
                    .map(PlaceOrderItemCommand::productId)
                    .collect(Collectors.toSet());

            // Single batch query to avoid N+1
            Map<UUID, Product> productsById = productRepository.findAllByStoreIdAndIds(store.getId(), requestedIds)
                    .stream()
                    .collect(Collectors.toMap(Product::getId, Function.identity()));

            List<OrderItem> orderItems = new ArrayList<>(command.items().size());
            for (PlaceOrderItemCommand itemCmd : command.items()) {
                Product product = productsById.get(itemCmd.productId());
                if (product == null) {
                    throw new ResourceNotFoundException("Produto do carrinho não encontrado nesta loja.");
                }
                orderItems.add(OrderItem.fromProduct(product, itemCmd.quantity(), itemCmd.notes()));
            }

            PhoneNumber customerPhone = (command.customerPhone() == null || command.customerPhone().isBlank())
                    ? null
                    : PhoneNumber.of(command.customerPhone());
            Money changeFor = command.changeForCents() == null ? null : Money.ofCents(command.changeForCents());

            long nextCode = orderRepository.nextOrderCodeForStore(store.getId());
            Order order = Order.place(
                    store,
                    nextCode,
                    command.customerName(),
                    customerPhone,
                    command.deliveryType(),
                    command.address(),
                    command.paymentMethod(),
                    changeFor,
                    command.notes(),
                    orderItems
            );

            Order savedOrder = orderRepository.save(order);
            String whatsappMessage = WhatsAppMessageFormatter.formatMessage(store, savedOrder);
            String whatsappUrl = WhatsAppMessageFormatter.buildWhatsAppUrl(store, savedOrder);
            String pixPayload = (savedOrder.getPaymentMethod() == PaymentMethod.PIX && store.hasPixConfigured())
                    ? PixPayloadGenerator.generate(
                            store.getPixKey(),
                            store.getName(),
                            savedOrder.getTotal(),
                            "PED" + savedOrder.getCode())
                    : null;

            return new PlacedOrderResult(savedOrder, whatsappUrl, whatsappMessage, pixPayload);
        });
    }
}
