package br.com.mariorusso.vendazap.application;

import br.com.mariorusso.vendazap.application.service.StorefrontApplicationService;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.port.in.StorefrontUseCase;
import br.com.mariorusso.vendazap.domain.port.out.CategoryRepository;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.ProductRepository;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StorefrontApplicationServiceTest {

    @Mock StoreRepository storeRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock ProductRepository productRepository;
    @Mock OrderRepository orderRepository;

    private final TransactionPort directTx = new TransactionPort() {
        @Override
        public <T> T runInTransaction(Supplier<T> action) {
            return action.get();
        }
    };

    private StorefrontApplicationService service;

    @BeforeEach
    void setUp() {
        service = new StorefrontApplicationService(storeRepository, categoryRepository, productRepository, orderRepository, directTx);
    }

    @Test
    void placeOrderShouldBatchFetchProductsAndReturnWhatsAppAndPixPayload() {
        Store store = Store.create(UUID.randomUUID(), "Burger House", Slug.of("burger-house"), PhoneNumber.of("11988887777"));
        store.updateSettings(
                "Burger House", Slug.of("burger-house"), PhoneNumber.of("11988887777"),
                null, null, HexColor.DEFAULT, Money.ofCents(700), "pix@burger.com", true
        );
        Product burger = Product.create(store.getId(), null, "Smash Duplo", null, Money.ofCents(2800), null, true, 0);

        when(storeRepository.findBySlug(Slug.of("burger-house"))).thenReturn(Optional.of(store));
        when(productRepository.findAllByStoreIdAndIds(store.getId(), Set.of(burger.getId()))).thenReturn(List.of(burger));
        when(orderRepository.nextOrderCodeForStore(store.getId())).thenReturn(1001L);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        StorefrontUseCase.PlacedOrderResult result = service.placeOrder(
                "burger-house",
                new StorefrontUseCase.PlaceOrderCommand(
                        "João",
                        "11977776666",
                        DeliveryType.DELIVERY,
                        "Av Paulista, 1000",
                        PaymentMethod.PIX,
                        null,
                        null,
                        List.of(new StorefrontUseCase.PlaceOrderItemCommand(burger.getId(), 2, "Sem picles"))
                )
        );

        assertThat(result.order().getTotal().cents()).isEqualTo(6300);
        assertThat(result.whatsappUrl()).startsWith("https://wa.me/5511988887777?text=");
        assertThat(result.pixPayload()).isNotBlank().contains("pix@burger.com");
        verify(productRepository).findAllByStoreIdAndIds(store.getId(), Set.of(burger.getId()));
    }
}
