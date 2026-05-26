package com.project.agepredictor.model;


import com.project.agepredictor.enums.PredictionStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.awt.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Table(name = "predictions")
public class Prediction extends BaseEntity{
    @Column(name = "predicted_age", nullable = false)
    private Integer predictedAge;
    @Column(name = "confidence", nullable = false)
    private Double confidence;
    @Column(name = "processing_time", nullable = false)
    private Long processingTime;
    @Column(name = "prediction_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PredictionStatus predictionStatus;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "image_id")
    private Image image;
    @Column(name = "model_version", nullable = false)
    private String modelVersion;
    @Column(name = "error_message")
    private String errorMessage;
}
