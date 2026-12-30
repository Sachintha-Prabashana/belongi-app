package com.belongi.api.media.service.impl;

import com.belongi.api.common.exception.MediaStorageException;
import com.belongi.api.modules.media.config.R2StorageProperties;
import com.belongi.api.modules.media.model.MediaFolder;
import com.belongi.api.modules.media.model.UploadedMedia;
import com.belongi.api.modules.media.service.impl.R2MediaStorageServiceImpl;
import com.belongi.api.modules.media.validation.ImageFileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class R2MediaStorageServiceImplTest {

    @Mock
    private S3Client r2S3Client;

    private R2StorageProperties properties;
    private R2MediaStorageServiceImpl storageService;

    @BeforeEach
    void setUp() {
        properties = new R2StorageProperties();
        properties.setEnabled(true);
        properties.setAccountId("acc-12345");
        properties.setAccessKeyId("r2-access-key");
        properties.setSecretAccessKey("r2-secret-key");
        properties.setBucketName("belongi-media");
        properties.setPublicBaseUrl("https://pub-demo123.r2.dev/");
        properties.setBaseFolder("belongi");

        ImageFileValidator validator = new ImageFileValidator(properties);
        storageService = new R2MediaStorageServiceImpl(r2S3Client, properties, validator);
    }

    @Test
    void uploadImage_putsObjectToR2BucketAndBuildsPublicCdnUrl() {
        MockMultipartFile file = validJpeg("wallet.jpeg");
        when(r2S3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().eTag("etag-1").build());

        UploadedMedia media = storageService.uploadImage(file, MediaFolder.ITEMS);

        ArgumentCaptor<PutObjectRequest> reqCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(r2S3Client).putObject(reqCaptor.capture(), any(RequestBody.class));

        PutObjectRequest sent = reqCaptor.getValue();
        assertThat(sent.bucket()).isEqualTo("belongi-media");
        assertThat(sent.key()).startsWith("belongi/items/").endsWith(".jpg");
        assertThat(sent.contentType()).isEqualTo("image/jpeg");
        assertThat(sent.cacheControl()).contains("immutable");

        assertThat(media.getStorageKey()).isEqualTo(sent.key());
        assertThat(media.getUrl()).isEqualTo("https://pub-demo123.r2.dev/" + sent.key());
        assertThat(media.getContentType()).isEqualTo("image/jpeg");
        assertThat(media.getBytes()).isEqualTo(file.getSize());
    }

    @Test
    void uploadImages_whenSecondObjectFails_rollsBackFirstUploadedObjectFromR2() {
        MockMultipartFile first = validJpeg("1.jpg");
        MockMultipartFile second = validJpeg("2.jpg");

        when(r2S3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().eTag("etag-1").build())
                .thenThrow(SdkClientException.create("R2 connection reset"));
        when(r2S3Client.deleteObject(any(DeleteObjectRequest.class)))
                .thenReturn(DeleteObjectResponse.builder().build());

        assertThatThrownBy(() -> storageService.uploadImages(List.of(first, second), MediaFolder.ITEMS, 4))
                .isInstanceOf(MediaStorageException.class)
                .hasMessageContaining("Failed to upload image");

        ArgumentCaptor<PutObjectRequest> putCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(r2S3Client, times(2)).putObject(putCaptor.capture(), any(RequestBody.class));
        String firstUploadedKey = putCaptor.getAllValues().get(0).key();

        ArgumentCaptor<DeleteObjectRequest> deleteCaptor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(r2S3Client, times(1)).deleteObject(deleteCaptor.capture());
        assertThat(deleteCaptor.getValue().bucket()).isEqualTo("belongi-media");
        assertThat(deleteCaptor.getValue().key()).isEqualTo(firstUploadedKey);
    }

    @Test
    void uploadImage_whenNotConfigured_throwsMediaStorageExceptionBeforeCallingR2() {
        properties.setPublicBaseUrl("");

        assertThatThrownBy(() -> storageService.uploadImage(validJpeg("1.jpg"), MediaFolder.ITEMS))
                .isInstanceOf(MediaStorageException.class)
                .hasMessageContaining("not configured");

        verify(r2S3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void deleteMedia_deletesTrimmedKeyFromR2AndIgnoresBlankKey() {
        storageService.deleteMedia("  ");
        verify(r2S3Client, never()).deleteObject(any(DeleteObjectRequest.class));

        when(r2S3Client.deleteObject(any(DeleteObjectRequest.class)))
                .thenReturn(DeleteObjectResponse.builder().build());

        storageService.deleteMedia(" belongi/items/abc.webp ");

        ArgumentCaptor<DeleteObjectRequest> deleteCaptor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(r2S3Client).deleteObject(deleteCaptor.capture());
        assertThat(deleteCaptor.getValue().bucket()).isEqualTo("belongi-media");
        assertThat(deleteCaptor.getValue().key()).isEqualTo("belongi/items/abc.webp");
    }

    private static MockMultipartFile validJpeg(String filename) {
        return new MockMultipartFile(
                "file",
                filename,
                "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1}
        );
    }
}
