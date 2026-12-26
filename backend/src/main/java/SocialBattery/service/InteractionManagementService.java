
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

@Service
public class InteractionManagementService {

        private final InteractionRepository interactionRepository;
        private final UserRepository userRepository;
        private final InteractionService interactionService;
        private final BatteryService batteryService;

        public InteractionManagementService(
                        InteractionRepository interactionRepository,
                        UserRepository userRepository,
                        InteractionService interactionService,
                        BatteryService batteryService) {

                this.interactionRepository = interactionRepository;
                this.userRepository = userRepository;
                this.interactionService = interactionService;
                this.batteryService = batteryService;
        }

        @Transactional
        public Interaction recordInteraction(
                        String email,
                        String type,
                        int intensity,
                        int duration,
                        int moodRating) {

                if (moodRating < 1 || moodRating > 10) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Mood rating must be between 1 and 10");
                }

                if (type == null || type.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Interaction type cannot be empty");
                }

                User user = getUserByEmail(email);

                String normalizedType = type.trim();

                double[] effects = interactionService.calculateEffect(
                                normalizedType,
                                intensity,
                                duration);

                Interaction interaction = new Interaction();

                interaction.setUser(user);
                interaction.setType(normalizedType);
                interaction.setIntensity(intensity);
                interaction.setDuration(duration);
                interaction.setSocialEffect(effects[0]);
                interaction.setMentalEffect(effects[1]);
                interaction.setEmotionalEffect(effects[2]);
                interaction.setMoodRating(moodRating);

                Interaction savedInteraction = interactionRepository.save(interaction);

                batteryService.updateBattery(
                                user.getEmail(),
                                effects[0],
                                effects[1],
                                effects[2]);

                return savedInteraction;
        }

        @Transactional(readOnly = true)
        public List<Interaction> getInteractionHistory(String email) {

                User user = getUserByEmail(email);

                return interactionRepository
                                .findByUser_IdOrderByOccurredAtDesc(user.getId());
        }

        @Transactional
        public void deleteInteraction(
                        String email,
                        Long interactionId) {

                if (interactionId == null || interactionId <= 0) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid interaction ID");
                }

                User user = getUserByEmail(email);

                Interaction interaction = interactionRepository
                                .findById(interactionId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Interaction not found"));

                if (interaction.getUser() == null
                                || interaction.getUser().getId() == null) {

                        throw new ResponseStatusException(
                                        HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Interaction ownership information is unavailable");
                }

                if (!interaction.getUser().getId().equals(user.getId())) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You are not allowed to delete this interaction");
                }

                interactionRepository.delete(interaction);

                List<Interaction> remainingInteractions = interactionRepository
                                .findByUser_IdOrderByOccurredAtAsc(user.getId());

                batteryService.recalculateBattery(
                                user.getEmail(),
                                remainingInteractions);
        }

        private User getUserByEmail(String email) {

                if (email == null || email.isBlank()) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Email cannot be empty");
                }

                return userRepository.findByEmail(email.trim())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));
        }
}
