package SocialBattery.repository;

import SocialBattery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import SocialBattery.dto.ChangeSecurityQuestionsRequest;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}