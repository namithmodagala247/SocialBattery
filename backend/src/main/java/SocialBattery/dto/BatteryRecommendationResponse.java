
package SocialBattery.dto;

import java.util.List;

public class BatteryRecommendationResponse {

    private double socialEnergy;
    private double mentalEnergy;
    private double emotionalEnergy;

    private String overallStatus;

    private List<String> socialRecommendations;
    private List<String> mentalRecommendations;
    private List<String> emotionalRecommendations;

    private List<RecommendationInsight> insights;

    private int totalInsights;
    private int highPriorityCount;
    private int mediumPriorityCount;
    private int lowPriorityCount;
    private String mostImportantPriority;

    public BatteryRecommendationResponse(
            double socialEnergy,
            double mentalEnergy,
            double emotionalEnergy,
            String overallStatus,
            List<String> socialRecommendations,
            List<String> mentalRecommendations,
            List<String> emotionalRecommendations) {

        this(
                socialEnergy,
                mentalEnergy,
                emotionalEnergy,
                overallStatus,
                socialRecommendations,
                mentalRecommendations,
                emotionalRecommendations,
                List.of());
    }

    public BatteryRecommendationResponse(
            double socialEnergy,
            double mentalEnergy,
            double emotionalEnergy,
            String overallStatus,
            List<String> socialRecommendations,
            List<String> mentalRecommendations,
            List<String> emotionalRecommendations,
            List<RecommendationInsight> insights) {

        this.socialEnergy = socialEnergy;
        this.mentalEnergy = mentalEnergy;
        this.emotionalEnergy = emotionalEnergy;
        this.overallStatus = overallStatus;

        this.socialRecommendations = safeList(socialRecommendations);
        this.mentalRecommendations = safeList(mentalRecommendations);
        this.emotionalRecommendations = safeList(emotionalRecommendations);
        this.insights = safeList(insights);

        this.totalInsights = this.insights.size();

        this.highPriorityCount = (int) this.insights.stream()
                .filter(i -> i != null && "HIGH".equals(i.getPriority()))
                .count();

        this.mediumPriorityCount = (int) this.insights.stream()
                .filter(i -> i != null && "MEDIUM".equals(i.getPriority()))
                .count();

        this.lowPriorityCount = (int) this.insights.stream()
                .filter(i -> i != null && "LOW".equals(i.getPriority()))
                .count();

        if (highPriorityCount > 0) {
            this.mostImportantPriority = "HIGH";
        } else if (mediumPriorityCount > 0) {
            this.mostImportantPriority = "MEDIUM";
        } else if (lowPriorityCount > 0) {
            this.mostImportantPriority = "LOW";
        } else {
            this.mostImportantPriority = "NONE";
        }
    }

    private static <T> List<T> safeList(List<T> list) {
        return list == null ? List.of() : List.copyOf(list);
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

    public String getOverallStatus() {
        return overallStatus;
    }

    public List<String> getSocialRecommendations() {
        return socialRecommendations;
    }

    public List<String> getMentalRecommendations() {
        return mentalRecommendations;
    }

    public List<String> getEmotionalRecommendations() {
        return emotionalRecommendations;
    }

    public List<RecommendationInsight> getInsights() {
        return insights;
    }

    public int getTotalInsights() {
        return totalInsights;
    }

    public int getHighPriorityCount() {
        return highPriorityCount;
    }

    public int getMediumPriorityCount() {
        return mediumPriorityCount;
    }

    public int getLowPriorityCount() {
        return lowPriorityCount;
    }

    public String getMostImportantPriority() {
        return mostImportantPriority;
    }
}
