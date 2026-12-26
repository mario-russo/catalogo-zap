package br.com.mariorusso.vendazap.domain;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.OrderItem;
import br.com.mariorusso.vendazap.domain.model.Product;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.policy.PixPayloadGenerator;
import br.com.mariorusso.vendazap.domain.policy.WhatsAppMessageFormatter;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderAndPoliciesTest {

    private Store openStoreWithFee() {
        Store store = Store.create(UUID.randomUUID(), "Doceria da Ana", Slug.of("doceria-da-ana"), PhoneNumber.of("11988887777"));
        store.updateSettings(
                "Doceria da Ana",
                Slug.of("doceria-da-ana"),
                PhoneNumber.of("11988887777"),
                "Doces artesanais",
                null,
                HexColor.DEFAULT,
                Money.ofCents(600),
                "ana@doceria.com.br",
                true
        );
        return store;
    }

    @Test
    void shouldPlaceDeliveryOrderComputingTotalsAndFormattingWhatsAppAndPix() {
        Store store = openStoreWithFee();
        Product bolo = Product.create(store.getId(), null, "Bolo de Pote", "Ninho", Money.ofCents(1500), null, true, 0);
        OrderItem item = OrderItem.fromProduct(bolo, 2, "Com colher");

        Order order = Order.place(
                store,
                1001L,
                "Carlos Silva",
                PhoneNumber.of("11977776666"),
                DeliveryType.DELIVERY,
                "Rua das Flores, 123",
                PaymentMethod.PIX,
                null,
                "Tocar interfone",
                List.of(item)
        );

        assertThat(order.getSubtotal().cents()).isEqualTo(3000);
        assertThat(order.getDeliveryFee().cents()).isEqualTo(600);
        assertThat(order.getTotal().cents()).isEqualTo(3600);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEW);

        String url = WhatsAppMessageFormatter.buildWhatsAppUrl(store, order);
        assertThat(url).startsWith("https://wa.me/5511988887777?text=");
        assertThat(WhatsAppMessageFormatter.formatMessage(store, order))
                .contains("Pedido #1001")
                .contains("2x Bolo de Pote")
                .contains("Rua das Flores, 123")
                .contains("36,00");

        String pix = PixPayloadGenerator.generate(store.getPixKey(), store.getName(), order.getTotal(), "PED1001");
        assertThat(pix)
                .startsWith("000201")
                .contains("br.gov.bcb.pix")
                .contains("ana@doceria.com.br")
                .contains("540536.00")
                .matches(".*6304[0-9A-F]{4}$");
    }

    @Test
    void pickupOrderShouldNotChargeDeliveryFee() {
        Store store = openStoreWithFee();
        Product brownie = Product.create(store.getId(), null, "Brownie", null, Money.ofCents(1000), null, true, 0);

        Order order = Order.place(
                store, 1L, "Maria", null,
                DeliveryType.PICKUP, null,
                PaymentMethod.CASH, Money.ofCents(2000), null,
                List.of(OrderItem.fromProduct(brownie, 1, null))
        );

        assertThat(order.getDeliveryFee()).isEqualTo(Money.zero());
        assertThat(order.getTotal().cents()).isEqualTo(1000);
        assertThat(order.getChangeFor().cents()).isEqualTo(2000);
    }

    @Test
    void shouldRejectClosedStoreInvalidChangeAndInvalidStatusTransition() {
        Store store = openStoreWithFee();
        Product brownie = Product.create(store.getId(), null, "Brownie", null, Money.ofCents(1000), null, true, 0);

        assertThatThrownBy(() -> Order.place(
                store, 1L, "Maria", null,
                DeliveryType.PICKUP, null,
                PaymentMethod.CASH, Money.ofCents(500), null,
                List.of(OrderItem.fromProduct(brownie, 1, null))
        )).isInstanceOf(InvalidDomainValueException.class);

        Order order = Order.place(
                store, 2L, "Maria", null,
                DeliveryType.PICKUP, null,
                PaymentMethod.PIX, null, null,
                List.of(OrderItem.fromProduct(brownie, 1, null))
        );
        order.transitionTo(OrderStatus.DELIVERED);
        assertThatThrownBy(() -> order.transitionTo(OrderStatus.CANCELED))
                .isInstanceOf(BusinessRuleException.class);

        store.updateSettings(store.getName(), store.getSlug(), store.getWhatsapp(), null, null, HexColor.DEFAULT, Money.zero(), null, false);
        assertThatThrownBy(() -> Order.place(
                store, 3L, "Maria", null,
                DeliveryType.PICKUP, null,
                PaymentMethod.PIX, null, null,
                List.of(OrderItem.fromProduct(brownie, 1, null))
        )).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("fechada");
    }
}
