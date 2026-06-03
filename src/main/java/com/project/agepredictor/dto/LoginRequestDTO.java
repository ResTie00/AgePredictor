// LoginRequestDTO.java - вход в систему
package com.project.agepredictor.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class LoginRequestDTO {
    // Accept both "username", "usernameOrEmail" and "email" from frontend JSON
    @JsonAlias({"usernameOrEmail", "email"})
    @NotBlank(message = "Username or email is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;
}
