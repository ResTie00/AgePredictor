// FastAPIMapper.java
package com.project.agepredictor.mappers;

import com.project.agepredictor.dto.FastAPIPredictionRequestDTO;
import com.project.agepredictor.dto.FastAPIPredictionResponseDTO;
import com.project.agepredictor.dto.PredictionRequestDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FastAPIMapper {
    FastAPIPredictionRequestDTO fromPredictionRequest(PredictionRequestDTO requestDTO);
}
