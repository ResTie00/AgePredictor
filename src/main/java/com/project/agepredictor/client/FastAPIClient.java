package com.project.agepredictor.client;

import com.project.agepredictor.dto.FastAPIPredictionResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class FastAPIClient {

    private final RestTemplate restTemplate;

    @Value("${fastapi.url:http://localhost:8000}")
    private String fastApiUrl;

    @Value("${fastapi.predict-endpoint:/predict}")
    private String predictEndpoint;

    /**
     * MAIN CALL → sends ONLY MinIO objectKey
     */
    public FastAPIPredictionResponseDTO predictAge(String objectKey, String modelVersion) {

        try {
            log.info("FastAPI request started. objectKey={}, model={}",
                    objectKey, modelVersion);

            Map<String, Object> requestBody = new HashMap<>();

            // ❌ OLD: image_path
            // ✅ NEW: object_key
            requestBody.put("object_key", objectKey);
            requestBody.put("model_version",
                    modelVersion != null ? modelVersion : "v1.0");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(requestBody, headers);

            String url = fastApiUrl + predictEndpoint;

            FastAPIPredictionResponseDTO response =
                    restTemplate.postForObject(
                            url,
                            request,
                            FastAPIPredictionResponseDTO.class
                    );

            if (response == null) {
                throw new RuntimeException("FastAPI returned null response");
            }

            log.info("FastAPI response: status={}, age={}, conf={}",
                    response.getStatus(),
                    response.getPredictedAge(),
                    response.getConfidence());

            return response;

        } catch (HttpClientErrorException e) {

            log.error("FastAPI HTTP error: {} - {}",
                    e.getStatusCode(),
                    e.getResponseBodyAsString());

            return createErrorResponse(modelVersion,
                    "HTTP Error: " + e.getMessage());

        } catch (Exception e) {

            log.error("FastAPI call failed", e);

            return createErrorResponse(modelVersion,
                    e.getMessage());
        }
    }

    // ======================================================
    // HEALTH CHECK
    // ======================================================
    public boolean isHealthy() {
        try {
            restTemplate.getForObject(fastApiUrl + "/health", String.class);
            return true;
        } catch (Exception e) {
            log.warn("FastAPI not healthy: {}", e.getMessage());
            return false;
        }
    }

    // ======================================================
    // MODELS INFO
    // ======================================================
    public Map<String, Object> getAvailableModels() {
        try {
            return restTemplate.getForObject(
                    fastApiUrl + "/models",
                    Map.class
            );
        } catch (Exception e) {
            log.error("Failed to get models", e);
            return new HashMap<>();
        }
    }

    // ======================================================
    // ERROR RESPONSE
    // ======================================================
    private FastAPIPredictionResponseDTO createErrorResponse(
            String modelVersion,
            String errorMessage
    ) {
        return FastAPIPredictionResponseDTO.builder()
                .predictedAge(0)
                .confidence(0.0)
                .processingTime(0L)
                .status("error")
                .errorMessage(errorMessage)
                .modelVersion(
                        modelVersion != null ? modelVersion : "v1.0"
                )
                .build();
    }
}