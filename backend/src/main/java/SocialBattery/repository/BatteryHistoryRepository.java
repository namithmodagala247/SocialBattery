package SocialBattery.repository;

import SocialBattery.entity.BatteryHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BatteryHistoryRepository
        extends JpaRepository<BatteryHistory, Long> {

    List<BatteryHistory> findByUser_IdOrderByRecordedAtAsc(Long userId);

    List<BatteryHistory> findTop30ByUser_IdOrderByRecordedAtDesc(Long userId);

    List<BatteryHistory> findByUser_IdAndRecordedAtBetweenOrderByRecordedAtAsc(
            Long userId,
            LocalDateTime startDate,
            LocalDateTime endDate);

    void deleteByUser_Id(Long userId);
}