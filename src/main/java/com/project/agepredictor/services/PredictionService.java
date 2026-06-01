package com.project.agepredictor.services;

import com.project.agepredictor.dto.PredictionRequestDTO;
import com.project.agepredictor.dto.PredictionResponseDTO;
import com.project.agepredictor.enums.PredictionStatus;
import com.project.agepredictor.mappers.PredictionMapper;
import com.project.agepredictor.model.Image;
import com.project.agepredictor.model.Prediction;
import com.project.agepredictor.repo.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PredictionService {
    private final PredictionRepository predictionRepository;
    private final PredictionMapper predictionMapper;

    public PredictionResponseDTO addPrediction(PredictionRequestDTO predictionRequestDTO) {
//        Image image =
    }

    public void  deletePrediction(Long id) {
        if (!predictionRepository.existsById(id)) {
            throw new IllegalArgumentException("Prediction with id " + id + " does not exist");
        }
        predictionRepository.deleteById(id);
    }


    public PredictionResponseDTO findByImageId(Long imageId) {
        Optional<Prediction> prediction = predictionRepository.findByImageId(imageId);
        return prediction.map(predictionMapper::toResponseDTO)
                .orElseThrow(() -> new IllegalArgumentException("Prediction with id " + imageId + " does not exist"));
    }

    public long countByUserIdAndPredictionStatus(Long userId, PredictionStatus predictionStatus) {
        return predictionRepository.countByUserIdAndPredictionStatus(userId, predictionStatus);
    }

    public List<PredictionResponseDTO> findByUserIdAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return predictionRepository.findByUserIdAndDateRange(userId, startDate, endDate)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

    public Optional<Double> getAverageAgeByUserId(Long userId) {
        return predictionRepository.getAverageAgeByUserId(userId);
    }

    public Optional<Double> getAverageConfidenceByUserId(Long userId) {
        return predictionRepository.getAverageConfidenceByUserId(userId);
    }

    public List<PredictionResponseDTO> findByUserIdOrderByCreatedAtDesc(Long userId) {
        return predictionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

    public List<PredictionResponseDTO> findByUserIdAndPredictionStatusOrderByCreatedAtDesc(Long userId, PredictionStatus predictionStatus){
        return predictionRepository.findByUserIdAndPredictionStatusOrderByCreatedAtDesc(userId, predictionStatus)
                .stream()
                .map(predictionMapper::toResponseDTO)
                .toList();
    }

}
