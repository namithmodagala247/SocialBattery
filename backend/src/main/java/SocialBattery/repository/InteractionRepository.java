
package SocialBattery.repository;

import SocialBattery.entity.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository
        extends JpaRepository<Interaction, Long> {

    List<Interaction> findByUser_IdOrderByOccurredAtDesc(
            Long userId);

    List<Interaction> findByUser_IdOrderByOccurredAtAsc(
            Long userId);

    List<Interaction> findByUser_IdAndTypeIgnoreCase(
            Long userId,
            String type);

    List<Interaction> findTop10ByUser_IdOrderByOccurredAtDesc(
            Long userId);

    long countByUser_Id(Long userId);

    void deleteByUser_Id(Long userId);
}
