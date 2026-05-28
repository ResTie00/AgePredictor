// PredictionMapper.java
package com.project.agepredictor.mappers;

import com.project.agepredictor.dto.PredictionResponseDTO;
import com.project.agepredictor.dto.FastAPIPredictionResponseDTO;
import com.project.agepredictor.mappers.ImageMapper;
import com.project.agepredictor.model.Prediction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ImageMapper.class})
public interface PredictionMapper {
    PredictionResponseDTO toResponseDTO(Prediction prediction);
    Prediction toEntity(PredictionResponseDTO responseDTO);
}
