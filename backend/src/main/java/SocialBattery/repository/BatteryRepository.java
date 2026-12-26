
package SocialBattery.repository;

import SocialBattery.entity.Battery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BatteryRepository
        extends JpaRepository<Battery, Long> {

    Optional<Battery> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    void deleteByUser_Id(Long userId);
}
