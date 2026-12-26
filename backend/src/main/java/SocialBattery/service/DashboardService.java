
package SocialBattery.service;

import SocialBattery.dto.InteractionResponse;
import SocialBattery.entity.Battery;
import SocialBattery.entity.Interaction;
import SocialBattery.entity.User;
import SocialBattery.repository.InteractionRepository;
import SocialBattery.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

        private final UserRepository userRepository;
        private final BatteryService batteryService;
        private final InteractionRepository interactionRepository;

        public DashboardService(
                        UserRepository userRepository,
                        BatteryService batteryService,
                        InteractionRepository interactionRepository) {

                this.userRepository = userRepository;
                this.batteryService = batteryService;
                this.interactionRepository = interactionRepository;
        }

        @Transactional
        public Map<String, Object> getDashboard(String email) {

                if (email == null || email.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Email cannot be empty");
                }

                User user = userRepository.findByEmail(email.trim())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                Battery battery = batteryService.getOrCreateBattery(user.getEmail());

                List<Interaction> fetchedInteractions = interactionRepository.findByUser_IdOrderByOccurredAtDesc(
                                user.getId());

                List<Interaction> allInteractions = fetchedInteractions == null
                                ? List.of()
                                : fetchedInteractions.stream()
                                                .filter(interaction -> interaction != null)
                                                .toList();

                List<InteractionResponse> recentInteractions = allInteractions.stream()
                                .limit(5)
                                .map(InteractionResponse::new)
                                .toList();

                long positiveInteractions = allInteractions.stream()
                                .filter(i -> i.getMoodRating() >= 6)
                                .count();

                long negativeInteractions = allInteractions.stream()
                                .filter(i -> i.getMoodRating() <= 4)
                                .count();

                long neutralInteractions = allInteractions.stream()
                                .filter(i -> i.getMoodRating() == 5)
                                .count();

                double averageMoodRating = allInteractions.stream()
                                .mapToInt(Interaction::getMoodRating)
                                .average()
                                .orElse(0.0);

                Map<String, Long> typeCounts = new HashMap<>();

                for (Interaction interaction : allInteractions) {

                        String type = interaction.getType();

                        String normalizedType = type == null || type.isBlank()
                                        ? "unspecified"
                                        : type.trim().toLowerCase(Locale.ROOT);

                        typeCounts.merge(normalizedType, 1L, Long::sum);
                }

                String mostFrequentInteractionType = typeCounts.entrySet()
                                .stream()
                                .max(Map.Entry.comparingByValue())
                                .map(Map.Entry::getKey)
                                .orElse("None");

                Map<String, Object> dashboard = new HashMap<>();

                dashboard.put("name", user.getName());
                dashboard.put("email", user.getEmail());

                Map<String, Object> batteryData = new HashMap<>();
                batteryData.put("socialEnergy", battery.getSocialEnergy());
                batteryData.put("mentalEnergy", battery.getMentalEnergy());
                batteryData.put("emotionalEnergy", battery.getEmotionalEnergy());
                batteryData.put("updatedAt", battery.getUpdatedAt());

                dashboard.put("battery", batteryData);

                dashboard.put("totalInteractions", allInteractions.size());
                dashboard.put("recentInteractions", recentInteractions);

                dashboard.put("statistics", Map.of(
                                "positiveInteractions", positiveInteractions,
                                "negativeInteractions", negativeInteractions,
                                "neutralInteractions", neutralInteractions,
                                "averageMoodRating", averageMoodRating,
                                "mostFrequentInteractionType",
                                mostFrequentInteractionType));

                return dashboard;
        }
}
