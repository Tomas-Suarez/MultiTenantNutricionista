package com.devtomi.nutri.modules.anthropometry.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public class WeighingResponse {
    private UUID id;
    private UUID patientId;
    private Double weightKg;
    private Double muscleMassKg;
    private Double fatPercentage;
    private String notes;
    private LocalDateTime weighedAt;

    public WeighingResponse(UUID id, UUID patientId, Double weightKg, Double muscleMassKg, Double fatPercentage, String notes, LocalDateTime weighedAt) {
        this.id = id;
        this.patientId = patientId;
        this.weightKg = weightKg;
        this.muscleMassKg = muscleMassKg;
        this.fatPercentage = fatPercentage;
        this.notes = notes;
        this.weighedAt = weighedAt;
    }

    public WeighingResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Double getMuscleMassKg() {
        return muscleMassKg;
    }

    public void setMuscleMassKg(Double muscleMassKg) {
        this.muscleMassKg = muscleMassKg;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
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
