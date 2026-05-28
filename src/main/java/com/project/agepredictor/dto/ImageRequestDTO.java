// ImageRequestDTO.java - для загрузки изображения
package com.project.agepredictor.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class ImageRequestDTO {
    @NotNull(message = "Image file is required")
    private MultipartFile file;
}
