package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.PlatformBillingSettings;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.vo.BillingCycle;

import java.util.UUID;

public interface ManageSubscriptionUseCase {

    SubscriptionInfo getSubscriptionInfo(UUID storeId);

    UpgradePixCharge generateUpgradePix(UUID storeId, BillingCycle cycle);

    record SubscriptionInfo(
            Store store,
            PlatformBillingSettings billing
    ) {}

    record UpgradePixCharge(
            BillingCycle cycle,
            int days,
            long amountCents,
            String pixPayload,
            String whatsappUrl,
            String whatsappMessage
    ) {}
}
