package com.project.agepredictor.controllers;

import com.project.agepredictor.dto.PredictionRequestDTO;
import com.project.agepredictor.dto.PredictionResponseDTO;
import com.project.agepredictor.enums.PredictionStatus;
import com.project.agepredictor.repo.UserRepository;
import com.project.agepredictor.services.PredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
@Slf4j
public class PredictionRestController {
    private final PredictionService predictionService;
    private final UserRepository userRepository;


    @PostMapping
    public ResponseEntity<PredictionResponseDTO> createPrediction(
            @ModelAttribute PredictionRequestDTO requestDTO) throws Exception {
        
        log.info("Received prediction request for model version: {}", requestDTO.getModelVersion());
        
        Long userId = getCurrentUserId();
        PredictionResponseDTO response = predictionService.processPredictionWithAI(requestDTO, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Удаление prediction
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePrediction(@PathVariable Long id){
        predictionService.deletePrediction(id);
    }

    /**
     * Получить prediction по ID изображения
     */
    @GetMapping("/imageId/{imageId}")
    public PredictionResponseDTO findByImageId(@PathVariable Long imageId){
        return predictionService.findByImageId(imageId);
    }

    /**
     * Проверить, существует ли prediction для изображения
     */
    @GetMapping("/exists/{imageId}")
    public ResponseEntity<Boolean> existsPrediction(@PathVariable Long imageId) {
        boolean exists = predictionService.existsPredictionForImage(imageId);
        return ResponseEntity.ok(exists);
    }

    /**
     * Подсчитать predictions по статусу
     */
    @GetMapping("/count")
    public long countByUserIdAndPredictionStatus(@RequestParam Long userId, @RequestParam PredictionStatus predictionStatus){
        return predictionService.countByUserIdAndPredictionStatus(userId, predictionStatus);
    }

    /**
     * Статистика по диапазону дат
     */
    @GetMapping("/stats/{userId}")
    public List<PredictionResponseDTO> findByUserIdAndDateRange(@PathVariable Long userId, @RequestParam LocalDateTime startDate, @RequestParam LocalDateTime endDate) {
        return predictionService.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    /**
     * Получить среднее значение возраста
     */
    @GetMapping("/average/age/{userId}")
    public Double findAverageByUserId(@PathVariable Long userId) {
        return predictionService.getAverageAgeByUserId(userId);
    }

    /**
     * Получить среднее значение confidence
     */
    @GetMapping("/average/conf/{userId}")
    public Double averageConfByUserId(@PathVariable Long userId) {
        return predictionService.getAverageConfidenceByUserId(userId);
    }

    /**
     * Получить все predictions пользователя, отсортированные по дате создания
     */
    @GetMapping("/order/created/{userId}")
    public List<PredictionResponseDTO> findByUserId(@PathVariable Long userId) {
        return predictionService.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Получить predictions по статусу, отсортированные по дате создания
     */
    @GetMapping("/order/created/{userId}/{status}")
    public List<PredictionResponseDTO> findByUserIdAndStatus(@PathVariable Long userId, @PathVariable PredictionStatus status) {
        return predictionService.findByUserIdAndPredictionStatusOrderByCreatedAtDesc(userId, status);
    }

    /**
     * Получить текущий userId из Spring Security контекста
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();

        String username;

        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else {
            username = authentication.getName();
        }

        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}
