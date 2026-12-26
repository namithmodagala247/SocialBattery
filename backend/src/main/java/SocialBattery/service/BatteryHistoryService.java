
package SocialBattery.service;

import SocialBattery.entity.Battery;
import SocialBattery.entity.BatteryHistory;
import SocialBattery.repository.BatteryHistoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class BatteryHistoryService {

    private final BatteryHistoryRepository historyRepository;

    public BatteryHistoryService(
            BatteryHistoryRepository historyRepository) {

        this.historyRepository = historyRepository;
    }

    @Transactional
    public BatteryHistory saveSnapshot(Battery battery) {

        if (battery == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Battery cannot be null");
        }

        if (battery.getUser() == null || battery.getUser().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Battery must belong to a valid user");
        }

        validateEnergy(battery.getSocialEnergy());
        validateEnergy(battery.getMentalEnergy());
        validateEnergy(battery.getEmotionalEnergy());

        BatteryHistory history = new BatteryHistory();

        history.setUser(battery.getUser());
        history.setSocialEnergy(battery.getSocialEnergy());
        history.setMentalEnergy(battery.getMentalEnergy());
        history.setEmotionalEnergy(battery.getEmotionalEnergy());

        return historyRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<BatteryHistory> getRecentHistory(Long userId) {

        validateUserId(userId);

        return historyRepository
                .findTop30ByUser_IdOrderByRecordedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<BatteryHistory> getHistoryBetweenDates(
            Long userId,
            LocalDate startDate,
            LocalDate endDate) {

        validateUserId(userId);

        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        return historyRepository
                .findByUser_IdAndRecordedAtBetweenOrderByRecordedAtAsc(
                        userId,
                        start,
                        end);
    }

    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user ID");
        }
    }

    private void validateEnergy(double energy) {

        if (!Double.isFinite(energy) || energy < 0 || energy > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Energy values must be between 0 and 100");
        }
    }
}
