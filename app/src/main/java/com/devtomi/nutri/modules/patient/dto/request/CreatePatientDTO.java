package com.devtomi.nutri.modules.patient.dto.request;

import java.util.Set;
import java.util.UUID;

public class CreatePatientDTO {
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String gender;
    private Double initialWeight;
    private Double heightCm;
    private UUID goalId;
    private Set<UUID> pathologyIds;

    public CreatePatientDTO(String firstName, String lastName, String phoneNumber, String gender, Double initialWeight, Double heightCm, UUID goalId, Set<UUID> pathologyIds) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.initialWeight = initialWeight;
        this.heightCm = heightCm;
        this.goalId = goalId;
        this.pathologyIds = pathologyIds;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Double getInitialWeight() {
        return initialWeight;
    }

    public void setInitialWeight(Double initialWeight) {
        this.initialWeight = initialWeight;
    }

    public Double getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Double heightCm) {
        this.heightCm = heightCm;
    }

    public UUID getGoalId() {
        return goalId;
    }

    public void setGoalId(UUID goalId) {
        this.goalId = goalId;
    }

    public Set<UUID> getPathologyIds() {
        return pathologyIds;
    }

    public void setPathologyIds(Set<UUID> pathologyIds) {
        this.pathologyIds = pathologyIds;
    }
}
