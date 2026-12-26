
package SocialBattery.service;

import SocialBattery.entity.Battery;
import SocialBattery.entity.Interaction;
import SocialBattery.entity.User;
import SocialBattery.repository.BatteryRepository;
import SocialBattery.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class BatteryService {

    private final BatteryRepository batteryRepository;
    private final UserRepository userRepository;
    private final BatteryHistoryService batteryHistoryService;

    public BatteryService(
            BatteryRepository batteryRepository,
            UserRepository userRepository,
            BatteryHistoryService batteryHistoryService) {

        this.batteryRepository = batteryRepository;
        this.userRepository = userRepository;
        this.batteryHistoryService = batteryHistoryService;
    }

    @Transactional
    public Battery getOrCreateBattery(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email cannot be empty");
        }

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        return batteryRepository
                .findByUser_Id(user.getId())
                .orElseGet(() -> {

                    Battery battery = new Battery();
                    battery.setUser(user);

                    Battery savedBattery = batteryRepository.save(battery);

                    batteryHistoryService.saveSnapshot(savedBattery);

                    return savedBattery;
                });
    }

    @Transactional
    public Battery updateBattery(
            String email,
            double socialEffect,
            double mentalEffect,
            double emotionalEffect) {

        Battery battery = getOrCreateBattery(email);

        double oldSocial = battery.getSocialEnergy();
        double oldMental = battery.getMentalEnergy();
        double oldEmotional = battery.getEmotionalEnergy();

        battery.setSocialEnergy(
                clamp(oldSocial + socialEffect));

        battery.setMentalEnergy(
                clamp(oldMental + mentalEffect));

        battery.setEmotionalEnergy(
                clamp(oldEmotional + emotionalEffect));

        Battery savedBattery = batteryRepository.save(battery);

        boolean changed = oldSocial != savedBattery.getSocialEnergy()
                || oldMental != savedBattery.getMentalEnergy()
                || oldEmotional != savedBattery.getEmotionalEnergy();

        if (changed) {
            batteryHistoryService.saveSnapshot(savedBattery);
        }

        return savedBattery;
    }

    @Transactional
    public Battery recalculateBattery(
            String email,
            List<Interaction> interactions) {

        if (interactions == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interaction list cannot be null");
        }

        if (interactions.stream().anyMatch(
                interaction -> interaction == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interaction list cannot contain null values");
        }

        Battery battery = getOrCreateBattery(email);

        double oldSocial = battery.getSocialEnergy();
        double oldMental = battery.getMentalEnergy();
        double oldEmotional = battery.getEmotionalEnergy();

        double social = 100.0;
        double mental = 100.0;
        double emotional = 100.0;

        List<Interaction> orderedInteractions = interactions.stream()
                .sorted(Comparator.comparing(
                        Interaction::getOccurredAt,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .toList();

        for (Interaction interaction : orderedInteractions) {

            social = clamp(social + interaction.getSocialEffect());
            mental = clamp(mental + interaction.getMentalEffect());
            emotional = clamp(emotional + interaction.getEmotionalEffect());
        }

        battery.setSocialEnergy(social);
        battery.setMentalEnergy(mental);
        battery.setEmotionalEnergy(emotional);

        Battery savedBattery = batteryRepository.save(battery);

        boolean changed = oldSocial != savedBattery.getSocialEnergy()
                || oldMental != savedBattery.getMentalEnergy()
                || oldEmotional != savedBattery.getEmotionalEnergy();

        if (changed) {
            batteryHistoryService.saveSnapshot(savedBattery);
        }

        return savedBattery;
    }

    private double clamp(double value) {

        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Energy value must be a finite number.");
        }

        return Math.max(0.0, Math.min(100.0, value));
    }
}
