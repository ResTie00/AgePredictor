package com.project.agepredictor.services;

import com.project.agepredictor.client.FastAPIClient;
import com.project.agepredictor.dto.FastAPIPredictionResponseDTO;
import com.project.agepredictor.dto.PredictionRequestDTO;
import com.project.agepredictor.dto.PredictionResponseDTO;
import com.project.agepredictor.enums.PredictionStatus;
import com.project.agepredictor.mappers.PredictionMapper;
import com.project.agepredictor.model.Image;
import com.project.agepredictor.model.Prediction;
import com.project.agepredictor.repo.PredictionRepository;
import com.project.agepredictor.repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final PredictionMapper predictionMapper;
    private final ImageService imageService;
    private final UserRepository userRepository;
    private final FastAPIClient fastAPIClient;


    @Transactional
    public PredictionResponseDTO processPredictionWithAI(PredictionRequestDTO dto, Long userId) {

        log.info("Start prediction pipeline user={}", userId);

        try {
            // 1. UPLOAD IMAGE
            Image image = imageService.addImage(dto.getImage());
            String objectKey = image.getStorageKey();

            log.info("Image uploaded. objectKey={}", objectKey);

            // 2. CREATE PENDING PREDICTION
            Prediction prediction = new Prediction();
            prediction.setUser(userRepository.getReferenceById(userId));
            prediction.setImage(image);
            prediction.setModelVersion(dto.getModelVersion() != null ? dto.getModelVersion() : "v1.0");
            prediction.setPredictionStatus(PredictionStatus.PENDING);
            prediction.setCreatedAt(LocalDateTime.now());
            prediction.setUpdatedAt(LocalDateTime.now());

            prediction = predictionRepository.saveAndFlush(prediction);

            log.info("Prediction saved as PENDING id={}", prediction.getId());

            // 3. CALL FASTAPI
            FastAPIPredictionResponseDTO ai =
                    fastAPIClient.predictAge(objectKey, prediction.getModelVersion());

            // 4. UPDATE RESULT
            if (ai != null && "success".equalsIgnoreCase(ai.getStatus())) {

                prediction.setPredictedAge(ai.getPredictedAge());
                prediction.setConfidence(ai.getConfidence());
                prediction.setProcessingTime(ai.getProcessingTime());
                prediction.setPredictionStatus(PredictionStatus.SUCCESS);
                prediction.setErrorMessage(null);

                log.info("AI SUCCESS id={} age={} conf={}",
                        prediction.getId(),
                        ai.getPredictedAge(),
                        ai.getConfidence());

            } else {

                prediction.setPredictionStatus(PredictionStatus.FAILED);
                prediction.setErrorMessage(ai != null ? ai.getErrorMessage() : "FastAPI returned null");

                log.warn("AI FAILED id={} reason={}",
                        prediction.getId(),
                        prediction.getErrorMessage());
            }

            prediction.setUpdatedAt(LocalDateTime.now());

            prediction = predictionRepository.saveAndFlush(prediction);

            log.info("FINAL saved age={}", prediction.getPredictedAge());

            return predictionMapper.toResponseDTO(prediction);

        } catch (Exception e) {

            log.error("Prediction pipeline error user={}", userId, e);

            Prediction failed = new Prediction();
            failed.setUser(userRepository.getReferenceById(userId));
            failed.setPredictionStatus(PredictionStatus.FAILED);
            failed.setErrorMessage(e.getMessage());
            failed.setCreatedAt(LocalDateTime.now());
            failed.setUpdatedAt(LocalDateTime.now());
            failed.setModelVersion("v1.0");

            failed = predictionRepository.saveAndFlush(failed);

            return predictionMapper.toResponseDTO(failed);
        }
    }


    public void deletePrediction(Long id) {
        if (!predictionRepository.existsById(id)) {
            throw new IllegalArgumentException("Prediction not found: " + id);
        }
        predictionRepository.deleteById(id);
    }


    public List<PredictionResponseDTO> findByUserIdOrderByCreatedAtDesc(Long userId) {
        return predictionRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

    public List<PredictionResponseDTO> findByUserIdAndPredictionStatusOrderByCreatedAtDesc(
            Long userId,
            PredictionStatus status
    ) {
        return predictionRepository
                .findByUserIdAndPredictionStatusOrderByCreatedAtDesc(userId, status)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

    public long countByUserIdAndPredictionStatus(Long userId, PredictionStatus status) {
        return predictionRepository.countByUserIdAndPredictionStatus(userId, status);
    }

    public List<PredictionResponseDTO> findByUserIdAndDateRange(
            Long userId,
            LocalDateTime start,
            LocalDateTime end
    ) {
        return predictionRepository
                .findByUserIdAndDateRange(userId, start, end)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

    public Double getAverageAgeByUserId(Long userId) {
        return predictionRepository
                .getAverageAgeByUserId(userId)
                .orElse(0.0);
    }

    public Double getAverageConfidenceByUserId(Long userId) {
        return predictionRepository
                .getAverageConfidenceByUserId(userId)
                .orElse(0.0);
    }

    public boolean existsPredictionForImage(Long imageId) {
        return predictionRepository.findByImageId(imageId).isPresent();
    }
    @Transactional
    public PredictionResponseDTO findByImageId(Long ImagerId){
        return predictionRepository.findByImageId(ImagerId)
                .map(predictionMapper::toResponseDTO)
                .orElseThrow(() -> new IllegalArgumentException("Prediction not found for imageId: " + ImagerId));
    }
}