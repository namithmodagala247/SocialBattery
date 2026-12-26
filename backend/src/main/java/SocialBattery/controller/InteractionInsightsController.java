package SocialBattery.controller;

import SocialBattery.service.InteractionInsightsService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Map;

@RestController
@RequestMapping("/api/interactions/insights")
public class InteractionInsightsController {

    private final InteractionInsightsService insightsService;

    public InteractionInsightsController(
            InteractionInsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPersonalInsights(
            @RequestParam(required = false) String type,
            Authentication authentication) {

        if (type == null || type.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interaction type is required");
        }

        Map<String, Object> insights = insightsService.getPersonalAverageEffect(
                authentication.getName(),
                type);

        return ResponseEntity.ok(insights);
    }
}