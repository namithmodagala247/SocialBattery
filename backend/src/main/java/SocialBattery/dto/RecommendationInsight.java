package SocialBattery.dto;

public class RecommendationInsight {

    private String category;
    private String trigger;
    private String reason;
    private int supportingInteractions;
    private String priority;

    public RecommendationInsight(
            String category,
            String trigger,
            String reason,
            int supportingInteractions,
            String priority) {

        this.category = category;
        this.trigger = trigger;
        this.reason = reason;
        this.supportingInteractions = supportingInteractions;
        this.priority = priority;
    }

    public String getCategory() {
        return category;
    }

    public String getTrigger() {
        return trigger;
    }

    public String getReason() {
        return reason;
    }

    public int getSupportingInteractions() {
        return supportingInteractions;
    }

    public String getPriority() {
        return priority;
    }
}