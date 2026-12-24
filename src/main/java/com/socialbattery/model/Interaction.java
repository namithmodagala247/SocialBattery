package com.socialbattery.model;

public class Interaction {

    private int id;
    private int userId;

    private String type;
    private int intensity;
    private int duration;

    private double socialEffect;
    private double mentalEffect;
    private double emotionalEffect;

    private int moodRating;

    public Interaction() {
    }

    public Interaction(
            int userId,
            String type,
            int intensity,
            int duration,
            double socialEffect,
            double mentalEffect,
            double emotionalEffect,
            int moodRating) {

        this.userId = userId;
        this.type = type;
        this.intensity = intensity;
        this.duration = duration;
        this.socialEffect = socialEffect;
        this.mentalEffect = mentalEffect;
        this.emotionalEffect = emotionalEffect;
        this.moodRating = moodRating;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getIntensity() {
        return intensity;
    }

    public void setIntensity(int intensity) {
        this.intensity = intensity;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public double getSocialEffect() {
        return socialEffect;
    }

    public void setSocialEffect(double socialEffect) {
        this.socialEffect = socialEffect;
    }

    public double getMentalEffect() {
        return mentalEffect;
    }

    public void setMentalEffect(double mentalEffect) {
        this.mentalEffect = mentalEffect;
    }

    public double getEmotionalEffect() {
        return emotionalEffect;
    }

    public void setEmotionalEffect(double emotionalEffect) {
        this.emotionalEffect = emotionalEffect;
    }

    public int getMoodRating() {
        return moodRating;
    }

    public void setMoodRating(int moodRating) {
        this.moodRating = moodRating;
    }
}