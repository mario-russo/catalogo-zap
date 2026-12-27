package br.com.mariorusso.vendazap.domain.vo;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Ensures stored image URLs strictly point to an uploaded asset owned by the same store,
 * blocking external tracking URLs, javascript:/data: schemes, path traversal, and cross-tenant references.
 */
public final class StoreImagePath {

    private static final Pattern FILENAME_PATTERN =
            Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|png|webp)$");

    private StoreImagePath() {
    }

    public static String validateOptional(UUID storeId, String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return null;
        }
        String trimmed = rawPath.trim();
        String expectedPrefix = "/uploads/" + storeId + "/";
        if (!trimmed.startsWith(expectedPrefix)) {
            throw new InvalidDomainValueException("URL de imagem inválida ou não pertence à sua loja.");
        }
        String filename = trimmed.substring(expectedPrefix.length());
        if (!FILENAME_PATTERN.matcher(filename).matches()) {
            throw new InvalidDomainValueException("Caminho de imagem inválido.");
        }
        return trimmed;
    }
}
