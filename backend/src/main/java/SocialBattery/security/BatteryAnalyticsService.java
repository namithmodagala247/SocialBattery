package SocialBattery.service;

import SocialBattery.dto.BatteryAnalyticsResponse;
import SocialBattery.entity.BatteryHistory;
import SocialBattery.repository.BatteryHistoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BatteryAnalyticsService {

    private final BatteryHistoryRepository historyRepository;

    public BatteryAnalyticsService(
            BatteryHistoryRepository historyRepository) {

        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public BatteryAnalyticsResponse getAnalytics(Long userId) {

        List<BatteryHistory> history = historyRepository
                .findByUser_IdOrderByRecordedAtAsc(userId);

        if (history.isEmpty()) {
            throw new IllegalStateException(
                    "No battery history available");
        }

        int total = history.size();

        double totalSocial = 0;
        double totalMental = 0;
        double totalEmotional = 0;

        double highestSocial = 0;
        double highestMental = 0;
        double highestEmotional = 0;

        double lowestSocial = 100;
        double lowestMental = 100;
        double lowestEmotional = 100;

        for (BatteryHistory snapshot : history) {

            double social = snapshot.getSocialEnergy();
            double mental = snapshot.getMentalEnergy();
            double emotional = snapshot.getEmotionalEnergy();

            totalSocial += social;
            totalMental += mental;
            totalEmotional += emotional;

            highestSocial = Math.max(highestSocial, social);
            highestMental = Math.max(highestMental, mental);
            highestEmotional = Math.max(highestEmotional, emotional);

            lowestSocial = Math.min(lowestSocial, social);
            lowestMental = Math.min(lowestMental, mental);
            lowestEmotional = Math.min(lowestEmotional, emotional);
        }

        BatteryHistory first = history.get(0);
        BatteryHistory latest = history.get(total - 1);

        return new BatteryAnalyticsResponse(
                total,

                latest.getSocialEnergy(),
                latest.getMentalEnergy(),
                latest.getEmotionalEnergy(),

                totalSocial / total,
                totalMental / total,
                totalEmotional / total,

                highestSocial,
                highestMental,
                highestEmotional,

                lowestSocial,
                lowestMental,
                lowestEmotional,

                latest.getSocialEnergy() - first.getSocialEnergy(),
                latest.getMentalEnergy() - first.getMentalEnergy(),
                latest.getEmotionalEnergy() - first.getEmotionalEnergy());
    }
}