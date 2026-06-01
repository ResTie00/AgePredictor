package com.project.agepredictor.services;


import com.project.agepredictor.dto.ImageResponseDTO;
import com.project.agepredictor.mappers.ImageMapper;
import com.project.agepredictor.model.Image;
import com.project.agepredictor.repo.ImageRepository;
import com.project.agepredictor.services.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageService {
    private final ImageRepository imageRepository;
    private final ImageMapper imageMapper;
    private final StorageService storageService;

    public Image addImage(MultipartFile file) throws Exception {
        String storageKey = storageService.upload(file);

        Image image = Image.builder()
                .fileName(file.getOriginalFilename())
                .storageKey(storageKey)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .build();
        log.info("Adding image with id {} to storage", image.getId());
        return imageRepository.save(image);
    }

    public void deleteImage(Long imageId) {
        Image image = imageRepository.findById(imageId).orElseThrow(()->{
            log.error("Image with id {} not found", imageId);
            return new IllegalArgumentException("Image with id " + imageId + " not found");
        });
        storageService.deleteFile(image.getStorageKey());
        imageRepository.deleteById(imageId);
        log.info("Image with id {} deleted successfully" , imageId);
    }
    public ImageResponseDTO getImage(Long imageId){
        return imageRepository.findById(imageId).map(imageMapper::toResponseDTO)
                .orElseThrow(() -> {
                    log.error("Image with id {} not found", imageId);
                    return new IllegalArgumentException("Image not found with id " + imageId);
                });
    }

    public Page<ImageResponseDTO> getAllImages(Pageable pageable) {
        return imageRepository.findAllPage(pageable).map(imageMapper::toResponseDTO);
    }

    public Optional<ImageResponseDTO> findByFileName(String filename) {
        Optional<Image> image = imageRepository.findByFileName(filename);
        return image.map(imageMapper::toResponseDTO);
    }

    public List<ImageResponseDTO> findByContentType(String contentType) {
        List<Image> images = imageRepository.findByContentType(contentType);
        return images.stream().map(imageMapper::toResponseDTO).toList();
    }
}
