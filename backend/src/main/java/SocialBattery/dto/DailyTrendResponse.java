
package SocialBattery.dto;

import java.time.LocalDate;

public class DailyTrendResponse {

    private LocalDate date;
    private long totalInteractions;
    private long positiveInteractions;
    private long negativeInteractions;
    private long neutralInteractions;
    private double averageMoodRating;

    public DailyTrendResponse(
            LocalDate date,
            long totalInteractions,
            long positiveInteractions,
            long negativeInteractions,
            long neutralInteractions,
            double averageMoodRating) {

        this.date = date;
        this.totalInteractions = totalInteractions;
        this.positiveInteractions = positiveInteractions;
        this.negativeInteractions = negativeInteractions;
        this.neutralInteractions = neutralInteractions;
        this.averageMoodRating = averageMoodRating;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getTotalInteractions() {
        return totalInteractions;
    }

    public long getPositiveInteractions() {
        return positiveInteractions;
    }

    public long getNegativeInteractions() {
        return negativeInteractions;
    }

    public long getNeutralInteractions() {
        return neutralInteractions;
    }

    public double getAverageMoodRating() {
        return averageMoodRating;
    }
}
