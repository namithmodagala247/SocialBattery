package SocialBattery.dto;

import SocialBattery.entity.BatteryHistory;

import java.time.LocalDateTime;

public class BatteryHistoryResponse {

    private Long id;
    private double socialEnergy;
    private double mentalEnergy;
    private double emotionalEnergy;
    private LocalDateTime recordedAt;

    public BatteryHistoryResponse(BatteryHistory history) {

        this.id = history.getId();
        this.socialEnergy = history.getSocialEnergy();
        this.mentalEnergy = history.getMentalEnergy();
        this.emotionalEnergy = history.getEmotionalEnergy();
        this.recordedAt = history.getRecordedAt();
    }

    public Long getId() {
        return id;
    }

    public double getSocialEnergy() {
        return socialEnergy;
    }

    public double getMentalEnergy() {
        return mentalEnergy;
    }

    public double getEmotionalEnergy() {
        return emotionalEnergy;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}