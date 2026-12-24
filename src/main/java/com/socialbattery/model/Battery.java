package com.socialbattery.model;

public class Battery {

    private int userId;

    private double socialEnergy;
    private double mentalEnergy;
    private double emotionalEnergy;

    public Battery() {
    }

    public Battery(
            int userId,
            double socialEnergy,
            double mentalEnergy,
            double emotionalEnergy) {

        this.userId = userId;
        this.socialEnergy = socialEnergy;
        this.mentalEnergy = mentalEnergy;
        this.emotionalEnergy = emotionalEnergy;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getSocialEnergy() {
        return socialEnergy;
    }

    public void setSocialEnergy(double socialEnergy) {
        this.socialEnergy = socialEnergy;
    }

    public double getMentalEnergy() {
        return mentalEnergy;
    }

    public void setMentalEnergy(double mentalEnergy) {
        this.mentalEnergy = mentalEnergy;
    }

    public double getEmotionalEnergy() {
        return emotionalEnergy;
    }

    public void setEmotionalEnergy(double emotionalEnergy) {
        this.emotionalEnergy = emotionalEnergy;
    }
}