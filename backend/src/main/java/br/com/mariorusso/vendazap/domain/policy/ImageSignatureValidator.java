package br.com.mariorusso.vendazap.domain.policy;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

/**
 * Validates actual image magic bytes instead of trusting spoofable HTTP Content-Type headers.
 */
public final class ImageSignatureValidator {

    private ImageSignatureValidator() {
    }

    public static String detectAndValidateMimeType(byte[] data) {
        if (data == null || data.length < 12) {
            throw new InvalidDomainValueException("Arquivo de imagem inválido ou corrompido.");
        }

        // JPEG: FF D8 FF
        if ((data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if ((data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A) {
            return "image/png";
        }

        // WebP: "RIFF" .... "WEBP"
        if (data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') {
            return "image/webp";
        }

        throw new InvalidDomainValueException("Conteúdo do arquivo não corresponde a uma imagem PNG, JPG ou WEBP válida.");
    }
}
