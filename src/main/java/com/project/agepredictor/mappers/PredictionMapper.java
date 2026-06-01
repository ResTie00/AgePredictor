// PredictionMapper.java
package com.project.agepredictor.mappers;

import com.project.agepredictor.dto.PredictionRequestDTO;
import com.project.agepredictor.dto.PredictionResponseDTO;
import com.project.agepredictor.model.Prediction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ImageMapper.class})
public interface PredictionMapper {
    PredictionResponseDTO toResponseDTO(Prediction prediction);
    Prediction toEntity(PredictionRequestDTO predictionRequestDTO);
}
