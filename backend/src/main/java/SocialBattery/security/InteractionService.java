
package SocialBattery.service;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class InteractionService {

    public double[] calculateEffect(
            String type,
            int intensity,
            int duration) {

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                    "Interaction type cannot be empty");
        }

        if (intensity < 1 || intensity > 10) {
            throw new IllegalArgumentException(
                    "Intensity must be between 1 and 10");
        }

        if (duration <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be greater than zero");
        }

        String normalizedType = type.trim();

        double social;
        double mental;
        double emotional;

        switch (normalizedType.toLowerCase(Locale.ROOT)) {

            case "friend":
                social = -5;
                mental = 2;
                emotional = 10;
                break;

            case "family":
                social = -3;
                mental = 1;
                emotional = 5;
                break;

            case "stranger":
                social = -12;
                mental = -5;
                emotional = -5;
                break;

            case "class":
                social = -5;
                mental = -8;
                emotional = 0;
                break;

            case "presentation":
                social = -18;
                mental = -15;
                emotional = -10;
                break;

            case "group discussion":
                social = -12;
                mental = -15;
                emotional = -5;
                break;

            case "party":
                social = -20;
                mental = -10;
                emotional = 5;
                break;

            case "phone call":
                social = -8;
                mental = -3;
                emotional = 0;
                break;

            case "gaming":
                social = 2;
                mental = 5;
                emotional = 3;
                break;

            case "alone time":
                social = 15;
                mental = 10;
                emotional = 8;
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid interaction type");
        }

        double intensityMultiplier = 0.8 + (intensity * 0.1);
        double durationMultiplier = Math.min(2.0, duration / 60.0);
        double multiplier = intensityMultiplier * durationMultiplier;

        social *= multiplier;
        mental *= multiplier;
        emotional *= multiplier;

        return new double[] {
                social,
                mental,
                emotional
        };
    }
}
