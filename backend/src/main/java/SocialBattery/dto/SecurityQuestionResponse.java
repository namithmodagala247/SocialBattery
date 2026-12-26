package SocialBattery.dto;

public class SecurityQuestionResponse {

    private Long id;
    private String question;

    public SecurityQuestionResponse(Long id, String question) {
        this.id = id;
        this.question = question;
    }

    public Long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }
}