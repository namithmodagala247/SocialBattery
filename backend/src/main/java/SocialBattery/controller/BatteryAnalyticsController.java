package SocialBattery.controller;

import SocialBattery.dto.BatteryAnalyticsResponse;
import SocialBattery.entity.User;
import SocialBattery.repository.UserRepository;
import SocialBattery.service.BatteryAnalyticsService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/battery/analytics")
public class BatteryAnalyticsController {

    private final BatteryAnalyticsService analyticsService;
    private final UserRepository userRepository;

    public BatteryAnalyticsController(
            BatteryAnalyticsService analyticsService,
            UserRepository userRepository) {

        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<BatteryAnalyticsResponse> getAnalytics(
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        BatteryAnalyticsResponse analytics = analyticsService.getAnalytics(user.getId());

        return ResponseEntity.ok(analytics);
    }
}