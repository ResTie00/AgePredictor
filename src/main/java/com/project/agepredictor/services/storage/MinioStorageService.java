package com.project.agepredictor.services.storage;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Profile("local")
public class MinioStorageService implements StorageService {

    private final MinioClient minioClient;
    @Value("${minio.url}")
    private String minioUrl;


    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf('.'));
    }
    @Override
    public String upload(MultipartFile file) throws Exception {

        String key = "image/" + UUID.randomUUID() + getExtension(file.getOriginalFilename());

        minioClient.putObject(PutObjectArgs.builder()
                .bucket("age-predictor")
                .object(key)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());
        return key;
    }

    @Override
    public InputStream download(String fileName)  {
        try {
        return minioClient.getObject(GetObjectArgs.builder()
                .bucket("age-predictor")
                .object(fileName)
                .build());
    }catch (Exception e){
            throw  new RuntimeException("Failed to download file", e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket("age-predictor")
                        .object(fileName)
                .build());
        }catch (Exception e){
            throw  new RuntimeException("Failed to delete file: " + fileName, e);
        }
    }

    @Override
    public String getPublicUrl(String key) {
        return minioUrl + key;
    }
}