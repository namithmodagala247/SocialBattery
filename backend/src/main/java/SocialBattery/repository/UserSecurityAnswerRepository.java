
package SocialBattery.repository;

import SocialBattery.entity.User;
import SocialBattery.entity.UserSecurityAnswer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserSecurityAnswerRepository
        extends JpaRepository<UserSecurityAnswer, Long> {

    List<UserSecurityAnswer> findByUser(User user);

    List<UserSecurityAnswer> findByUser_Email(String email);

    @Modifying
    @Query("DELETE FROM UserSecurityAnswer a WHERE a.user = :user")
    void deleteByUser(@Param("user") User user);
}
