// UserMapper.java
package com.project.agepredictor.mappers;

import com.project.agepredictor.dto.UserRequestDTO;
import com.project.agepredictor.dto.UserResponseDTO;
import com.project.agepredictor.dto.UserUpdateDTO;
import com.project.agepredictor.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    UserResponseDTO toResponseDTO(User user);
    User toEntity(UserRequestDTO requestDTO);
    void updateEntity(UserUpdateDTO updateDTO, @MappingTarget User user);
}
