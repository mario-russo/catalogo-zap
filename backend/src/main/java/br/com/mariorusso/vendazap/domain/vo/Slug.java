package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public record Slug(String value) {

    private static final Pattern VALID_SLUG = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private static final Set<String> RESERVED = Set.of(
            "admin", "api", "auth", "login", "register", "loja", "lojas",
            "uploads", "assets", "static", "health", "metrics", "openapi", "swagger", "app"
    );

    public Slug {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("Slug da loja é obrigatório.");
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() < 3 || normalized.length() > 60) {
            throw new InvalidDomainValueException("Slug deve ter entre 3 e 60 caracteres.");
        }
        if (!VALID_SLUG.matcher(normalized).matches()) {
            throw new InvalidDomainValueException("Slug deve conter apenas letras minúsculas, números e hífens.");
        }
        if (RESERVED.contains(normalized)) {
            throw new InvalidDomainValueException("Este slug é reservado pelo sistema: " + normalized);
        }
        value = normalized;
    }

    public static Slug of(String raw) {
        return new Slug(raw);
    }

    public static Slug fromText(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidDomainValueException("Texto para gerar slug não pode ser vazio.");
        }
        String ascii = DIACRITICS.matcher(Normalizer.normalize(text.trim(), Normalizer.Form.NFD)).replaceAll("");
        String slugged = NON_ALNUM.matcher(ascii.toLowerCase(Locale.ROOT))
                .replaceAll("-")
                .replaceAll("^-+|-+$", "");
        if (slugged.length() > 60) {
            slugged = slugged.substring(0, 60).replaceAll("-+$", "");
        }
        return new Slug(slugged);
    }
}
