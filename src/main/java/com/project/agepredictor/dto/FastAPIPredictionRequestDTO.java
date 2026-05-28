// FastAPIPredictionRequestDTO.java - запрос к FastAPI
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
public class FastAPIPredictionRequestDTO {
    @JsonProperty("image_path")
    private String imagePath;

    @JsonProperty("model_version")
    private String modelVersion;
}
