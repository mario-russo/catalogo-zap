package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

public record PhoneNumber(String digits) {

    public PhoneNumber {
        if (digits == null || digits.isBlank()) {
            throw new InvalidDomainValueException("Número de WhatsApp é obrigatório.");
        }
        String cleaned = digits.replaceAll("\\D", "");
        if (cleaned.length() == 10 || cleaned.length() == 11) {
            cleaned = "55" + cleaned;
        }
        if (cleaned.length() < 12 || cleaned.length() > 15) {
            throw new InvalidDomainValueException("Número de WhatsApp inválido. Informe DDD + número.");
        }
        digits = cleaned;
    }

    public static PhoneNumber of(String raw) {
        return new PhoneNumber(raw);
    }
}
