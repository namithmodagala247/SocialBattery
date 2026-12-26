package SocialBattery.controller;

import SocialBattery.dto.BatteryRecommendationResponse;
import SocialBattery.entity.Battery;
import SocialBattery.service.BatteryRecommendationService;
import SocialBattery.service.BatteryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/battery")
public class BatteryRecommendationController {

    private final BatteryService batteryService;
    private final BatteryRecommendationService recommendationService;

    public BatteryRecommendationController(
            BatteryService batteryService,
            BatteryRecommendationService recommendationService) {

        this.batteryService = batteryService;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/recommendations")
    public ResponseEntity<BatteryRecommendationResponse> getRecommendations(
            Authentication authentication) {

        Battery battery = batteryService.getOrCreateBattery(
                authentication.getName());

        BatteryRecommendationResponse response = recommendationService.generateRecommendations(battery);

        return ResponseEntity.ok(response);
    }
}