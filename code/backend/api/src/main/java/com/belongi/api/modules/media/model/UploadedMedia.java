package com.belongi.api.modules.media.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UploadedMedia {
    private final String url;
    private final String storageKey;
    private final String contentType;
    private final long bytes;
}
