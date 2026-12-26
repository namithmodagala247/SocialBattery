
package SocialBattery.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ForgotPasswordRequest {

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Please enter a valid email address")
    @Size(max = 254, message = "Email cannot exceed 254 characters")
    private String email;

    @NotNull(message = "Security answers are required")
    @Size(min = 3, max = 3, message = "Exactly 3 security answers are required")
    @Valid
    private List<SecurityAnswer> securityAnswers;

    @NotBlank(message = "New password cannot be empty")
    @Size(min = 8, max = 128, message = "New password must contain between 8 and 128 characters")
    private String newPassword;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<SecurityAnswer> getSecurityAnswers() {
        return securityAnswers;
    }

    public void setSecurityAnswers(List<SecurityAnswer> securityAnswers) {
        this.securityAnswers = securityAnswers;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public static class SecurityAnswer {

        @NotNull(message = "Question ID is required")
        private Long questionId;

        @NotBlank(message = "Security answer cannot be empty")
        @Size(max = 200, message = "Security answer cannot exceed 200 characters")
        private String answer;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }
    }
}
