// PredictionResponseDTO.java - ответ с предсказанием
package com.project.agepredictor.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.agepredictor.enums.PredictionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class PredictionResponseDTO {
    private Long id;
    private Integer predictedAge;
    private Double confidence;
    private Long processingTime;
    private PredictionStatus predictionStatus;
    private ImageResponseDTO image;
    private String modelVersion;
    private String errorMessage;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
}
