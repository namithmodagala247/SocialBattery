
package SocialBattery.controller;

import SocialBattery.dto.BatteryComparisonResponse;
import SocialBattery.entity.User;
import SocialBattery.repository.UserRepository;
import SocialBattery.service.BatteryComparisonService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/battery/compare")
public class BatteryComparisonController {

    private final BatteryComparisonService comparisonService;
    private final UserRepository userRepository;

    public BatteryComparisonController(
            BatteryComparisonService comparisonService,
            UserRepository userRepository) {

        this.comparisonService = comparisonService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<BatteryComparisonResponse> compareSnapshots(
            @RequestParam Long firstSnapshotId,
            @RequestParam Long secondSnapshotId,
            Authentication authentication) {

        if (firstSnapshotId == null || firstSnapshotId <= 0
                || secondSnapshotId == null || secondSnapshotId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Snapshot IDs must be positive");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        BatteryComparisonResponse comparison = comparisonService.compareSnapshots(
                user.getId(),
                firstSnapshotId,
                secondSnapshotId);

        return ResponseEntity.ok(comparison);
    }
}
