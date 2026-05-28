// AuthResponseDTO.java - ответ после аутентификации
package com.project.agepredictor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private String token;
    private String type;
    private Long userId;
    private String username;
    private String email;
}
