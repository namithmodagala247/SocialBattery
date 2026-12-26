
package SocialBattery.dto;

import SocialBattery.entity.Interaction;

public class InteractionResponse {

    private Long id;
    private String type;
    private int intensity;
    private int duration;
    private double socialEffect;
    private double mentalEffect;
    private double emotionalEffect;
    private int moodRating;
    private String occurredAt;

    public InteractionResponse(Interaction interaction) {

        this.id = interaction.getId();
        this.type = interaction.getType();
        this.intensity = interaction.getIntensity();
        this.duration = interaction.getDuration();
        this.socialEffect = interaction.getSocialEffect();
        this.mentalEffect = interaction.getMentalEffect();
        this.emotionalEffect = interaction.getEmotionalEffect();
        this.moodRating = interaction.getMoodRating();

        this.occurredAt = interaction.getOccurredAt() != null
                ? interaction.getOccurredAt().toString()
                : null;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getIntensity() {
        return intensity;
    }

    public int getDuration() {
        return duration;
    }

    public double getSocialEffect() {
        return socialEffect;
    }

    public double getMentalEffect() {
        return mentalEffect;
    }

    public double getEmotionalEffect() {
        return emotionalEffect;
    }

    public int getMoodRating() {
        return moodRating;
    }

    public String getOccurredAt() {
        return occurredAt;
    }
}
