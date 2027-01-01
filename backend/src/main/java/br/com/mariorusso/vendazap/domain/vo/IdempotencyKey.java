package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.util.regex.Pattern;

public record IdempotencyKey(String value) {

    private static final Pattern VALID_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{8,64}$");

    public IdempotencyKey {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("Chave de idempotência não pode ser vazia.");
        }
        String normalized = value.trim();
        if (!VALID_PATTERN.matcher(normalized).matches()) {
            throw new InvalidDomainValueException(
                    "Chave de idempotência inválida (use 8 a 64 caracteres alfanuméricos, '.', '_' ou '-')."
            );
        }
        value = normalized;
    }

    public static IdempotencyKey of(String raw) {
        return new IdempotencyKey(raw);
    }

    public static IdempotencyKey ofNullable(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return new IdempotencyKey(raw);
    }
}
