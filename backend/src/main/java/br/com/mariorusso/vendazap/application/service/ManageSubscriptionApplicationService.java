package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.PlatformBillingSettings;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.policy.PixPayloadGenerator;
import br.com.mariorusso.vendazap.domain.port.in.ManageSubscriptionUseCase;
import br.com.mariorusso.vendazap.domain.port.out.StoreRepository;
import br.com.mariorusso.vendazap.domain.vo.BillingCycle;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public final class ManageSubscriptionApplicationService implements ManageSubscriptionUseCase {

    private final StoreRepository storeRepository;
    private final PlatformBillingSettings billingSettings;

    public ManageSubscriptionApplicationService(
            StoreRepository storeRepository,
            PlatformBillingSettings billingSettings
    ) {
        this.storeRepository = storeRepository;
        this.billingSettings = billingSettings;
    }

    @Override
    public SubscriptionInfo getSubscriptionInfo(UUID storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));
        return new SubscriptionInfo(store, billingSettings);
    }

    @Override
    public UpgradePixCharge generateUpgradePix(UUID storeId, BillingCycle cycle) {
        if (cycle == null) {
            throw new InvalidDomainValueException("Ciclo de cobrança é obrigatório (MONTHLY ou ANNUAL).");
        }
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Loja não encontrada."));

        if (!billingSettings.isPixConfigured()) {
            throw new BusinessRuleException(
                    "PLATFORM_PIX_NOT_CONFIGURED",
                    "Chave Pix da plataforma ainda não configurada. Entre em contato pelo suporte para ativar o Plano Pro."
            );
        }

        String prefix = cycle == BillingCycle.ANNUAL ? "PROA" : "PROM";
        String shortId = store.getId().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        String txid = prefix + shortId;

        String pixPayload = PixPayloadGenerator.generate(
                billingSettings.pixKey(),
                billingSettings.pixReceiverName(),
                cycle.price(),
                txid
        );

        String message = "Olá! Fiz o Pix do Plano Pro (" + cycle.label() + " - " + cycle.price().formatBrl()
                + ") para a loja *" + store.getName() + "* (slug: " + store.getSlug().value() + ").\n"
                + "Segue o comprovante para ativação!";

        String whatsappUrl = null;
        if (billingSettings.isWhatsAppConfigured()) {
            String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8).replace("+", "%20");
            whatsappUrl = "https://wa.me/" + billingSettings.whatsapp() + "?text=" + encoded;
        }

        return new UpgradePixCharge(
                cycle,
                cycle.days(),
                cycle.price().cents(),
                pixPayload,
                whatsappUrl,
                message
        );
    }
}
