
package SocialBattery.service;

import SocialBattery.dto.BatteryComparisonResponse;
import SocialBattery.entity.BatteryHistory;
import SocialBattery.repository.BatteryHistoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BatteryComparisonService {

        private final BatteryHistoryRepository historyRepository;

        public BatteryComparisonService(
                        BatteryHistoryRepository historyRepository) {
                this.historyRepository = historyRepository;
        }

        @Transactional(readOnly = true)
        public BatteryComparisonResponse compareSnapshots(
                        Long userId,
                        Long firstSnapshotId,
                        Long secondSnapshotId) {

                if (userId == null || userId <= 0
                                || firstSnapshotId == null || firstSnapshotId <= 0
                                || secondSnapshotId == null || secondSnapshotId <= 0) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid snapshot details");
                }

                if (firstSnapshotId.equals(secondSnapshotId)) {
                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Please select two different snapshots");
                }

                BatteryHistory first = historyRepository
                                .findById(firstSnapshotId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "First snapshot not found"));

                BatteryHistory second = historyRepository
                                .findById(secondSnapshotId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Second snapshot not found"));

                if (first.getUser() == null
                                || first.getUser().getId() == null
                                || second.getUser() == null
                                || second.getUser().getId() == null) {

                        throw new ResponseStatusException(
                                        HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Snapshot ownership information is unavailable");
                }

                if (!first.getUser().getId().equals(userId)
                                || !second.getUser().getId().equals(userId)) {

                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "You are not allowed to compare these snapshots");
                }

                return new BatteryComparisonResponse(
                                first.getRecordedAt(),
                                second.getRecordedAt(),
                                first.getSocialEnergy(),
                                second.getSocialEnergy(),
                                first.getMentalEnergy(),
                                second.getMentalEnergy(),
                                first.getEmotionalEnergy(),
                                second.getEmotionalEnergy());
        }
}
