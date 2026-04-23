package com.campus.share.service.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String storeImage(MultipartFile file);

    void deleteByUrl(String fileUrl);
}
