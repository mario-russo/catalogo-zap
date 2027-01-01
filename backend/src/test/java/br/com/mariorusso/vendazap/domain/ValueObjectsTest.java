package br.com.mariorusso.vendazap.domain;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.vo.Email;
import br.com.mariorusso.vendazap.domain.vo.HexColor;
import br.com.mariorusso.vendazap.domain.vo.IdempotencyKey;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Plan;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import br.com.mariorusso.vendazap.domain.vo.StoreImagePath;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValueObjectsTest {

    @Test
    void moneyShouldCalculateAndFormatBrl() {
        Money unit = Money.ofCents(1250);
        Money total = unit.multiply(3).add(Money.ofCents(500));

        assertThat(total.cents()).isEqualTo(4250);
        assertThat(total.formatBrl()).isEqualTo("R$ 42,50");
        assertThat(Money.zero().formatBrl()).isEqualTo("R$ 0,00");
        assertThat(Money.ofCents(5).formatBrl()).isEqualTo("R$ 0,05");
        assertThat(Money.ofCents(123456).formatBrl()).isEqualTo("R$ 1.234,56");
        assertThatThrownBy(() -> Money.ofCents(-1))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void slugShouldNormalizeAccentsAndRejectReservedNames() {
        assertThat(Slug.fromText("Doceria da Vovó & Cia!").value()).isEqualTo("doceria-da-vovo-cia");
        assertThat(Slug.of("  Minha-Loja-01 ").value()).isEqualTo("minha-loja-01");

        assertThatThrownBy(() -> Slug.of("admin"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> Slug.of("ab"))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void phoneNumberShouldNormalizeBrazilianDigits() {
        PhoneNumber phone = PhoneNumber.of("(11) 98765-4321");
        assertThat(phone.digits()).isEqualTo("5511987654321");

        PhoneNumber withCountry = PhoneNumber.of("+55 21 99999-8888");
        assertThat(withCountry.digits()).isEqualTo("5521999998888");

        assertThatThrownBy(() -> PhoneNumber.of("12345"))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void emailAndHexColorShouldValidateAndNormalize() {
        assertThat(Email.of("  Mario@Example.COM ").value()).isEqualTo("mario@example.com");
        assertThatThrownBy(() -> Email.of("invalido")).isInstanceOf(InvalidDomainValueException.class);

        assertThat(HexColor.of("#ff00aa").value()).isEqualTo("#FF00AA");
        assertThat(HexColor.of("").value()).isEqualTo("#059669");
        assertThatThrownBy(() -> HexColor.of("red")).isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void planAndOrderStatusRulesShouldHold() {
        assertThat(Plan.FREE.allowsAdditionalProduct(9)).isTrue();
        assertThat(Plan.FREE.allowsAdditionalProduct(10)).isFalse();
        assertThat(Plan.FREE.allowsDashboard()).isFalse();
        assertThat(Plan.PRO.allowsAdditionalProduct(1000)).isTrue();
        assertThat(Plan.PRO.allowsDashboard()).isTrue();

        assertThat(OrderStatus.NEW.canTransitionTo(OrderStatus.CONFIRMED)).isTrue();
        assertThat(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.DELIVERED)).isTrue();
        assertThat(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELED)).isFalse();
        assertThat(OrderStatus.CANCELED.canTransitionTo(OrderStatus.NEW)).isFalse();
    }

    @Test
    void paginationShouldCapSizeAndComputePages() {
        PageQuery capped = PageQuery.of(1, 500);
        assertThat(capped.size()).isEqualTo(PageQuery.MAX_SIZE);
        assertThat(capped.offset()).isEqualTo(100);

        PageResult<String> page = PageResult.of(List.of("a", "b"), new PageQuery(0, 2), 5);
        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(page.hasNext()).isTrue();
    }

    @Test
    void storeImagePathShouldOnlyAllowOwnStoreUploadedImages() {
        UUID storeA = UUID.randomUUID();
        UUID storeB = UUID.randomUUID();
        String valid = "/uploads/" + storeA + "/" + UUID.randomUUID() + ".jpg";

        assertThat(StoreImagePath.validateOptional(storeA, null)).isNull();
        assertThat(StoreImagePath.validateOptional(storeA, valid)).isEqualTo(valid);

        assertThatThrownBy(() -> StoreImagePath.validateOptional(storeA, "/uploads/" + storeB + "/" + UUID.randomUUID() + ".jpg"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> StoreImagePath.validateOptional(storeA, "https://evil.example.com/pixel.png"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> StoreImagePath.validateOptional(storeA, "javascript:alert(1)"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> StoreImagePath.validateOptional(storeA, "/uploads/" + storeA + "/../../etc/passwd"))
                .isInstanceOf(InvalidDomainValueException.class);
    }

    @Test
    void idempotencyKeyShouldValidateFormatAndAllowNull() {
        String uuid = UUID.randomUUID().toString();
        assertThat(IdempotencyKey.ofNullable(null)).isNull();
        assertThat(IdempotencyKey.ofNullable("   ")).isNull();
        assertThat(IdempotencyKey.of("  " + uuid + "  ").value()).isEqualTo(uuid);

        assertThatThrownBy(() -> IdempotencyKey.of("short"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> IdempotencyKey.of("invalid key with spaces!"))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> IdempotencyKey.of("a".repeat(65)))
                .isInstanceOf(InvalidDomainValueException.class);
    }
}
