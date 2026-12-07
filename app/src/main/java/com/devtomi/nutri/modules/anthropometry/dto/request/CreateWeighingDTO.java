package com.devtomi.nutri.modules.anthropometry.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateWeighingDTO {
    private UUID patientId;
    private Double weightKg;
    private Double muscleMassKg;
    private Double fatPercentage;
    private String notes;
    private LocalDateTime weighedAt;

    public CreateWeighingDTO(UUID patientId, Double weightKg, Double muscleMassKg, Double fatPercentage, String notes, LocalDateTime weighedAt) {
        this.patientId = patientId;
        this.weightKg = weightKg;
        this.muscleMassKg = muscleMassKg;
        this.fatPercentage = fatPercentage;
        this.notes = notes;
        this.weighedAt = weighedAt;
    }

    public CreateWeighingDTO() {
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public Double getMuscleMassKg() {
        return muscleMassKg;
    }

    public void setMuscleMassKg(Double muscleMassKg) {
        this.muscleMassKg = muscleMassKg;
    }

    public Double getFatPercentage() {
        return fatPercentage;
    }

    public void setFatPercentage(Double fatPercentage) {
        this.fatPercentage = fatPercentage;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getWeighedAt() {
        return weighedAt;
    }

    public void setWeighedAt(LocalDateTime weighedAt) {
        this.weighedAt = weighedAt;
    }
}
