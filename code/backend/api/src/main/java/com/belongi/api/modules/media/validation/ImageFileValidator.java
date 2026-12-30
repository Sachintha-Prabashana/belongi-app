package com.belongi.api.modules.media.validation;

import com.belongi.api.common.exception.BadRequestException;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.DetectedImageFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ImageFileValidator {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpeg",
            "jpg",
            "png",
            "webp"
    );

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    private final R2StorageProperties properties;

    public List<DetectedImageFormat> validateBatch(List<MultipartFile> files, int maxAllowedCount) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException("At least one image file is required");
        }
        if (files.size() > maxAllowedCount) {
            throw new BadRequestException(
                    "A maximum of " + maxAllowedCount + " images can be uploaded"
            );
        }
        List<DetectedImageFormat> formats = new ArrayList<>(files.size());
        for (MultipartFile file : files) {
            formats.add(validateSingle(file));
        }
        return formats;
    }

    public DetectedImageFormat validateSingle(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image file must not be empty");
        }

        long maxBytes = properties.getMaxImageSizeBytes();
        if (file.getSize() > maxBytes) {
            long maxMb = Math.max(1L, maxBytes / (1024 * 1024));
            throw new BadRequestException("Image exceeds maximum allowed size of " + maxMb + " MB");
        }

        validateExtensionIfPresent(file.getOriginalFilename());

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BadRequestException(
                    "Unsupported image type. Allowed formats: JPEG, JPG, PNG, WebP"
            );
        }

        return detectMagicBytes(file);
    }

    private void validateExtensionIfPresent(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return;
        }
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < originalFilename.length() - 1) {
            String ext = originalFilename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new BadRequestException(
                        "Unsupported file extension '." + ext + "'. Allowed formats: JPEG, JPG, PNG, WebP"
                );
            }
        }
    }

    private DetectedImageFormat detectMagicBytes(MultipartFile file) {
        byte[] header = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(header, 0, header.length);
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded image file");
        }

        DetectedImageFormat detected = resolveSignature(header, read);
        if (detected == null) {
            throw new BadRequestException(
                    "File content does not match a valid JPEG, JPG, PNG, or WebP image"
            );
        }
        return detected;
    }

    private DetectedImageFormat resolveSignature(byte[] h, int read) {
        // JPEG / JPG: FF D8 FF
        if (read >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return DetectedImageFormat.JPEG;
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (read >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 0x50 && h[2] == 0x4E && h[3] == 0x47
                && h[4] == 0x0D && h[5] == 0x0A && h[6] == 0x1A && h[7] == 0x0A) {
            return DetectedImageFormat.PNG;
        }

        // WebP: "RIFF" + 4-byte size + "WEBP"
        if (read >= 12) {
            String riff = new String(h, 0, 4, StandardCharsets.US_ASCII);
            String webp = new String(h, 8, 4, StandardCharsets.US_ASCII);
            if ("RIFF".equals(riff) && "WEBP".equals(webp)) {
                return DetectedImageFormat.WEBP;
            }
        }

        return null;
    }
}
