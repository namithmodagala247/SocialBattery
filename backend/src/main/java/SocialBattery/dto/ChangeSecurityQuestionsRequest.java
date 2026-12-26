
package SocialBattery.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ChangeSecurityQuestionsRequest {

    @NotBlank(message = "Current password is required")
    @Size(max = 128, message = "Current password cannot exceed 128 characters")
    private String currentPassword;

    @NotNull(message = "Security answers are required")
    @Size(min = 3, max = 3, message = "Exactly 3 security answers are required")
    @Valid
    private List<SecurityAnswer> securityAnswers;

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public List<SecurityAnswer> getSecurityAnswers() {
        return securityAnswers;
    }

    public void setSecurityAnswers(List<SecurityAnswer> securityAnswers) {
        this.securityAnswers = securityAnswers;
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
