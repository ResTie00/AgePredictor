package com.project.agepredictor.repo;

import com.project.agepredictor.enums.PredictionStatus;
import com.project.agepredictor.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    List<Prediction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Prediction> findByUserIdAndPredictionStatusOrderByCreatedAtDesc(Long userId, PredictionStatus predictionStatus);

    boolean existsById(Long id);

    @Query("select p from Prediction p join fetch p.image where p.id = :id")
    Optional<Prediction> findByIdWithImage(Long id);

    boolean existsPredictionByUserIdAndImageId(Long userId, Long imageId);

    long countByUserIdAndPredictionStatus(Long userId, PredictionStatus predictionStatus);

    Optional<Prediction> findByImageId(Long imageId);

    List<Prediction> findByPredictionStatusOrderByCreatedAtDesc(PredictionStatus predictionStatus);

    @Query("SELECT AVG(p.predictedAge) FROM Prediction p WHERE p.user.id = :userId AND p.predictionStatus = 'SUCCESS'")
    Optional<Double> getAverageAgeByUserId(Long userId);

    @Query("SELECT AVG(p.confidence) FROM Prediction p WHERE p.user.id = :userId AND p.predictionStatus = 'SUCCESS'")
    Optional<Double> getAverageConfidenceByUserId(Long userId);


    @Query("select p from Prediction p where p.user.id = :userId AND p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Prediction> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate")LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

}