
package SocialBattery.dto;

import SocialBattery.entity.Battery;

public class BatteryResponse {

    private double socialEnergy;
    private double mentalEnergy;
    private double emotionalEnergy;
    private String updatedAt;

    public BatteryResponse(Battery battery) {

        this.socialEnergy = battery.getSocialEnergy();
        this.mentalEnergy = battery.getMentalEnergy();
        this.emotionalEnergy = battery.getEmotionalEnergy();

        this.updatedAt = battery.getUpdatedAt() != null
                ? battery.getUpdatedAt().toString()
                : null;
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

    public String getUpdatedAt() {
        return updatedAt;
    }
}
