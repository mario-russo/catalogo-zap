package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("E-mail é obrigatório.");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 180 || !EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new InvalidDomainValueException("E-mail inválido.");
        }
        value = normalized;
    }

    public static Email of(String raw) {
        return new Email(raw);
    }
}
