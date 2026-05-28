// PredictionListResponseDTO.java - список предсказаний пользователя
package com.project.agepredictor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class PredictionListResponseDTO {
    private Long userId;
    private String username;
    private List<PredictionResponseDTO> predictions;
    private Long totalCount;
    private Integer totalAge;
    private Double averageConfidence;
}
