
package SocialBattery.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "batteries", uniqueConstraints = {
        @UniqueConstraint(columnNames = "user_id")
})
public class Battery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "social_energy", nullable = false)
    private double socialEnergy = 100.0;

    @Column(name = "mental_energy", nullable = false)
    private double mentalEnergy = 100.0;

    @Column(name = "emotional_energy", nullable = false)
    private double emotionalEnergy = 100.0;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Battery() {
    }

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
