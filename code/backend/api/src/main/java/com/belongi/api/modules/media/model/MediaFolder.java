package com.belongi.api.modules.media.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MediaFolder {
    ITEMS("items"),
    CLAIMS("claims"),
    AVATARS("avatars");

    private final String subFolder;

    public String resolvePath(String baseFolder) {
        String cleanBase = (baseFolder == null || baseFolder.isBlank())
                ? "belongi"
                : baseFolder.trim().replaceAll("^/+|/+$", "");
        return cleanBase + "/" + subFolder;
    }
}
