package br.com.mariorusso.vendazap.domain.policy;

import br.com.mariorusso.vendazap.domain.vo.Money;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Generates standard Brazilian Pix Copia e Cola (EMVCo BR Code) with CRC16-CCITT.
 */
public final class PixPayloadGenerator {

    private PixPayloadGenerator() {
    }

    public static String generate(String pixKey, String merchantName, Money amount, String txId) {
        if (pixKey == null || pixKey.isBlank()) {
            return null;
        }
        String cleanName = sanitizeAscii(merchantName == null ? "LOJA" : merchantName, 25);
        String cleanTxId = sanitizeTxId(txId == null ? "***" : txId);

        String merchantAccountInfo = tlv("00", "br.gov.bcb.pix") + tlv("01", pixKey.trim());

        StringBuilder payload = new StringBuilder();
        payload.append(tlv("00", "01")); // Payload Format Indicator
        payload.append(tlv("26", merchantAccountInfo)); // Merchant Account Info
        payload.append(tlv("52", "0000")); // Merchant Category Code
        payload.append(tlv("53", "986")); // Currency (BRL)
        if (amount != null && amount.isPositive()) {
            payload.append(tlv("54", String.format(Locale.ROOT, "%.2f", amount.cents() / 100.0)));
        }
        payload.append(tlv("58", "BR"));
        payload.append(tlv("59", cleanName));
        payload.append(tlv("60", "BRASIL"));
        payload.append(tlv("62", tlv("05", cleanTxId)));
        payload.append("6304"); // CRC16 tag + length

        String crc = crc16Ccitt(payload.toString());
        return payload.append(crc).toString();
    }

    private static String tlv(String id, String value) {
        return id + String.format(Locale.ROOT, "%02d", value.length()) + value;
    }

    private static String sanitizeAscii(String input, int maxLen) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replaceAll("[^A-Za-z0-9 ]", "")
                .trim()
                .toUpperCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return "LOJA";
        }
        return normalized.length() > maxLen ? normalized.substring(0, maxLen) : normalized;
    }

    private static String sanitizeTxId(String input) {
        String cleaned = input.replaceAll("[^A-Za-z0-9]", "");
        if (cleaned.isEmpty()) {
            return "***";
        }
        return cleaned.length() > 25 ? cleaned.substring(0, 25) : cleaned;
    }

    private static String crc16Ccitt(String input) {
        int crc = 0xFFFF;
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ 0x1021;
                } else {
                    crc <<= 1;
                }
                crc &= 0xFFFF;
            }
        }
        return String.format(Locale.ROOT, "%04X", crc);
    }
}
