
package SocialBattery.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class InteractionRequest {

    @NotBlank(message = "Interaction type cannot be empty")
    private String type;

    @Min(value = 1, message = "Intensity must be at least 1")
    @Max(value = 10, message = "Intensity cannot exceed 10")
    private int intensity;

    @Positive(message = "Duration must be greater than zero")
    @Max(value = 1440, message = "Duration cannot exceed 1440 minutes")
    private int duration;

    @Min(value = 1, message = "Mood rating must be at least 1")
    @Max(value = 10, message = "Mood rating cannot exceed 10")
    private int moodRating;

    public InteractionRequest() {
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

    public int getMoodRating() {
        return moodRating;
    }

    public void setMoodRating(int moodRating) {
        this.moodRating = moodRating;
    }
}
