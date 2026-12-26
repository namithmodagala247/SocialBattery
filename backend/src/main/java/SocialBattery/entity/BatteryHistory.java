
package SocialBattery.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "battery_history")
public class BatteryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private double socialEnergy;

    @Column(nullable = false)
    private double mentalEnergy;

    @Column(nullable = false)
    private double emotionalEnergy;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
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

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
