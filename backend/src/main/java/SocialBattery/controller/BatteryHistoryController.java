package SocialBattery.controller;

import SocialBattery.dto.BatteryHistoryResponse;
import SocialBattery.entity.User;
import SocialBattery.repository.UserRepository;
import SocialBattery.service.BatteryHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/battery/history")
public class BatteryHistoryController {

    private final BatteryHistoryService historyService;
    private final UserRepository userRepository;

    public BatteryHistoryController(
            BatteryHistoryService historyService,
            UserRepository userRepository) {

        this.historyService = historyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<BatteryHistoryResponse>> getHistory(
            Authentication authentication,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        List<BatteryHistoryResponse> history;

        try {

            if (startDate == null && endDate == null) {

                history = historyService
                        .getRecentHistory(user.getId())
                        .stream()
                        .map(BatteryHistoryResponse::new)
                        .toList();

            } else if (startDate == null || endDate == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Both startDate and endDate are required");

            } else {

                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);

                history = historyService
                        .getHistoryBetweenDates(
                                user.getId(), start, end)
                        .stream()
                        .map(BatteryHistoryResponse::new)
                        .toList();
            }

        } catch (DateTimeParseException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid date format. Use yyyy-MM-dd");

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage());
        }

        return ResponseEntity.ok(history);
    }
}