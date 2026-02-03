package com.medinsight.medinsight_system.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AIDiagnosisResponseDTO {
    private String diagnosisId;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime timestamp;
    private Double finalRiskScore;
    private String finalDecision;
    private String riskLevel;
    private Double confidence;
    private String recommendation;
    private List<String> modalitiesUsed;
    private List<ModalityResult> modalityResults;
    private Map<String, Object> aiMetadata;
    private String status;

    // Getters and Setters
    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Double getFinalRiskScore() { return finalRiskScore; }
    public void setFinalRiskScore(Double finalRiskScore) { this.finalRiskScore = finalRiskScore; }

    public String getFinalDecision() { return finalDecision; }
    public void setFinalDecision(String finalDecision) { this.finalDecision = finalDecision; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public List<String> getModalitiesUsed() { return modalitiesUsed; }
    public void setModalitiesUsed(List<String> modalitiesUsed) { this.modalitiesUsed = modalitiesUsed; }

    public List<ModalityResult> getModalityResults() { return modalityResults; }
    public void setModalityResults(List<ModalityResult> modalityResults) { this.modalityResults = modalityResults; }

    public Map<String, Object> getAiMetadata() { return aiMetadata; }
    public void setAiMetadata(Map<String, Object> aiMetadata) { this.aiMetadata = aiMetadata; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Inner class
    public static class ModalityResult {
        private String agentName;
        private String modality;
        private Double riskScore;
        private String diagnosis;
        private Double confidence;
        private Map<String, Object> details;

        public String getAgentName() { return agentName; }
        public void setAgentName(String agentName) { this.agentName = agentName; }

        public String getModality() { return modality; }
        public void setModality(String modality) { this.modality = modality; }

        public Double getRiskScore() { return riskScore; }
        public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }

        public String getDiagnosis() { return diagnosis; }
        public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }

        public Map<String, Object> getDetails() { return details; }
        public void setDetails(Map<String, Object> details) { this.details = details; }
    }
}