package com.belongi.api.media.service;

import com.belongi.api.media.model.MediaFolder;
import com.belongi.api.media.model.UploadedMedia;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;

public interface MediaStorageService {

    UploadedMedia uploadImage(MultipartFile file, MediaFolder folder);

    List<UploadedMedia> uploadImages(List<MultipartFile> files, MediaFolder folder, int maxAllowedCount);

    void deleteMedia(String storageKey);

    void deleteMediaBatch(Collection<String> storageKeys);
}
