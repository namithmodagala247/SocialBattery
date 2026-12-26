
package SocialBattery.controller;

import SocialBattery.dto.BatteryResponse;
import SocialBattery.entity.Battery;
import SocialBattery.service.BatteryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/battery")
public class BatteryController {

    private final BatteryService batteryService;

    public BatteryController(BatteryService batteryService) {
        this.batteryService = batteryService;
    }

    @GetMapping
    public ResponseEntity<BatteryResponse> getBattery(
            Authentication authentication) {

        Battery battery = batteryService.getOrCreateBattery(
                authentication.getName());

        return ResponseEntity.ok(
                new BatteryResponse(battery));
    }
}
