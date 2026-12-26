
package SocialBattery.service;

import SocialBattery.entity.Battery;
import SocialBattery.entity.User;
import SocialBattery.repository.BatteryRepository;
import SocialBattery.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BatteryServiceTest {

        @Mock
        private BatteryRepository batteryRepository;

        @Mock
        private UserRepository userRepository;

        @Mock
        private BatteryHistoryService batteryHistoryService;

        @Mock
        private User user;

        @InjectMocks
        private BatteryService batteryService;

        private Battery battery;

        private static final String EMAIL = "test@example.com";
        private static final Long USER_ID = 1L;

        @BeforeEach
        void setUp() {

                when(userRepository.findByEmail(EMAIL))
                                .thenReturn(Optional.of(user));

                when(user.getId()).thenReturn(USER_ID);

                battery = new Battery();
                battery.setUser(user);

                when(batteryRepository.findByUser_Id(USER_ID))
                                .thenReturn(Optional.of(battery));
        }

        @Test
        void shouldRejectNaNSocialEnergyEffect() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> batteryService.updateBattery(
                                                EMAIL, Double.NaN, 0, 0));

                verify(batteryRepository, never()).save(any(Battery.class));
        }

        @Test
        void shouldRejectPositiveInfinity() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> batteryService.updateBattery(
                                                EMAIL, Double.POSITIVE_INFINITY, 0, 0));

                verify(batteryRepository, never()).save(any(Battery.class));
        }

        @Test
        void shouldRejectNegativeInfinity() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> batteryService.updateBattery(
                                                EMAIL, Double.NEGATIVE_INFINITY, 0, 0));

                verify(batteryRepository, never()).save(any(Battery.class));
        }

        @Test
        void shouldUpdateBatteryWithValidEnergyEffects() {

                when(batteryRepository.save(any(Battery.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Battery result = batteryService.updateBattery(
                                EMAIL, -20, -30, -40);

                assertEquals(80.0, result.getSocialEnergy());
                assertEquals(70.0, result.getMentalEnergy());
                assertEquals(60.0, result.getEmotionalEnergy());

                verify(batteryRepository).save(battery);
                verify(batteryHistoryService).saveSnapshot(battery);
        }

        @Test
        void shouldClampEnergyValuesToZeroAndHundred() {

                when(batteryRepository.save(any(Battery.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Battery result = batteryService.updateBattery(
                                EMAIL, -200, 200, -200);

                assertEquals(0.0, result.getSocialEnergy());
                assertEquals(100.0, result.getMentalEnergy());
                assertEquals(0.0, result.getEmotionalEnergy());

                verify(batteryRepository).save(battery);
                verify(batteryHistoryService).saveSnapshot(battery);
        }
}
