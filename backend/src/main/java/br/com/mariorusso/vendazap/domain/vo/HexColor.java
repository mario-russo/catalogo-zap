package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.util.Locale;
import java.util.regex.Pattern;

public record HexColor(String value) {

    private static final Pattern HEX_PATTERN = Pattern.compile("^#[0-9A-F]{6}$");
    public static final HexColor DEFAULT = new HexColor("#059669");

    public HexColor {
        if (value == null || value.isBlank()) {
            value = "#059669";
        } else {
            String normalized = value.trim().toUpperCase(Locale.ROOT);
            if (!HEX_PATTERN.matcher(normalized).matches()) {
                throw new InvalidDomainValueException("Cor primária inválida. Use formato hexadecimal #RRGGBB.");
            }
            value = normalized;
        }
    }

    public static HexColor of(String raw) {
        return new HexColor(raw);
    }
}
