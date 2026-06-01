package com.project.agepredictor.services;

import com.project.agepredictor.dto.UserRequestDTO;
import com.project.agepredictor.dto.UserResponseDTO;
import com.project.agepredictor.enums.UserRole;
import com.project.agepredictor.mappers.UserMapper;
import com.project.agepredictor.model.User;
import com.project.agepredictor.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponseDTO registerUser(UserRequestDTO userRequestDTO) {
        if (userRepository.existsByUsername(userRequestDTO.getUsername())) {
            log.error("Username already exists");
            throw new RuntimeException("User is already exist");
        }
        if (userRepository.existsByEmail(userRequestDTO.getEmail())) {
            log.error("Email already exists");
            throw new RuntimeException("User is already exist");
        }
        User user = userMapper.toEntity(userRequestDTO);
        userRepository.save(user);
        log.info("User with id {} registered successfully" , user.getId());
        return userMapper.toResponseDTO(user);
    }

    public List<UserResponseDTO> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponseDTO).toList();
    }

    public UserResponseDTO findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toResponseDTO)
                .orElseThrow(() ->{
                    log.error("User with username {} not found", username);
                    return new IllegalArgumentException("User with username " + username + " not found");
                });
    }

    public UserResponseDTO findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponseDTO)
                .orElseThrow(() -> {
                    log.info("User with email {} not found", email);
                    return new IllegalArgumentException("User not found with email " + email);
                });
    }

    public void deleteById(Long id) {
        if (!userRepository.existsById(id)) {
            log.error("User not found with id {}", id);
            throw new RuntimeException("User not found with id " + id);
        }
        userRepository.deleteById(id);
        log.info("User deleted with id: {}", id);
    }

    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequestDTO) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> {
            log.error("User not found with id: {}", id);
            return new RuntimeException("User not found");
        });
        userMapper.updateEntity(userRequestDTO, existingUser);
        userRepository.save(existingUser);
        log.info("User with id {} updated successfully", id);
        return userMapper.toResponseDTO(existingUser);
    }

    public List<UserResponseDTO> findAllUsersByRole(UserRole role) {
        return userRepository.findAllByRole(role).stream().map(userMapper::toResponseDTO).toList();
    }

    public List<UserResponseDTO> findAllUsersCreatedBetween(LocalDateTime createdAtAfter, LocalDateTime createdAtBefore) {
        return userRepository.findAllByCreatedAtBetween(createdAtAfter, createdAtBefore).stream().map(userMapper::toResponseDTO).toList();
    }



}
