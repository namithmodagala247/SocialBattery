
package SocialBattery.controller;

import SocialBattery.service.DashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboard(
            Authentication authentication) {

        Map<String, Object> dashboard = dashboardService.getDashboard(
                authentication.getName());

        return ResponseEntity.ok(dashboard);
    }
}
