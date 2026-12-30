package com.belongi.api.media.validation;

import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.DetectedImageFormat;
import com.belongi.api.modules.media.validation.ImageFileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageFileValidatorTest {

    private R2StorageProperties properties;
    private ImageFileValidator validator;

    @BeforeEach
    void setUp() {
        properties = new R2StorageProperties();
        validator = new ImageFileValidator(properties);
    }

    @Test
    void validateSingle_defaultsMaxSizeToFiveMegabytesAndAcceptsJpegJpgPngAndWebp() {
        assertThat(properties.getMaxImageSizeBytes()).isEqualTo(5L * 1024 * 1024);

        MockMultipartFile jpeg = new MockMultipartFile(
                "file", "wallet.jpeg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1}
        );
        MockMultipartFile jpg = new MockMultipartFile(
                "file", "wallet.jpg", "image/jpg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1}
        );
        MockMultipartFile png = new MockMultipartFile(
                "file", "phone.png", "image/png",
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13}
        );
        MockMultipartFile webp = new MockMultipartFile(
                "file", "keys.webp", "image/webp",
                "RIFF\u0010\u0000\u0000\u0000WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1)
        );

        assertThat(validator.validateSingle(jpeg)).isEqualTo(DetectedImageFormat.JPEG);
        assertThat(validator.validateSingle(jpg)).isEqualTo(DetectedImageFormat.JPEG);
        assertThat(validator.validateSingle(png)).isEqualTo(DetectedImageFormat.PNG);
        assertThat(validator.validateSingle(webp)).isEqualTo(DetectedImageFormat.WEBP);
    }

    @Test
    void validateSingle_rejectsHeicSpoofedExtensionsEmptyAndFilesOver5MB() {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.jpg", "image/jpeg", new byte[0]);
        assertThatThrownBy(() -> validator.validateSingle(empty))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("must not be empty");

        MockMultipartFile heicExt = new MockMultipartFile(
                "file", "iphone.heic", "image/heic",
                "\u0000\u0000\u0000\u0018ftypheic\u0000\u0000\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1)
        );
        assertThatThrownBy(() -> validator.validateSingle(heicExt))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Allowed formats: JPEG, JPG, PNG, WebP");

        MockMultipartFile heicRenamedToJpg = new MockMultipartFile(
                "file", "iphone.jpg", "image/jpeg",
                "\u0000\u0000\u0000\u0018ftypheic\u0000\u0000\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1)
        );
        assertThatThrownBy(() -> validator.validateSingle(heicRenamedToJpg))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not match a valid JPEG, JPG, PNG, or WebP");

        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "exploit.png", "image/png",
                "<html>not an image file</html>".getBytes(StandardCharsets.UTF_8)
        );
        assertThatThrownBy(() -> validator.validateSingle(spoofed))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not match a valid");

        properties.setMaxImageSizeBytes(1024);
        byte[] oversizedBytes = new byte[2048];
        oversizedBytes[0] = (byte) 0xFF;
        oversizedBytes[1] = (byte) 0xD8;
        oversizedBytes[2] = (byte) 0xFF;
        MockMultipartFile oversized = new MockMultipartFile("file", "huge.jpg", "image/jpeg", oversizedBytes);
        assertThatThrownBy(() -> validator.validateSingle(oversized))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("exceeds maximum allowed size");
    }

    @Test
    void validateBatch_enforcesNonEmptyAndMaxItemImageCount() {
        MockMultipartFile validJpeg = new MockMultipartFile(
                "files", "1.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}
        );

        assertThatThrownBy(() -> validator.validateBatch(List.of(), 4))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("At least one image");

        List<MultipartFile> fiveImages = List.of(validJpeg, validJpeg, validJpeg, validJpeg, validJpeg);
        assertThatThrownBy(() -> validator.validateBatch(fiveImages, 4))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("maximum of 4 images");
    }
}
