
package SocialBattery.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<Map<String, Object>> handleResponseStatus(
                        ResponseStatusException ex) {

                HttpStatus status = HttpStatus.valueOf(
                                ex.getStatusCode().value());

                Map<String, Object> response = Map.of(
                                "timestamp", Instant.now().toString(),
                                "status", status.value(),
                                "error", status.getReasonPhrase(),
                                "message", ex.getReason() != null
                                                ? ex.getReason()
                                                : "Request failed");

                return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidationErrors(
                        MethodArgumentNotValidException ex) {

                String errors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> error.getField() + ": "
                                                + error.getDefaultMessage())
                                .distinct()
                                .collect(Collectors.joining("; "));

                Map<String, Object> response = Map.of(
                                "timestamp", Instant.now().toString(),
                                "status", HttpStatus.BAD_REQUEST.value(),
                                "error", "Bad Request",
                                "message", errors.isBlank()
                                                ? "Invalid request data"
                                                : errors);

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, Object>> handleUnexpectedErrors(
                        Exception ex) {

                Map<String, Object> response = Map.of(
                                "timestamp", Instant.now().toString(),
                                "status", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                "error", "Internal Server Error",
                                "message", "An unexpected error occurred");

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(response);
        }
}
