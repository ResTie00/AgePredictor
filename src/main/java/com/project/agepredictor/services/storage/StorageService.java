package com.project.agepredictor.services.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface StorageService {
    String upload(MultipartFile file) throws Exception;
    InputStream download(String fileName) ;
    void deleteFile(String fileName) ;
    String getPublicUrl(String key);
}
