
package SocialBattery.controller;

import SocialBattery.dto.DailyTrendResponse;
import SocialBattery.service.DailyTrendService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactions/trends")
public class DailyTrendController {

    private final DailyTrendService dailyTrendService;

    public DailyTrendController(
            DailyTrendService dailyTrendService) {

        this.dailyTrendService = dailyTrendService;
    }

    @GetMapping("/daily")
    public ResponseEntity<List<DailyTrendResponse>> getDailyTrends(
            Authentication authentication) {

        List<DailyTrendResponse> trends = dailyTrendService.getDailyTrends(
                authentication.getName());

        return ResponseEntity.ok(trends);
    }
}
