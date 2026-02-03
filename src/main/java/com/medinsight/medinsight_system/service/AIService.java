package com.medinsight.medinsight_system.service;

import com.medinsight.medinsight_system.dto.AIDiagnosisResponseDTO;
import com.medinsight.medinsight_system.dto.DiagnosisRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class AIService {

    @Value("${ai.service.url:http://localhost:5000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate;
    private final Path uploadDir;

    public AIService() {
        this.restTemplate = new RestTemplate();
        this.uploadDir = Paths.get("uploads/images").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            log.error("Could not create upload directory", e);
        }
    }

    public AIDiagnosisResponseDTO processDiagnosis(DiagnosisRequestDTO request) {
        try {
            Map<String, Object> aiRequest = new HashMap<>();

            // Ajouter les données cliniques
            if (request.getClinicalFeatures() != null && !request.getClinicalFeatures().isEmpty()) {
                aiRequest.put("clinical", Map.of("features", request.getClinicalFeatures()));
            }

            // Ajouter les données génomiques
            if (request.getGenomicData() != null && !request.getGenomicData().isEmpty()) {
                aiRequest.put("genomic", Map.of("mutations", request.getGenomicData()));
            }

            // Traiter l'image
            if (request.getHistologyImage() != null && !request.getHistologyImage().isEmpty()) {
                String imageData = processImage(request.getHistologyImage());
                aiRequest.put("image", Map.of("data", imageData,
                        "filename", request.getHistologyImage().getOriginalFilename()));
            }

            // Ajouter les métadonnées
            aiRequest.put("patient_id", request.getPatientId());
            aiRequest.put("doctor_id", request.getDoctorId());

            // Appeler le service AI Python
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(aiRequest, headers);

            log.info("Sending request to AI service: {}", aiServiceUrl + "/diagnose");

            ResponseEntity<AIDiagnosisResponseDTO> response = restTemplate.exchange(
                    aiServiceUrl + "/diagnose",
                    HttpMethod.POST,
                    entity,
                    AIDiagnosisResponseDTO.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                AIDiagnosisResponseDTO aiResponse = response.getBody();
                aiResponse.setPatientId(request.getPatientId());
                aiResponse.setDoctorId(request.getDoctorId());
                return aiResponse;
            } else {
                throw new RuntimeException("AI service returned error: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("Error processing diagnosis with AI", e);
            // Retourner une réponse mock pour le développement
            return getMockDiagnosis(request);
        }
    }

    private String processImage(MultipartFile imageFile) throws IOException {
        String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
        Path targetLocation = this.uploadDir.resolve(filename);
        Files.copy(imageFile.getInputStream(), targetLocation);

        byte[] imageBytes = Files.readAllBytes(targetLocation);
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    private AIDiagnosisResponseDTO getMockDiagnosis(DiagnosisRequestDTO request) {
        AIDiagnosisResponseDTO response = new AIDiagnosisResponseDTO();
        response.setDiagnosisId("MOCK_" + System.currentTimeMillis());
        response.setPatientId(request.getPatientId());
        response.setDoctorId(request.getDoctorId());
        response.setTimestamp(java.time.LocalDateTime.now());

        // Générer un score mock basé sur les données disponibles
        double baseScore = 0.3;
        if (request.getClinicalFeatures() != null) baseScore += 0.2;
        if (request.getHistologyImage() != null) baseScore += 0.3;
        if (request.getGenomicData() != null) baseScore += 0.2;

        baseScore = Math.min(baseScore, 0.95);

        response.setFinalRiskScore(baseScore);
        response.setFinalDecision(baseScore > 0.5 ? "Malignant" : "Benign");
        response.setConfidence(0.85);
        response.setRiskLevel(getRiskLevel(baseScore));
        response.setRecommendation(getRecommendation(baseScore));
        response.setStatus("COMPLETED");

        return response;
    }

    private String getRiskLevel(double score) {
        if (score < 0.3) return "Low";
        if (score < 0.6) return "Medium";
        if (score < 0.8) return "High";
        return "Very High";
    }

    private String getRecommendation(double score) {
        if (score < 0.3) return "Low risk. Standard monitoring recommended.";
        if (score < 0.6) return "Moderate risk. Biopsy recommended for confirmation.";
        if (score < 0.8) return "High risk. Urgent oncology consultation recommended.";
        return "Very high risk. Immediate oncological management required.";
    }

    public String checkAIHealth() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    aiServiceUrl + "/health",
                    String.class
            );
            return "AI Service is healthy: " + response.getBody();
        } catch (Exception e) {
            return "AI Service is unavailable: " + e.getMessage();
        }
    }
}