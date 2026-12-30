package com.belongi.api.modules.media.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

@Slf4j
@Configuration
@EnableConfigurationProperties(R2StorageProperties.class)
public class R2StorageConfig {

    private static final String PLACEHOLDER_ENDPOINT = "https://unconfigured.r2.cloudflarestorage.com";

    @Bean
    public S3Client r2S3Client(R2StorageProperties properties, Environment environment) {
        boolean isProd = environment.acceptsProfiles(Profiles.of("prod"));

        if (properties.isEnabled() && !properties.isConfigured()) {
            if (isProd) {
                throw new IllegalStateException(
                        "Cloudflare R2 is enabled in production, but R2_ACCOUNT_ID (or R2_ENDPOINT), " +
                        "R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_BUCKET_NAME, or R2_PUBLIC_BASE_URL is missing."
                );
            }
            log.warn("Cloudflare R2 credentials are not configured yet. Image uploads will be unavailable until R2_* variables are set.");
        }

        String resolvedEndpoint = properties.resolveEndpoint();
        String endpoint = StringUtils.hasText(resolvedEndpoint)
                ? resolvedEndpoint
                : PLACEHOLDER_ENDPOINT;
        String accessKey = StringUtils.hasText(properties.getAccessKeyId())
                ? properties.getAccessKeyId().trim()
                : "unconfigured-access-key";
        String secretKey = StringUtils.hasText(properties.getSecretAccessKey())
                ? properties.getSecretAccessKey().trim()
                : "unconfigured-secret-key";

        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .build();
    }
}
