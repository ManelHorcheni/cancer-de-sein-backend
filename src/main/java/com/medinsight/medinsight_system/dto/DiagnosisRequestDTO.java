package com.medinsight.medinsight_system.dto;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public class DiagnosisRequestDTO {
    private Long patientId;
    private Long doctorId;
    private List<Double> clinicalFeatures;
    private String genomicData;
    private MultipartFile histologyImage;
    private String notes;

    // Getters and Setters
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public List<Double> getClinicalFeatures() { return clinicalFeatures; }
    public void setClinicalFeatures(List<Double> clinicalFeatures) { this.clinicalFeatures = clinicalFeatures; }

    public String getGenomicData() { return genomicData; }
    public void setGenomicData(String genomicData) { this.genomicData = genomicData; }

    public MultipartFile getHistologyImage() { return histologyImage; }
    public void setHistologyImage(MultipartFile histologyImage) { this.histologyImage = histologyImage; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Inner classes
    public static class ClinicalData {
        private List<Double> features;

        public List<Double> getFeatures() { return features; }
        public void setFeatures(List<Double> features) { this.features = features; }
    }

    public static class GenomicData {
        private List<Double> mutations;

        public List<Double> getMutations() { return mutations; }
        public void setMutations(List<Double> mutations) { this.mutations = mutations; }
    }
}