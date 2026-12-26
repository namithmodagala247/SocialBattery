
package SocialBattery.repository;

import SocialBattery.entity.SecurityQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;

public interface SecurityQuestionRepository
        extends JpaRepository<SecurityQuestion, Long> {
}
