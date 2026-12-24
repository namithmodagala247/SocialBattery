package com.socialbattery.service;

public class InteractionService {

    public double[] calculateEffect(
            String type,
            int intensity,
            int duration) {

        double social = 0;
        double mental = 0;
        double emotional = 0;

        switch (type) {

            case "Friend":
                social = -5;
                mental = 2;
                emotional = 10;
                break;

            case "Family":
                social = -3;
                mental = 1;
                emotional = 5;
                break;

            case "Stranger":
                social = -12;
                mental = -5;
                emotional = -5;
                break;

            case "Class":
                social = -5;
                mental = -8;
                emotional = 0;
                break;

            case "Presentation":
                social = -18;
                mental = -15;
                emotional = -10;
                break;

            case "Group Discussion":
                social = -12;
                mental = -15;
                emotional = -5;
                break;

            case "Party":
                social = -20;
                mental = -10;
                emotional = 5;
                break;

            case "Phone Call":
                social = -8;
                mental = -3;
                emotional = 0;
                break;

            case "Gaming":
                social = 2;
                mental = 5;
                emotional = 3;
                break;

            case "Alone Time":
                social = 15;
                mental = 10;
                emotional = 8;
                break;
        }

        // Intensity multiplier
        double intensityMultiplier =
                0.8 + (intensity * 0.1);

        // Duration multiplier
        double durationMultiplier =
                Math.min(2.0, duration / 60.0);

        social *= intensityMultiplier * durationMultiplier;
        mental *= intensityMultiplier * durationMultiplier;
        emotional *= intensityMultiplier * durationMultiplier;

        return new double[]{
                social,
                mental,
                emotional
        };
    }
}