package com.medinsight.medinsight_system.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "diagnostics")
public class Diagnostic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;
    private Long doctorId;
    private String description;
    private LocalDateTime date;

    // Nouveaux champs pour l'IA
    private Double riskScore;
    private String aiDecision; // Malignant / Benign
    private String riskLevel; // Low, Medium, High, Very High
    private Double confidence;
    private String recommendation;

    @ElementCollection
    @CollectionTable(name = "diagnostic_modalities", joinColumns = @JoinColumn(name = "diagnostic_id"))
    @Column(name = "modality")
    private List<String> modalitiesUsed;

    @Lob
    private String aiResultsJson; // Stockage JSON des résultats complets

    // Champs pour les données d'entrée
    private Boolean hasClinicalData = false;
    private Boolean hasHistologyImage = false;
    private Boolean hasGenomicData = false;

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }

    public String getAiDecision() { return aiDecision; }
    public void setAiDecision(String aiDecision) { this.aiDecision = aiDecision; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public List<String> getModalitiesUsed() { return modalitiesUsed; }
    public void setModalitiesUsed(List<String> modalitiesUsed) { this.modalitiesUsed = modalitiesUsed; }

    public String getAiResultsJson() { return aiResultsJson; }
    public void setAiResultsJson(String aiResultsJson) { this.aiResultsJson = aiResultsJson; }

    public Boolean getHasClinicalData() { return hasClinicalData; }
    public void setHasClinicalData(Boolean hasClinicalData) { this.hasClinicalData = hasClinicalData; }

    public Boolean getHasHistologyImage() { return hasHistologyImage; }
    public void setHasHistologyImage(Boolean hasHistologyImage) { this.hasHistologyImage = hasHistologyImage; }

    public Boolean getHasGenomicData() { return hasGenomicData; }
    public void setHasGenomicData(Boolean hasGenomicData) { this.hasGenomicData = hasGenomicData; }
}
