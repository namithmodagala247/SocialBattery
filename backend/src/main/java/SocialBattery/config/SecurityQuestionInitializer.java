
package SocialBattery.config;

import SocialBattery.entity.SecurityQuestion;
import SocialBattery.repository.SecurityQuestionRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;

@Configuration
public class SecurityQuestionInitializer {

    @Bean
    CommandLineRunner initializeSecurityQuestions(
            SecurityQuestionRepository repository) {

        return args -> {
            if (repository.count() == 0) {

                List<SecurityQuestion> questions = List.of(
                        new SecurityQuestion("What was the name of your first school?"),
                        new SecurityQuestion("What was your childhood nickname?"),
                        new SecurityQuestion("What is the name of your first pet?"),
                        new SecurityQuestion("In which city were you born?"),
                        new SecurityQuestion("What was your favourite childhood game?"),
                        new SecurityQuestion("What is the name of your childhood best friend?"),
                        new SecurityQuestion("What was your favourite subject in school?"),
                        new SecurityQuestion("What is the name of your favourite teacher?"));

                repository.saveAll(questions);
            }
        };
    }
}
