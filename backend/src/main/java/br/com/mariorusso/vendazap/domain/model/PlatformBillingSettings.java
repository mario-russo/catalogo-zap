package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.vo.Money;

public record PlatformBillingSettings(
        String pixKey,
        String pixReceiverName,
        String whatsapp,
        Money monthlyPrice,
        Money annualPrice
) {
    public boolean isPixConfigured() {
        return pixKey != null && !pixKey.isBlank();
    }

    public boolean isWhatsAppConfigured() {
        return whatsapp != null && !whatsapp.isBlank();
    }
}
