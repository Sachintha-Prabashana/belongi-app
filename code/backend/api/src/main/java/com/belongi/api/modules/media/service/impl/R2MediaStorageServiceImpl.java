package com.belongi.api.modules.media.service.impl;

import com.belongi.api.common.exception.MediaStorageException;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.DetectedImageFormat;
import com.belongi.api.modules.media.model.MediaFolder;
import com.belongi.api.modules.media.model.UploadedMedia;
import com.belongi.api.modules.media.service.MediaStorageService;
import com.belongi.api.modules.media.validation.ImageFileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class R2MediaStorageServiceImpl implements MediaStorageService {

    private static final String IMMUTABLE_CACHE_CONTROL = "public, max-age=31536000, immutable";

    private final S3Client r2S3Client;
    private final R2StorageProperties properties;
    private final ImageFileValidator imageFileValidator;

    @Override
    public UploadedMedia uploadImage(MultipartFile file, MediaFolder folder) {
        ensureConfigured();
        DetectedImageFormat format = imageFileValidator.validateSingle(file);
        return doUpload(file, folder, format);
    }

    @Override
    public List<UploadedMedia> uploadImages(
            List<MultipartFile> files,
            MediaFolder folder,
            int maxAllowedCount
    ) {
        ensureConfigured();
        List<DetectedImageFormat> formats = imageFileValidator.validateBatch(files, maxAllowedCount);

        List<UploadedMedia> uploaded = new ArrayList<>(files.size());
        try {
            for (int i = 0; i < files.size(); i++) {
                uploaded.add(doUpload(files.get(i), folder, formats.get(i)));
            }
            return uploaded;
        } catch (RuntimeException ex) {
            if (!uploaded.isEmpty()) {
                log.warn("Batch R2 upload failed after {} object(s); rolling back uploaded objects", uploaded.size());
                List<String> keys = uploaded.stream()
                        .map(UploadedMedia::getStorageKey)
                        .toList();
                deleteMediaBatch(keys);
            }
            throw ex;
        }
    }

    @Override
    public void deleteMedia(String storageKey) {
        if (!StringUtils.hasText(storageKey)) {
            return;
        }
        if (!properties.isConfigured()) {
            log.warn("Skipping R2 delete for storageKey={} because Cloudflare R2 is not configured", storageKey);
            return;
        }

        try {
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(properties.getBucketName().trim())
                    .key(storageKey.trim())
                    .build();
            r2S3Client.deleteObject(request);
        } catch (Exception ex) {
            log.error("Failed to delete R2 object key={}: {}", storageKey, ex.getMessage());
            throw new MediaStorageException("Failed to delete image from cloud storage", ex);
        }
    }

    @Override
    public void deleteMediaBatch(Collection<String> storageKeys) {
        if (storageKeys == null || storageKeys.isEmpty() || !properties.isConfigured()) {
            return;
        }
        for (String key : storageKeys) {
            if (StringUtils.hasText(key)) {
                try {
                    deleteMedia(key);
                } catch (Exception ex) {
                    log.warn("Best-effort R2 cleanup failed for key={}: {}", key, ex.getMessage());
                }
            }
        }
    }

    private UploadedMedia doUpload(
            MultipartFile file,
            MediaFolder folder,
            DetectedImageFormat format
    ) {
        String folderPath = folder.resolvePath(properties.getBaseFolder());
        String uniqueName = UUID.randomUUID().toString().replace("-", "") + "." + format.getExtension();
        String objectKey = folderPath + "/" + uniqueName;

        try {
            byte[] bytes = file.getBytes();
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(properties.getBucketName().trim())
                    .key(objectKey)
                    .contentType(format.getMimeType())
                    .contentLength((long) bytes.length)
                    .cacheControl(IMMUTABLE_CACHE_CONTROL)
                    .build();

            r2S3Client.putObject(putRequest, RequestBody.fromBytes(bytes));

            return UploadedMedia.builder()
                    .url(properties.buildPublicUrl(objectKey))
                    .storageKey(objectKey)
                    .contentType(format.getMimeType())
                    .bytes(bytes.length)
                    .build();
        } catch (Exception ex) {
            log.error("Cloudflare R2 upload failed for key {}: {}", objectKey, ex.getMessage());
            throw new MediaStorageException("Failed to upload image to cloud storage", ex);
        }
    }

    private void ensureConfigured() {
        if (!properties.isConfigured()) {
            throw new MediaStorageException(
                    "Image storage service is not configured. Please check Cloudflare R2 environment settings."
            );
        }
    }
}
