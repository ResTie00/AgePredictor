// ImageMapper.java
package com.project.agepredictor.mappers;

import com.project.agepredictor.dto.ImageRequestDTO;
import com.project.agepredictor.dto.ImageResponseDTO;
import com.project.agepredictor.model.Image;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ImageMapper {
    ImageResponseDTO toResponseDTO(Image image);
    Image toEntity(ImageRequestDTO imageRequestDTO);
}
