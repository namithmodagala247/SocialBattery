
package SocialBattery.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interactions")
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private int intensity;

    @Column(name = "duration_minutes", nullable = false)
    private int duration;

    @Column(name = "social_effect", nullable = false)
    private double socialEffect;

    @Column(name = "mental_effect", nullable = false)
    private double mentalEffect;

    @Column(name = "emotional_effect", nullable = false)
    private double emotionalEffect;

    @Column(name = "mood_rating", nullable = false)
    private int moodRating;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    public Interaction() {
    }

    @PrePersist
    public void setOccurredAt() {
        if (this.occurredAt == null) {
            this.occurredAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
