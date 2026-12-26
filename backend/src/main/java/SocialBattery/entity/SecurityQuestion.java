
package SocialBattery.entity;

import jakarta.persistence.*;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;

@Entity
@Table(name = "security_questions")
public class SecurityQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String question;

    public SecurityQuestion() {
    }

    public SecurityQuestion(String question) {
        this.question = question;
    }

    public Long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
