package SocialBattery.dto;

public class BatteryAnalyticsResponse {

    private long totalSnapshots;

    private double currentSocialEnergy;
    private double currentMentalEnergy;
    private double currentEmotionalEnergy;

    private double averageSocialEnergy;
    private double averageMentalEnergy;
    private double averageEmotionalEnergy;

    private double highestSocialEnergy;
    private double highestMentalEnergy;
    private double highestEmotionalEnergy;

    private double lowestSocialEnergy;
    private double lowestMentalEnergy;
    private double lowestEmotionalEnergy;

    private double socialEnergyChange;
    private double mentalEnergyChange;
    private double emotionalEnergyChange;

    public BatteryAnalyticsResponse(
            long totalSnapshots,
            double currentSocialEnergy,
            double currentMentalEnergy,
            double currentEmotionalEnergy,
            double averageSocialEnergy,
            double averageMentalEnergy,
            double averageEmotionalEnergy,
            double highestSocialEnergy,
            double highestMentalEnergy,
            double highestEmotionalEnergy,
            double lowestSocialEnergy,
            double lowestMentalEnergy,
            double lowestEmotionalEnergy,
            double socialEnergyChange,
            double mentalEnergyChange,
            double emotionalEnergyChange) {

        this.totalSnapshots = totalSnapshots;

        this.currentSocialEnergy = currentSocialEnergy;
        this.currentMentalEnergy = currentMentalEnergy;
        this.currentEmotionalEnergy = currentEmotionalEnergy;

        this.averageSocialEnergy = averageSocialEnergy;
        this.averageMentalEnergy = averageMentalEnergy;
        this.averageEmotionalEnergy = averageEmotionalEnergy;

        this.highestSocialEnergy = highestSocialEnergy;
        this.highestMentalEnergy = highestMentalEnergy;
        this.highestEmotionalEnergy = highestEmotionalEnergy;

        this.lowestSocialEnergy = lowestSocialEnergy;
        this.lowestMentalEnergy = lowestMentalEnergy;
        this.lowestEmotionalEnergy = lowestEmotionalEnergy;

        this.socialEnergyChange = socialEnergyChange;
        this.mentalEnergyChange = mentalEnergyChange;
        this.emotionalEnergyChange = emotionalEnergyChange;
    }

    public long getTotalSnapshots() {
        return totalSnapshots;
    }

    public double getCurrentSocialEnergy() {
        return currentSocialEnergy;
    }

    public double getCurrentMentalEnergy() {
        return currentMentalEnergy;
    }

    public double getCurrentEmotionalEnergy() {
        return currentEmotionalEnergy;
    }

    public double getAverageSocialEnergy() {
        return averageSocialEnergy;
    }

    public double getAverageMentalEnergy() {
        return averageMentalEnergy;
    }

    public double getAverageEmotionalEnergy() {
        return averageEmotionalEnergy;
    }

    public double getHighestSocialEnergy() {
        return highestSocialEnergy;
    }

    public double getHighestMentalEnergy() {
        return highestMentalEnergy;
    }

    public double getHighestEmotionalEnergy() {
        return highestEmotionalEnergy;
    }

    public double getLowestSocialEnergy() {
        return lowestSocialEnergy;
    }

    public double getLowestMentalEnergy() {
        return lowestMentalEnergy;
    }

    public double getLowestEmotionalEnergy() {
        return lowestEmotionalEnergy;
    }

    public double getSocialEnergyChange() {
        return socialEnergyChange;
    }

    public double getMentalEnergyChange() {
        return mentalEnergyChange;
    }

    public double getEmotionalEnergyChange() {
        return emotionalEnergyChange;
    }
}