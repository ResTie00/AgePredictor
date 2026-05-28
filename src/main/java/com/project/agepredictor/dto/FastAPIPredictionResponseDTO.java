// FastAPIPredictionResponseDTO.java - ответ от FastAPI
package com.project.agepredictor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class FastAPIPredictionResponseDTO {
    @JsonProperty("predicted_age")
    private Integer predictedAge;

    private Double confidence;

    @JsonProperty("processing_time")
    private Long processingTime;

    private String status; // "success" или "error"

    @JsonProperty("error_message")
    private String errorMessage;

    @JsonProperty("model_version")
    private String modelVersion;
}
