
package SocialBattery.service;

import SocialBattery.entity.Interaction;
import SocialBattery.entity.User;
import SocialBattery.repository.InteractionRepository;
import SocialBattery.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class InteractionInsightsService {

        private final InteractionRepository interactionRepository;
        private final UserRepository userRepository;

        public InteractionInsightsService(
                        InteractionRepository interactionRepository,
                        UserRepository userRepository) {

                this.interactionRepository = interactionRepository;
                this.userRepository = userRepository;
        }

        @Transactional(readOnly = true)
        public Map<String, Object> getPersonalAverageEffect(
                        String email,
                        String type) {

                if (email == null || email.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Email cannot be empty");
                }

                if (type == null || type.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Interaction type cannot be empty");
                }

                String normalizedType = type.trim();

                User user = userRepository.findByEmail(email.trim())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                List<Interaction> interactions = interactionRepository.findByUser_IdAndTypeIgnoreCase(
                                user.getId(),
                                normalizedType);

                if (interactions == null || interactions.isEmpty()) {
                        return emptyResult(normalizedType);
                }

                List<Interaction> validInteractions = interactions.stream()
                                .filter(interaction -> interaction != null)
                                .filter(interaction -> Double.isFinite(interaction.getSocialEffect())
                                                && Double.isFinite(interaction.getMentalEffect())
                                                && Double.isFinite(interaction.getEmotionalEffect()))
                                .toList();

                if (validInteractions.isEmpty()) {
                        return emptyResult(normalizedType);
                }

                double averageSocial = validInteractions.stream()
                                .mapToDouble(Interaction::getSocialEffect)
                                .average()
                                .orElse(0.0);

                double averageMental = validInteractions.stream()
                                .mapToDouble(Interaction::getMentalEffect)
                                .average()
                                .orElse(0.0);

                double averageEmotional = validInteractions.stream()
                                .mapToDouble(Interaction::getEmotionalEffect)
                                .average()
                                .orElse(0.0);

                return Map.of(
                                "type", normalizedType,
                                "averageSocialEffect", averageSocial,
                                "averageMentalEffect", averageMental,
                                "averageEmotionalEffect", averageEmotional,
                                "total", validInteractions.size());
        }

        private Map<String, Object> emptyResult(String type) {

                return Map.of(
                                "type", type,
                                "averageSocialEffect", 0.0,
                                "averageMentalEffect", 0.0,
                                "averageEmotionalEffect", 0.0,
                                "total", 0);
        }
}
