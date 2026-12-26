
package SocialBattery.controller;

import SocialBattery.dto.RegisterRequest;
import SocialBattery.dto.ForgotPasswordRequest;
import SocialBattery.security.JwtService;
import SocialBattery.entity.User;
import SocialBattery.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;
import SocialBattery.dto.UpdateProfileRequest;
import SocialBattery.dto.ChangePasswordRequest;
import SocialBattery.dto.DeleteAccountRequest;
import SocialBattery.dto.LoginRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

        private final AuthService authService;
        private final JwtService jwtService;

        public AuthController(
                        AuthService authService,
                        JwtService jwtService) {
                this.authService = authService;
                this.jwtService = jwtService;
        }

        // LOGIN

        @PostMapping("/login")
        public ResponseEntity<?> login(
                        @Valid @RequestBody LoginRequest request) {

                try {
                        User user = authService.login(
                                        request.getEmail(),
                                        request.getPassword());

                        String token = jwtService.generateToken(user.getEmail());

                        return ResponseEntity.ok(Map.of(
                                        "message", "Login successful!",
                                        "token", token,
                                        "userId", user.getId(),
                                        "name", user.getName(),
                                        "email", user.getEmail()));

                } catch (RuntimeException e) {
                        return ResponseEntity.status(401)
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        // PROFILE

        @GetMapping("/profile")
        public ResponseEntity<?> profile(
                        org.springframework.security.core.Authentication authentication) {

                try {
                        return ResponseEntity.ok(
                                        authService.getUserProfile(authentication.getName()));

                } catch (RuntimeException e) {
                        return ResponseEntity.status(404).body(
                                        Map.of("error", "User profile not found"));
                }
        }

        // REGISTER
        @PostMapping("/register")
        public ResponseEntity<?> register(
                        @Valid @RequestBody RegisterRequest request) {
                try {
                        User user = authService.register(request);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Registration successful!",
                                        "userId", user.getId(),
                                        "name", user.getName(),
                                        "email", user.getEmail()));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("error", e.getMessage()));
                }
        }

        // GET RECOVERY QUESTIONS
        @GetMapping("/recovery-questions")
        public ResponseEntity<?> getRecoveryQuestions(
                        @RequestParam String email) {
                try {
                        return ResponseEntity.ok(
                                        authService.getRecoveryQuestions(email));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error",
                                                        "Unable to retrieve recovery questions"));
                }
        }

        // RESET PASSWORD
        @PostMapping("/reset-password")
        public ResponseEntity<?> resetPassword(
                        @Valid @RequestBody ForgotPasswordRequest request) {
                try {
                        authService.resetPassword(request);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Password reset successful!"));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error", e.getMessage()));
                }
        }

        // CHANGE SECURITY QUESTIONS
        @PutMapping("/security-questions")
        public ResponseEntity<?> changeSecurityQuestions(
                        @Valid @RequestBody ChangeSecurityQuestionsRequest request,
                        org.springframework.security.core.Authentication authentication) {

                try {
                        authService.changeSecurityQuestions(
                                        authentication.getName(),
                                        request);

                        return ResponseEntity.ok(Map.of(
                                        "message",
                                        "Security questions updated successfully!"));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error", e.getMessage()));
                }
        }

        // UPDATE PROFILE
        @PutMapping("/profile")
        public ResponseEntity<?> updateProfile(
                        @Valid @RequestBody UpdateProfileRequest request,
                        org.springframework.security.core.Authentication authentication) {

                try {
                        User updatedUser = authService.updateProfile(
                                        authentication.getName(),
                                        request);

                        String newToken = jwtService.generateToken(
                                        updatedUser.getEmail());

                        return ResponseEntity.ok(Map.of(
                                        "message", "Profile updated successfully!",
                                        "userId", updatedUser.getId(),
                                        "name", updatedUser.getName(),
                                        "email", updatedUser.getEmail(),
                                        "token", newToken));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error", e.getMessage()));
                }
        }

        // CHANGE PASSWORD
        @PutMapping("/change-password")
        public ResponseEntity<?> changePassword(
                        @Valid @RequestBody ChangePasswordRequest request,
                        org.springframework.security.core.Authentication authentication) {

                try {
                        authService.changePassword(
                                        authentication.getName(),
                                        request);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Password changed successfully!"));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error", e.getMessage()));
                }
        }

        // DELETE ACCOUNT
        @DeleteMapping("/account")
        public ResponseEntity<?> deleteAccount(
                        @Valid @RequestBody DeleteAccountRequest request,
                        org.springframework.security.core.Authentication authentication) {

                try {
                        authService.deleteAccount(
                                        authentication.getName(),
                                        request);

                        return ResponseEntity.ok(Map.of(
                                        "message", "Account deleted successfully!"));

                } catch (RuntimeException e) {
                        return ResponseEntity.badRequest().body(
                                        Map.of("error", e.getMessage()));
                }
        }

}
