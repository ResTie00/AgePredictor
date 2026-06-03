package com.project.agepredictor.controllers;


import com.project.agepredictor.dto.UserRequestDTO;
import com.project.agepredictor.dto.UserResponseDTO;
import com.project.agepredictor.enums.UserRole;
import com.project.agepredictor.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO saveUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        return userService.registerUser(userRequestDTO);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
    }

    @GetMapping("/email/{email}")
    public UserResponseDTO getUser(@PathVariable String email) {
        return userService.findByEmail(email);
    }
    @GetMapping("/username/{username}")
    public UserResponseDTO getUserByUsername(@PathVariable String username) {
        return userService.findByUsername(username);
    }

    @GetMapping
    public List<UserResponseDTO> getAllUsers() {
        return userService.findAll();
    }

    @PutMapping("/{id}")
    public UserResponseDTO updateUser(@RequestBody UserRequestDTO userRequestDTO, @PathVariable Long id) {
        return userService.updateUser(id, userRequestDTO);
    }

    @GetMapping("/role/{role}")
    public List<UserResponseDTO> getUsersByRole(@PathVariable UserRole role) {
        return userService.findAllUsersByRole(role);
    }

    @GetMapping("/{search}")
    public List<UserResponseDTO> findAllByCreatedAtBetween(@RequestParam LocalDateTime startDate, @RequestParam LocalDateTime endDate) {
        return userService.findAllUsersCreatedBetween(startDate, endDate);
    }

}
