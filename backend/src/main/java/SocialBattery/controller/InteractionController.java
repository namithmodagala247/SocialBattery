
package SocialBattery.controller;

import SocialBattery.dto.InteractionRequest;
import SocialBattery.dto.InteractionResponse;
import SocialBattery.entity.Interaction;
import SocialBattery.service.InteractionManagementService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/interactions")
public class InteractionController {

        private final InteractionManagementService interactionService;

        public InteractionController(
                        InteractionManagementService interactionService) {
                this.interactionService = interactionService;
        }

        @PostMapping
        public ResponseEntity<InteractionResponse> recordInteraction(
                        @Valid @RequestBody InteractionRequest request,
                        Authentication authentication) {

                try {
                        Interaction interaction = interactionService.recordInteraction(
                                        authentication.getName(),
                                        request.getType(),
                                        request.getIntensity(),
                                        request.getDuration(),
                                        request.getMoodRating());

                        return ResponseEntity.ok(
                                        new InteractionResponse(interaction));

                } catch (IllegalArgumentException exception) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        exception.getMessage());
                }
        }

        @GetMapping
        public ResponseEntity<List<InteractionResponse>> getHistory(
                        Authentication authentication) {

                List<InteractionResponse> history = interactionService
                                .getInteractionHistory(authentication.getName())
                                .stream()
                                .map(InteractionResponse::new)
                                .toList();

                return ResponseEntity.ok(history);
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<String> deleteInteraction(
                        @PathVariable Long id,
                        Authentication authentication) {

                interactionService.deleteInteraction(
                                authentication.getName(),
                                id);

                return ResponseEntity.ok(
                                "Interaction deleted successfully!");
        }
}
