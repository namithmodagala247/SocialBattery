package SocialBattery.dto;

import java.time.LocalDateTime;

public class BatteryComparisonResponse {

    private LocalDateTime firstRecordedAt;
    private LocalDateTime secondRecordedAt;

    private double firstSocialEnergy;
    private double secondSocialEnergy;
    private double socialEnergyDifference;

    private double firstMentalEnergy;
    private double secondMentalEnergy;
    private double mentalEnergyDifference;

    private double firstEmotionalEnergy;
    private double secondEmotionalEnergy;
    private double emotionalEnergyDifference;

    public BatteryComparisonResponse(
            LocalDateTime firstRecordedAt,
            LocalDateTime secondRecordedAt,
            double firstSocialEnergy,
            double secondSocialEnergy,
            double firstMentalEnergy,
            double secondMentalEnergy,
            double firstEmotionalEnergy,
            double secondEmotionalEnergy) {

        this.firstRecordedAt = firstRecordedAt;
        this.secondRecordedAt = secondRecordedAt;

        this.firstSocialEnergy = firstSocialEnergy;
        this.secondSocialEnergy = secondSocialEnergy;
        this.socialEnergyDifference = secondSocialEnergy - firstSocialEnergy;

        this.firstMentalEnergy = firstMentalEnergy;
        this.secondMentalEnergy = secondMentalEnergy;
        this.mentalEnergyDifference = secondMentalEnergy - firstMentalEnergy;

        this.firstEmotionalEnergy = firstEmotionalEnergy;
        this.secondEmotionalEnergy = secondEmotionalEnergy;
        this.emotionalEnergyDifference = secondEmotionalEnergy - firstEmotionalEnergy;
    }

    public LocalDateTime getFirstRecordedAt() {
        return firstRecordedAt;
    }

    public LocalDateTime getSecondRecordedAt() {
        return secondRecordedAt;
    }

    public double getFirstSocialEnergy() {
        return firstSocialEnergy;
    }

    public double getSecondSocialEnergy() {
        return secondSocialEnergy;
    }

    public double getSocialEnergyDifference() {
        return socialEnergyDifference;
    }

    public double getFirstMentalEnergy() {
        return firstMentalEnergy;
    }

    public double getSecondMentalEnergy() {
        return secondMentalEnergy;
    }

    public double getMentalEnergyDifference() {
        return mentalEnergyDifference;
    }

    public double getFirstEmotionalEnergy() {
        return firstEmotionalEnergy;
    }

    public double getSecondEmotionalEnergy() {
        return secondEmotionalEnergy;
    }

    public double getEmotionalEnergyDifference() {
        return emotionalEnergyDifference;
    }
}