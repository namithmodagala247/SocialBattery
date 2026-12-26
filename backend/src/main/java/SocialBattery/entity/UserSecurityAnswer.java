package SocialBattery.entity;

import jakarta.persistence.*;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;

@Entity
@Table(name = "user_security_answers", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "user_id", "question_id" })
})
public class UserSecurityAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private SecurityQuestion question;

    @Column(nullable = false)
    private String answerHash;

    public UserSecurityAnswer() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SecurityQuestion getQuestion() {
        return question;
    }

    public void setQuestion(SecurityQuestion question) {
        this.question = question;
    }

    public String getAnswerHash() {
        return answerHash;
    }

    public void setAnswerHash(String answerHash) {
        this.answerHash = answerHash;
    }
}