package br.com.mariorusso.vendazap.application;

import br.com.mariorusso.vendazap.application.service.ManageSubscriptionApplicationService;
import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.model.PlatformBillingSettings;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.port.in.ManageSubscriptionUseCase;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.vo.BillingCycle;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;
import br.com.mariorusso.vendazap.domain.vo.Plan;
import br.com.mariorusso.vendazap.domain.vo.Slug;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionAndPlanTest {

    @Mock StoreRepository storeRepository;

    @Test
    void storePlanLifecycleShouldHandleActivationRenewalWarningAndExpiration() {
        Instant day0 = Instant.parse("2027-01-01T12:00:00Z");
        Store store = Store.create(UUID.randomUUID(), "Doceria Teste", Slug.of("doceria-teste"), PhoneNumber.of("11988887777"));

        // Starts FREE: dashboard locked, watermark on, max 10 products
        assertThat(store.effectivePlan(day0)).isEqualTo(Plan.FREE);
        assertThatThrownBy(() -> store.assertCanViewDashboard(day0))
                .isInstanceOf(BusinessRuleException.class);

        // Activate PRO for 30 days
        store.activateProForDays(30, day0);
        assertThat(store.effectivePlan(day0)).isEqualTo(Plan.PRO);
        assertThat(store.isPlanExpiringSoon(day0)).isFalse();
        assertThat(store.daysUntilPlanExpiration(day0)).isEqualTo(30);
        store.assertCanViewDashboard(day0);

        // 4 days before expiration -> 5-day warning activates
        Instant day26 = day0.plus(Duration.ofDays(26));
        assertThat(store.effectivePlan(day26)).isEqualTo(Plan.PRO);
        assertThat(store.isPlanExpiringSoon(day26)).isTrue();
        assertThat(store.daysUntilPlanExpiration(day26)).isEqualTo(4);

        // Renewing early adds +30 days on top of current expiration (total 34 days left from day26)
        store.activateProForDays(30, day26);
        assertThat(store.daysUntilPlanExpiration(day26)).isEqualTo(34);
        assertThat(store.isPlanExpiringSoon(day26)).isFalse();

        // After expiration -> effective plan falls back to FREE & dashboard locked
        Instant afterExpiry = day0.plus(Duration.ofDays(61));
        assertThat(store.isProExpired(afterExpiry)).isTrue();
        assertThat(store.effectivePlan(afterExpiry)).isEqualTo(Plan.FREE);
        assertThatThrownBy(() -> store.assertCanViewDashboard(afterExpiry))
                .isInstanceOf(BusinessRuleException.class);

        // Downgrade clears planExpiresAt
        store.downgradeToFree();
        assertThat(store.getPlan()).isEqualTo(Plan.FREE);
        assertThat(store.getPlanExpiresAt()).isNull();
        assertThat(store.isProExpired(afterExpiry)).isFalse();
    }

    @Test
    void generateUpgradePixShouldProduceValidEmvCoPayloadForMonthlyAndAnnual() {
        Store store = Store.create(UUID.randomUUID(), "Doceria Ana", Slug.of("doceria-ana"), PhoneNumber.of("11988887777"));
        when(storeRepository.findById(store.getId())).thenReturn(Optional.of(store));

        PlatformBillingSettings settings = new PlatformBillingSettings(
                "pix@catalogozap.app.br",
                "CATALOGOZAP",
                "5511999998888",
                BillingCycle.MONTHLY.price(),
                BillingCycle.ANNUAL.price()
        );
        ManageSubscriptionApplicationService service = new ManageSubscriptionApplicationService(storeRepository, settings);

        ManageSubscriptionUseCase.UpgradePixCharge monthly = service.generateUpgradePix(store.getId(), BillingCycle.MONTHLY);
        assertThat(monthly.amountCents()).isEqualTo(5999);
        assertThat(monthly.days()).isEqualTo(30);
        assertThat(monthly.pixPayload())
                .startsWith("000201")
                .contains("pix@catalogozap.app.br")
                .contains("540559.99")
                .matches(".*6304[0-9A-F]{4}$");
        assertThat(monthly.whatsappUrl()).startsWith("https://wa.me/5511999998888?text=");

        ManageSubscriptionUseCase.UpgradePixCharge annual = service.generateUpgradePix(store.getId(), BillingCycle.ANNUAL);
        assertThat(annual.amountCents()).isEqualTo(59999);
        assertThat(annual.days()).isEqualTo(365);
        assertThat(annual.pixPayload())
                .contains("5406599.99")
                .matches(".*6304[0-9A-F]{4}$");
    }
}
