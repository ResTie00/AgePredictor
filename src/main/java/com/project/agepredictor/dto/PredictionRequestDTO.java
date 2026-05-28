// PredictionRequestDTO.java - запрос на предсказание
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
public class PredictionRequestDTO {
    @NotNull(message = "Image is required for prediction")
    private MultipartFile image;

    private String modelVersion; // опционально - версия модели для использования
}
