package com.medinsight.medinsight_system.controller;

import com.medinsight.medinsight_system.dto.AIDiagnosisResponseDTO;
import com.medinsight.medinsight_system.dto.DiagnosisRequestDTO;
import com.medinsight.medinsight_system.model.Diagnostic;
import com.medinsight.medinsight_system.repository.DiagnosticRepository;
import com.medinsight.medinsight_system.service.AIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai-diagnosis")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AIDiagnosisController {

    private final AIService aiService;
    private final DiagnosticRepository diagnosticRepository;
    private final ObjectMapper objectMapper;

    @PostMapping("/process")
    public ResponseEntity<AIDiagnosisResponseDTO> processAIDiagnosis(
            @RequestParam(value = "patientId") Long patientId,
            @RequestParam(value = "doctorId") Long doctorId,
            @RequestParam(value = "clinicalFeatures", required = false) String clinicalFeatures,
            @RequestParam(value = "genomicData", required = false) String genomicData,
            @RequestParam(value = "histologyImage", required = false) MultipartFile histologyImage,
            @RequestParam(value = "notes", required = false) String notes) {

        try {
            DiagnosisRequestDTO request = new DiagnosisRequestDTO();
            request.setPatientId(patientId);
            request.setDoctorId(doctorId);
            request.setNotes(notes);

            // Parser les caractéristiques cliniques
            if (clinicalFeatures != null && !clinicalFeatures.isEmpty()) {
                String[] features = clinicalFeatures.split(",");
                List<Double> featureList = new ArrayList<>();
                for (String feature : features) {
                    try {
                        featureList.add(Double.parseDouble(feature.trim()));
                    } catch (NumberFormatException e) {
                        // Ignorer les valeurs invalides
                    }
                }
                request.setClinicalFeatures(featureList);
            }

            request.setGenomicData(genomicData);
            request.setHistologyImage(histologyImage);

            // Traiter avec l'IA
            AIDiagnosisResponseDTO aiResponse = aiService.processDiagnosis(request);

            // Sauvegarder dans la base de données
            Diagnostic diagnostic = new Diagnostic();
            diagnostic.setPatientId(patientId);
            diagnostic.setDoctorId(doctorId);
            diagnostic.setDate(LocalDateTime.now());
            diagnostic.setDescription(notes != null ? notes : "AI Diagnosis");

            // Sauvegarder les résultats de l'IA
            diagnostic.setRiskScore(aiResponse.getFinalRiskScore());
            diagnostic.setAiDecision(aiResponse.getFinalDecision());
            diagnostic.setRiskLevel(aiResponse.getRiskLevel());
            diagnostic.setConfidence(aiResponse.getConfidence());
            diagnostic.setRecommendation(aiResponse.getRecommendation());
            diagnostic.setModalitiesUsed(aiResponse.getModalitiesUsed());

            // Sauvegarder quelles données ont été utilisées
            diagnostic.setHasClinicalData(request.getClinicalFeatures() != null && !request.getClinicalFeatures().isEmpty());
            diagnostic.setHasHistologyImage(histologyImage != null && !histologyImage.isEmpty());
            diagnostic.setHasGenomicData(genomicData != null && !genomicData.isEmpty());

            // Sauvegarder les résultats complets en JSON
            diagnostic.setAiResultsJson(objectMapper.writeValueAsString(aiResponse));

            diagnosticRepository.save(diagnostic);

            return ResponseEntity.ok(aiResponse);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> checkAIHealth() {
        String healthStatus = aiService.checkAIHealth();
        return ResponseEntity.ok(healthStatus);
    }

    @PostMapping("/clinical-only")
    public ResponseEntity<AIDiagnosisResponseDTO> clinicalDiagnosis(
            @RequestBody DiagnosisRequestDTO.ClinicalData clinicalData) {

        DiagnosisRequestDTO request = new DiagnosisRequestDTO();
        request.setPatientId(1L); // ID par défaut
        request.setDoctorId(1L);
        request.setClinicalFeatures(clinicalData.getFeatures());

        AIDiagnosisResponseDTO response = aiService.processDiagnosis(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/image-only")
    public ResponseEntity<AIDiagnosisResponseDTO> imageDiagnosis(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "patientId", defaultValue = "1") Long patientId,
            @RequestParam(value = "doctorId", defaultValue = "1") Long doctorId) {

        DiagnosisRequestDTO request = new DiagnosisRequestDTO();
        request.setPatientId(patientId);
        request.setDoctorId(doctorId);
        request.setHistologyImage(image);

        AIDiagnosisResponseDTO response = aiService.processDiagnosis(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        List<Diagnostic> diagnostics = diagnosticRepository.findAll();

        long totalDiagnostics = diagnostics.size();
        long malignantCount = diagnostics.stream()
                .filter(d -> "Malignant".equals(d.getAiDecision()))
                .count();
        long benignCount = diagnostics.stream()
                .filter(d -> "Benign".equals(d.getAiDecision()))
                .count();

        double avgConfidence = diagnostics.stream()
                .mapToDouble(Diagnostic::getConfidence)
                .average()
                .orElse(0.0);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDiagnostics", totalDiagnostics);
        stats.put("malignantCount", malignantCount);
        stats.put("benignCount", benignCount);
        stats.put("avgConfidence", avgConfidence);
        stats.put("malignantPercentage", totalDiagnostics > 0 ?
                (malignantCount * 100.0 / totalDiagnostics) : 0);

        return ResponseEntity.ok(stats);
    }
}