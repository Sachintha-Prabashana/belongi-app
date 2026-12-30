package com.belongi.api.modules.media.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.storage.r2")
public class R2StorageProperties {

    private boolean enabled = true;
    private String accountId;
    private String endpoint;
    private String accessKeyId;
    private String secretAccessKey;
    private String bucketName = "belongi-media";
    private String publicBaseUrl;
    private String baseFolder = "belongi";
    private long maxImageSizeBytes = 5L * 1024 * 1024;
    private int maxItemImages = 4;

    public boolean isConfigured() {
        return enabled
                && StringUtils.hasText(resolveEndpoint())
                && StringUtils.hasText(accessKeyId)
                && StringUtils.hasText(secretAccessKey)
                && StringUtils.hasText(bucketName)
                && StringUtils.hasText(publicBaseUrl);
    }

    public String resolveEndpoint() {
        if (StringUtils.hasText(endpoint)) {
            return endpoint.trim().replaceAll("/+$", "");
        }
        if (StringUtils.hasText(accountId)) {
            return "https://" + accountId.trim() + ".r2.cloudflarestorage.com";
        }
        return null;
    }

    public String buildPublicUrl(String objectKey) {
        String cleanBase = publicBaseUrl.trim().replaceAll("/+$", "");
        String cleanKey = objectKey.trim().replaceAll("^/+", "");
        return cleanBase + "/" + cleanKey;
    }
}
