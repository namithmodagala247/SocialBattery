
package SocialBattery.service;

import SocialBattery.dto.DailyTrendResponse;
import SocialBattery.entity.Interaction;
import SocialBattery.entity.User;
import SocialBattery.repository.InteractionRepository;
import SocialBattery.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DailyTrendService {

        private final UserRepository userRepository;
        private final InteractionRepository interactionRepository;

        public DailyTrendService(
                        UserRepository userRepository,
                        InteractionRepository interactionRepository) {

                this.userRepository = userRepository;
                this.interactionRepository = interactionRepository;
        }

        @Transactional(readOnly = true)
        public List<DailyTrendResponse> getDailyTrends(String email) {

                if (email == null || email.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Email cannot be empty");
                }

                User user = userRepository.findByEmail(email.trim())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                List<Interaction> interactions = interactionRepository
                                .findByUser_IdOrderByOccurredAtAsc(user.getId());

                if (interactions == null || interactions.isEmpty()) {
                        return List.of();
                }

                Map<LocalDate, List<Interaction>> dailyGroups = new TreeMap<>();

                for (Interaction interaction : interactions) {

                        if (interaction == null || interaction.getOccurredAt() == null) {
                                continue;
                        }

                        LocalDate date = interaction.getOccurredAt().toLocalDate();

                        dailyGroups.computeIfAbsent(date, key -> new ArrayList<>())
                                        .add(interaction);
                }

                return dailyGroups.entrySet().stream()
                                .map(entry -> {

                                        List<Interaction> dailyInteractions = entry.getValue();

                                        long positive = dailyInteractions.stream()
                                                        .filter(i -> i.getMoodRating() >= 6)
                                                        .count();

                                        long negative = dailyInteractions.stream()
                                                        .filter(i -> i.getMoodRating() <= 4)
                                                        .count();

                                        long neutral = dailyInteractions.stream()
                                                        .filter(i -> i.getMoodRating() == 5)
                                                        .count();

                                        double averageMood = dailyInteractions.stream()
                                                        .mapToInt(Interaction::getMoodRating)
                                                        .average()
                                                        .orElse(0.0);

                                        return new DailyTrendResponse(
                                                        entry.getKey(),
                                                        dailyInteractions.size(),
                                                        positive,
                                                        negative,
                                                        neutral,
                                                        averageMood);
                                })
                                .toList();
        }
}
