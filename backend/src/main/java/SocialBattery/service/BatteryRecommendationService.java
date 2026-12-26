
package SocialBattery.service;

import SocialBattery.dto.BatteryRecommendationResponse;
import SocialBattery.dto.RecommendationInsight;
import SocialBattery.entity.Battery;
import SocialBattery.entity.Interaction;
import SocialBattery.repository.InteractionRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class BatteryRecommendationService {

    private final InteractionRepository interactionRepository;

    public BatteryRecommendationService(
            InteractionRepository interactionRepository) {
        this.interactionRepository = interactionRepository;
    }

    private void validateEnergy(double energy) {
        if (!Double.isFinite(energy) || energy < 0 || energy > 100) {
            throw new IllegalArgumentException(
                    "Energy values must be between 0 and 100");
        }
    }

    private String getStatus(double energy) {
        if (energy <= 20)
            return "LOW";
        if (energy <= 50)
            return "MODERATE";
        return "GOOD";
    }

    private List<String> getSocialRecommendations(double energy) {
        List<String> recommendations = new ArrayList<>();

        switch (getStatus(energy)) {
            case "LOW":
                recommendations.add("Take some quiet personal time.");
                recommendations.add("Consider reducing optional social commitments.");
                recommendations.add("Give yourself space to recharge.");
                break;
            case "MODERATE":
                recommendations.add("Balance social activities with personal time.");
                recommendations.add("Choose comfortable social interactions.");
                break;
            default:
                recommendations.add("Your social energy looks good.");
                recommendations.add("Continue maintaining a healthy social balance.");
        }

        return recommendations;
    }

    private List<String> getMentalRecommendations(double energy) {
        List<String> recommendations = new ArrayList<>();

        switch (getStatus(energy)) {
            case "LOW":
                recommendations.add("Take a short break from mentally demanding tasks.");
                recommendations.add("Focus on one small task at a time.");
                recommendations.add("Consider stretching or taking a short walk.");
                break;
            case "MODERATE":
                recommendations.add("Avoid unnecessary multitasking.");
                recommendations.add("Organize your tasks by priority.");
                break;
            default:
                recommendations.add("Your mental energy looks good.");
                recommendations.add("Continue with a balanced workload.");
        }

        return recommendations;
    }

    private List<String> getEmotionalRecommendations(double energy) {
        List<String> recommendations = new ArrayList<>();

        switch (getStatus(energy)) {
            case "LOW":
                recommendations.add("Try a calming activity you enjoy.");
                recommendations.add("Consider writing down your thoughts.");
                recommendations.add("Reach out to someone you trust if you feel comfortable.");
                break;
            case "MODERATE":
                recommendations.add("Make time for an activity that makes you feel good.");
                recommendations.add("Take a moment to check in with yourself.");
                break;
            default:
                recommendations.add("Your emotional energy looks good.");
                recommendations.add("Continue making time for activities you enjoy.");
        }

        return recommendations;
    }

    private String getOverallStatus(
            double social, double mental, double emotional) {

        double average = (social + mental + emotional) / 3.0;

        if (average <= 20)
            return "NEEDS_RECOVERY";
        if (average <= 50)
            return "MODERATE";
        return "GOOD";
    }

    private void addBatteryInsights(
            double social,
            double mental,
            double emotional,
            List<RecommendationInsight> insights) {

        addEnergyInsight("SOCIAL", social, insights);
        addEnergyInsight("MENTAL", mental, insights);
        addEnergyInsight("EMOTIONAL", emotional, insights);
    }

    private void addEnergyInsight(
            String category,
            double energy,
            List<RecommendationInsight> insights) {

        String status = getStatus(energy);

        if ("LOW".equals(status)) {
            insights.add(new RecommendationInsight(
                    category,
                    "LOW_ENERGY",
                    category + " energy is low at " + energy
                            + "%. Consider activities that help you recharge.",
                    0,
                    "HIGH"));
        } else if ("MODERATE".equals(status)) {
            insights.add(new RecommendationInsight(
                    category,
                    "MODERATE_ENERGY",
                    category + " energy is at " + energy
                            + "%. Maintaining a balanced routine may help.",
                    0,
                    "MEDIUM"));
        }
    }

    private void addInteractionInsights(
            Long userId,
            List<String> socialRecommendations,
            List<String> mentalRecommendations,
            List<String> emotionalRecommendations,
            List<RecommendationInsight> insights) {

        List<Interaction> recentInteractions = interactionRepository
                .findTop10ByUser_IdOrderByOccurredAtDesc(userId);

        if (recentInteractions == null || recentInteractions.isEmpty()) {
            return;
        }

        recentInteractions = recentInteractions.stream()
                .filter(Objects::nonNull)
                .toList();

        if (recentInteractions.isEmpty())
            return;

        Map<String, Long> drainingTypes = recentInteractions.stream()
                .filter(i -> safeEffect(i.getSocialEffect())
                        + safeEffect(i.getMentalEffect())
                        + safeEffect(i.getEmotionalEffect()) < 0)
                .collect(Collectors.groupingBy(
                        i -> i.getType() == null
                                ? ""
                                : i.getType().trim().toLowerCase(Locale.ROOT),
                        Collectors.counting()));

        drainingTypes.forEach((type, count) -> {
            if (count >= 3) {
                String displayType = type.isBlank()
                        ? "unspecified"
                        : type;

                socialRecommendations.add(
                        "Your recent " + displayType
                                + " interactions frequently reduced energy. "
                                + "Consider balancing them with recovery time.");

                insights.add(new RecommendationInsight(
                        "SOCIAL",
                        "REPEATED_DRAINING_INTERACTIONS",
                        displayType + " appeared " + count
                                + " times among your recent interactions "
                                + "and had a combined negative energy effect.",
                        count.intValue(),
                        "HIGH"));
            }
        });

        long positiveInteractions = recentInteractions.stream()
                .filter(i -> i.getMoodRating() >= 7)
                .count();

        if (positiveInteractions >= 3) {
            emotionalRecommendations.add(
                    "Several recent interactions had positive mood ratings. "
                            + "Consider making time for activities you enjoy.");

            insights.add(new RecommendationInsight(
                    "EMOTIONAL",
                    "POSITIVE_MOOD_PATTERN",
                    positiveInteractions
                            + " of your recent interactions had mood ratings "
                            + "of 7 or higher.",
                    (int) positiveInteractions,
                    "LOW"));
        }

        long demandingInteractions = recentInteractions.stream()
                .filter(i -> safeEffect(i.getMentalEffect()) < 0)
                .count();

        if (demandingInteractions >= 3) {
            mentalRecommendations.add(
                    "Several recent interactions had a negative mental energy effect. "
                            + "Consider spacing out demanding activities.");

            insights.add(new RecommendationInsight(
                    "MENTAL",
                    "REPEATED_NEGATIVE_MENTAL_EFFECT",
                    demandingInteractions
                            + " of your recent interactions had a negative "
                            + "mental energy effect.",
                    (int) demandingInteractions,
                    "MEDIUM"));
        }
    }

    private double safeEffect(double effect) {
        return Double.isFinite(effect) ? effect : 0;
    }

    public BatteryRecommendationResponse generateRecommendations(
            Battery battery) {

        if (battery == null || battery.getUser() == null
                || battery.getUser().getId() == null) {
            throw new IllegalArgumentException(
                    "Valid battery and user information are required");
        }

        double social = battery.getSocialEnergy();
        double mental = battery.getMentalEnergy();
        double emotional = battery.getEmotionalEnergy();

        validateEnergy(social);
        validateEnergy(mental);
        validateEnergy(emotional);

        List<String> socialRecommendations = getSocialRecommendations(social);
        List<String> mentalRecommendations = getMentalRecommendations(mental);
        List<String> emotionalRecommendations = getEmotionalRecommendations(emotional);

        List<RecommendationInsight> insights = new ArrayList<>();

        addBatteryInsights(social, mental, emotional, insights);

        addInteractionInsights(
                battery.getUser().getId(),
                socialRecommendations,
                mentalRecommendations,
                emotionalRecommendations,
                insights);

        insights.sort(
                Comparator.comparingInt(insight -> switch (insight.getPriority()) {
                    case "HIGH" -> 1;
                    case "MEDIUM" -> 2;
                    case "LOW" -> 3;
                    default -> 4;
                }));

        return new BatteryRecommendationResponse(
                social,
                mental,
                emotional,
                getOverallStatus(social, mental, emotional),
                socialRecommendations,
                mentalRecommendations,
                emotionalRecommendations,
                insights);
    }
}
