package br.com.mariorusso.vendazap.domain;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.policy.ImageSignatureValidator;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageSignatureValidatorTest {

    @Test
    void shouldAcceptValidJpegPngAndWebpSignatures() {
        byte[] jpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] png = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        byte[] webp = "RIFF1234WEBP".getBytes(StandardCharsets.US_ASCII);

        assertThat(ImageSignatureValidator.detectAndValidateMimeType(jpeg)).isEqualTo("image/jpeg");
        assertThat(ImageSignatureValidator.detectAndValidateMimeType(png)).isEqualTo("image/png");
        assertThat(ImageSignatureValidator.detectAndValidateMimeType(webp)).isEqualTo("image/webp");
    }

    @Test
    void shouldRejectSpoofedHtmlOrSvgPayloads() {
        byte[] htmlPayload = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);
        byte[] svgPayload = "<svg xmlns='http://www.w3.org/2000/svg'></svg>".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> ImageSignatureValidator.detectAndValidateMimeType(htmlPayload))
                .isInstanceOf(InvalidDomainValueException.class);
        assertThatThrownBy(() -> ImageSignatureValidator.detectAndValidateMimeType(svgPayload))
                .isInstanceOf(InvalidDomainValueException.class);
    }
}
