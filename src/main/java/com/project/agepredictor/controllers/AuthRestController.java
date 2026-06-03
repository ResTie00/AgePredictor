package com.project.agepredictor.controllers;

import com.project.agepredictor.dto.AuthResponseDTO;
import com.project.agepredictor.dto.LoginRequestDTO;
import com.project.agepredictor.dto.RegisterRequestDTO;
import com.project.agepredictor.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {
    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        return authService.login(loginRequestDTO);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO register(@Valid @RequestBody RegisterRequestDTO DTO) {
        return authService.register(DTO);
    }
}
