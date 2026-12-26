
package SocialBattery;

import SocialBattery.dto.BatteryRecommendationResponse;
import SocialBattery.dto.RecommendationInsight;
import SocialBattery.entity.Battery;
import SocialBattery.entity.User;
import SocialBattery.entity.Interaction;
import SocialBattery.repository.InteractionRepository;
import SocialBattery.service.BatteryRecommendationService;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BackendApplicationTests {

	@Test
	void shouldReturnNoInsightsWhenAllEnergiesAreGoodAndNoInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(75.0);
		when(battery.getEmotionalEnergy()).thenReturn(90.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(80.0, response.getSocialEnergy());
		assertEquals(75.0, response.getMentalEnergy());
		assertEquals(90.0, response.getEmotionalEnergy());
		assertEquals("GOOD", response.getOverallStatus());

		assertTrue(response.getInsights().isEmpty());
		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldReturnHighPriorityInsightsWhenAllEnergiesAreLowAndNoInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(10.0);
		when(battery.getMentalEnergy()).thenReturn(15.0);
		when(battery.getEmotionalEnergy()).thenReturn(5.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(10.0, response.getSocialEnergy());
		assertEquals(15.0, response.getMentalEnergy());
		assertEquals(5.0, response.getEmotionalEnergy());
		assertEquals("NEEDS_RECOVERY", response.getOverallStatus());

		assertEquals(3, response.getTotalInsights());
		assertEquals(3, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertTrue(response.getInsights().stream()
				.allMatch(insight -> "HIGH".equals(insight.getPriority())));
	}

	@Test
	void shouldHandleMixedEnergyLevelsCorrectly() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(15.0);
		when(battery.getMentalEnergy()).thenReturn(40.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(15.0, response.getSocialEnergy());
		assertEquals(40.0, response.getMentalEnergy());
		assertEquals(80.0, response.getEmotionalEnergy());
		assertEquals("MODERATE", response.getOverallStatus());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertEquals("HIGH", response.getInsights().get(0).getPriority());
		assertEquals("MEDIUM", response.getInsights().get(1).getPriority());
	}

	@Test
	void shouldHandleExactEnergyThresholdBoundaries() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(20.0);
		when(battery.getMentalEnergy()).thenReturn(50.0);
		when(battery.getEmotionalEnergy()).thenReturn(51.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(20.0, response.getSocialEnergy());
		assertEquals(50.0, response.getMentalEnergy());
		assertEquals(51.0, response.getEmotionalEnergy());
		assertEquals("MODERATE", response.getOverallStatus());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertEquals("HIGH", response.getInsights().get(0).getPriority());
		assertEquals("MEDIUM", response.getInsights().get(1).getPriority());
	}

	@Test
	void shouldDetectRepeatedDrainingInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Presentation");
		when(interaction3.getType()).thenReturn("Presentation");

		when(interaction1.getSocialEffect()).thenReturn(-10.0);
		when(interaction1.getMentalEffect()).thenReturn(-5.0);
		when(interaction1.getEmotionalEffect()).thenReturn(-3.0);

		when(interaction2.getSocialEffect()).thenReturn(-8.0);
		when(interaction2.getMentalEffect()).thenReturn(-4.0);
		when(interaction2.getEmotionalEffect()).thenReturn(-2.0);

		when(interaction3.getSocialEffect()).thenReturn(-12.0);
		when(interaction3.getMentalEffect()).thenReturn(-6.0);
		when(interaction3.getEmotionalEffect()).thenReturn(-4.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElseThrow();

		assertEquals("SOCIAL", drainingInsight.getCategory());
		assertEquals(3, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		assertEquals("GOOD", response.getOverallStatus());
		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertEquals("REPEATED_DRAINING_INTERACTIONS",
				response.getInsights().get(0).getTrigger());
		assertEquals("HIGH", response.getInsights().get(0).getPriority());

		assertEquals("REPEATED_NEGATIVE_MENTAL_EFFECT",
				response.getInsights().get(1).getTrigger());
		assertEquals("MEDIUM", response.getInsights().get(1).getPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldDetectPositiveMoodPattern() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getMoodRating()).thenReturn(9);
		when(interaction2.getMoodRating()).thenReturn(8);
		when(interaction3.getMoodRating()).thenReturn(10);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		RecommendationInsight positiveInsight = response.getInsights().stream()
				.filter(insight -> "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger()))
				.findFirst()
				.orElseThrow();

		assertEquals("EMOTIONAL", positiveInsight.getCategory());
		assertEquals(3, positiveInsight.getSupportingInteractions());
		assertEquals("LOW", positiveInsight.getPriority());

		assertEquals("GOOD", response.getOverallStatus());
		assertEquals(1, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(1, response.getLowPriorityCount());
		assertEquals("LOW", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotDetectPositiveMoodPatternWithOnlyTwoInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Friend");
		when(interaction2.getType()).thenReturn("Family");

		when(interaction1.getMoodRating()).thenReturn(9);
		when(interaction2.getMoodRating()).thenReturn(8);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotDetectRepeatedNegativeMentalEffectWithOnlyTwoInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Friend");

		when(interaction1.getMentalEffect()).thenReturn(-5.0);
		when(interaction2.getMentalEffect()).thenReturn(-8.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotDetectRepeatedDrainingInteractionsWithOnlyTwoInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Stranger");

		when(interaction1.getSocialEffect()).thenReturn(-10.0);
		when(interaction1.getMentalEffect()).thenReturn(-10.0);
		when(interaction1.getEmotionalEffect()).thenReturn(-10.0);

		when(interaction2.getSocialEffect()).thenReturn(-8.0);
		when(interaction2.getMentalEffect()).thenReturn(-8.0);
		when(interaction2.getEmotionalEffect()).thenReturn(-8.0);

		when(interaction1.getMoodRating()).thenReturn(5);
		when(interaction2.getMoodRating()).thenReturn(5);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotDetectRepeatedDrainingInteractionsWhenEffectsArePositive() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Gaming");
		when(interaction2.getType()).thenReturn("Gaming");
		when(interaction3.getType()).thenReturn("Gaming");

		when(interaction1.getSocialEffect()).thenReturn(5.0);
		when(interaction1.getMentalEffect()).thenReturn(8.0);
		when(interaction1.getEmotionalEffect()).thenReturn(6.0);

		when(interaction2.getSocialEffect()).thenReturn(4.0);
		when(interaction2.getMentalEffect()).thenReturn(7.0);
		when(interaction2.getEmotionalEffect()).thenReturn(5.0);

		when(interaction3.getSocialEffect()).thenReturn(6.0);
		when(interaction3.getMentalEffect()).thenReturn(9.0);
		when(interaction3.getEmotionalEffect()).thenReturn(7.0);

		when(interaction1.getMoodRating()).thenReturn(8);
		when(interaction2.getMoodRating()).thenReturn(8);
		when(interaction3.getMoodRating()).thenReturn(9);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "REPEATED_DRAINING_INTERACTIONS".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger())));

		assertEquals("GOOD", response.getOverallStatus());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldDetectRepeatedNegativeMentalEffectWithExactlyThreeInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Friend");
		when(interaction3.getType()).thenReturn("Family");

		when(interaction1.getMentalEffect()).thenReturn(-5.0);
		when(interaction2.getMentalEffect()).thenReturn(-8.0);
		when(interaction3.getMentalEffect()).thenReturn(-6.0);

		when(interaction1.getMoodRating()).thenReturn(5);
		when(interaction2.getMoodRating()).thenReturn(5);
		when(interaction3.getMoodRating()).thenReturn(5);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		RecommendationInsight mentalInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT".equals(insight.getTrigger()))
				.findFirst()
				.orElseThrow();

		assertEquals("MENTAL", mentalInsight.getCategory());
		assertEquals(3, mentalInsight.getSupportingInteractions());
		assertEquals("MEDIUM", mentalInsight.getPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldDetectPositiveMoodPatternWithExactlyThreeInteractions() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Friend");
		when(interaction2.getType()).thenReturn("Family");
		when(interaction3.getType()).thenReturn("Gaming");

		when(interaction1.getMoodRating()).thenReturn(7);
		when(interaction2.getMoodRating()).thenReturn(8);
		when(interaction3.getMoodRating()).thenReturn(9);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		RecommendationInsight positiveInsight = response.getInsights().stream()
				.filter(insight -> "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger()))
				.findFirst()
				.orElseThrow();

		assertEquals("EMOTIONAL", positiveInsight.getCategory());
		assertEquals(3, positiveInsight.getSupportingInteractions());
		assertEquals("LOW", positiveInsight.getPriority());

		assertEquals(1, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(1, response.getLowPriorityCount());
		assertEquals("LOW", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldDetectDrainingInteractionsUsingCombinedNegativeEffects() {
		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(battery.getUser()).thenReturn(user);
		when(user.getId()).thenReturn(1L);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Presentation");
		when(interaction3.getType()).thenReturn("Presentation");

		when(interaction1.getSocialEffect()).thenReturn(-10.0);
		when(interaction1.getMentalEffect()).thenReturn(3.0);
		when(interaction1.getEmotionalEffect()).thenReturn(2.0);

		when(interaction2.getSocialEffect()).thenReturn(-8.0);
		when(interaction2.getMentalEffect()).thenReturn(2.0);
		when(interaction2.getEmotionalEffect()).thenReturn(3.0);

		when(interaction3.getSocialEffect()).thenReturn(-12.0);
		when(interaction3.getMentalEffect()).thenReturn(4.0);
		when(interaction3.getEmotionalEffect()).thenReturn(3.0);

		when(interaction1.getMoodRating()).thenReturn(5);
		when(interaction2.getMoodRating()).thenReturn(5);
		when(interaction3.getMoodRating()).thenReturn(5);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS".equals(insight.getTrigger()))
				.findFirst()
				.orElseThrow();

		assertEquals("SOCIAL", drainingInsight.getCategory());
		assertEquals(3, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotDetectDrainingInteractionsWhenCombinedEffectsAreZero() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn("Presentation");
			when(interaction.getSocialEffect()).thenReturn(-5.0);
			when(interaction.getMentalEffect()).thenReturn(3.0);
			when(interaction.getEmotionalEffect()).thenReturn(2.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));
	}

	@Test
	void shouldHandleNullInteractionHistory() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(null);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		assertDoesNotThrow(() -> service.generateRecommendations(battery));
	}

	@Test
	void shouldHandleEmptyInteractionHistory() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);
		assertTrue(response.getInsights().isEmpty());
		assertEquals(0, response.getTotalInsights());
	}

	@Test
	void shouldGenerateHighPriorityInsightsAtExactlyTwentyEnergy() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(20.0);
		when(battery.getMentalEnergy()).thenReturn(20.0);
		when(battery.getEmotionalEnergy()).thenReturn(20.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(3, response.getTotalInsights());
		assertEquals(3, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());

		assertTrue(response.getInsights().stream()
				.allMatch(insight -> "HIGH".equals(insight.getPriority())));
	}

	@Test
	void shouldGenerateModeratePriorityInsightsAtExactlyFiftyEnergy() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(50.0);
		when(battery.getMentalEnergy()).thenReturn(50.0);
		when(battery.getEmotionalEnergy()).thenReturn(50.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(3, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(3, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());

		assertTrue(response.getInsights().stream()
				.allMatch(insight -> "MEDIUM".equals(insight.getPriority())));
	}

	@Test
	void shouldNotGenerateEnergyInsightsAboveFifty() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(51.0);
		when(battery.getMentalEnergy()).thenReturn(51.0);
		when(battery.getEmotionalEnergy()).thenReturn(51.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());

		assertTrue(response.getInsights().isEmpty());
	}

	@Test
	void shouldGenerateCorrectMixedPrioritySummary() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(15.0);
		when(battery.getMentalEnergy()).thenReturn(35.0);
		when(battery.getEmotionalEnergy()).thenReturn(75.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());

		assertEquals("HIGH", response.getMostImportantPriority());
	}

	@Test
	void shouldCalculateOverallStatusUsingAverageEnergy() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(20.0);
		when(battery.getMentalEnergy()).thenReturn(50.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals("MODERATE", response.getOverallStatus());
	}

	@Test
	void shouldReturnNeedsRecoveryAtExactlyTwentyAverageEnergy() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(20.0);
		when(battery.getMentalEnergy()).thenReturn(20.0);
		when(battery.getEmotionalEnergy()).thenReturn(20.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals("NEEDS_RECOVERY", response.getOverallStatus());
	}

	@Test
	void shouldReturnModerateAtExactlyFiftyAverageEnergy() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(40.0);
		when(battery.getMentalEnergy()).thenReturn(50.0);
		when(battery.getEmotionalEnergy()).thenReturn(60.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals("MODERATE", response.getOverallStatus());
	}

	@Test
	void shouldReturnGoodWhenAverageEnergyIsAboveFifty() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(60.0);
		when(battery.getMentalEnergy()).thenReturn(70.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals("GOOD", response.getOverallStatus());
	}

	@Test
	void shouldFetchRecentInteractionsForCorrectUser() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(25L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(25L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		service.generateRecommendations(battery);

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(25L);

		verifyNoMoreInteractions(repository);
	}

	@Test
	void shouldRequestLatestTenInteractionsInDescendingOrder() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(30L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(30L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		service.generateRecommendations(battery);

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(30L);

		verifyNoMoreInteractions(repository);
	}

	@Test
	void shouldSortInsightsByPriority() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn("Presentation");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-2.0);
			when(interaction.getEmotionalEffect()).thenReturn(-1.0);
			when(interaction.getMoodRating()).thenReturn(8);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(3, response.getInsights().size());

		assertEquals("HIGH",
				response.getInsights().get(0).getPriority());

		assertEquals("MEDIUM",
				response.getInsights().get(1).getPriority());

		assertEquals("LOW",
				response.getInsights().get(2).getPriority());
	}

	@Test
	void shouldKeepSummaryCountsConsistentWithInsights() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(15.0);
		when(battery.getMentalEnergy()).thenReturn(35.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		long highCount = response.getInsights().stream()
				.filter(i -> "HIGH".equals(i.getPriority()))
				.count();

		long mediumCount = response.getInsights().stream()
				.filter(i -> "MEDIUM".equals(i.getPriority()))
				.count();

		long lowCount = response.getInsights().stream()
				.filter(i -> "LOW".equals(i.getPriority()))
				.count();

		assertEquals(highCount, response.getHighPriorityCount());
		assertEquals(mediumCount, response.getMediumPriorityCount());
		assertEquals(lowCount, response.getLowPriorityCount());

		assertEquals(response.getInsights().size(),
				response.getTotalInsights());
	}

	@Test
	void shouldIdentifyHighAsMostImportantPriority() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(15.0);
		when(battery.getMentalEnergy()).thenReturn(35.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn("Presentation");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-2.0);
			when(interaction.getEmotionalEffect()).thenReturn(-1.0);
			when(interaction.getMoodRating()).thenReturn(8);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertEquals(5, response.getTotalInsights());

		assertEquals(2, response.getHighPriorityCount());
		assertEquals(2, response.getMediumPriorityCount());
		assertEquals(1, response.getLowPriorityCount());

		assertEquals("HIGH", response.getMostImportantPriority());
	}

	@Test
	void shouldNotCombineDifferentInteractionTypesForDrainingInsight() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Stranger");
		when(interaction3.getType()).thenReturn("Group Discussion");

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		// Different interaction types must not be combined
		// for repeated draining detection.
		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		// Three negative mental effects still form a pattern.
		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		// No positive mood pattern because all ratings are 5.
		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "POSITIVE_MOOD_PATTERN"
						.equals(insight.getTrigger())));

		assertEquals(1, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals(0, response.getLowPriorityCount());

		assertEquals("MEDIUM", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotGenerateRepeatedInsightsWithOnlyTwoInteractions() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(interaction1, interaction2)) {
			when(interaction.getType()).thenReturn("Presentation");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(9);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS".equals(insight.getTrigger())));

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT".equals(insight.getTrigger())));

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldTreatDifferentLetterCasesAsSameInteractionType() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn("Presentation");
		when(interaction3.getType()).thenReturn("presentation");

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(2, response.getTotalInsights());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldTreatInteractionTypesWithDifferentSpacesAsSameType() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn("Presentation");
		when(interaction2.getType()).thenReturn(" Presentation ");
		when(interaction3.getType()).thenReturn("PRESENTATION");

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleNullInteractionTypesWithoutCrashing() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn(null);
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleWhitespaceOnlyInteractionTypes() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn("   ");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleMixedNullBlankAndNormalInteractionTypes() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);
		Interaction interaction4 = mock(Interaction.class);

		when(interaction1.getType()).thenReturn(null);
		when(interaction2.getType()).thenReturn("   ");
		when(interaction3.getType()).thenReturn("Presentation");
		when(interaction4.getType()).thenReturn("Presentation");

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3, interaction4)) {

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2,
						interaction3, interaction4));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		// Null and blank types form one group of two, not three.
		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		// Negative mental effects are aggregated across all four interactions.
		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(1, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("MEDIUM", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldCountOnlyDrainingInteractionsOfSameType() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);
		Interaction interaction4 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3, interaction4)) {

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getMoodRating()).thenReturn(5);
		}

		// Three draining interactions
		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
		}

		// One positive interaction
		when(interaction4.getSocialEffect()).thenReturn(10.0);
		when(interaction4.getMentalEffect()).thenReturn(5.0);
		when(interaction4.getEmotionalEffect()).thenReturn(3.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2,
						interaction3, interaction4));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotTriggerRepeatedDrainingInsightForExactlyTwoInteractions() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2)) {

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(interaction1, interaction2));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertFalse(response.getInsights().stream()
				.anyMatch(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldTriggerRepeatedDrainingInsightForExactlyThreeInteractions() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3)) {

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(drainingInsight);
		assertEquals(3, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		RecommendationInsight mentalInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(mentalInsight);
		assertEquals(3, mentalInsight.getSupportingInteractions());
		assertEquals("MEDIUM", mentalInsight.getPriority());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldCountFourDrainingInteractionsCorrectly() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);
		Interaction interaction4 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3, interaction4)) {

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2,
						interaction3, interaction4));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(drainingInsight);
		assertEquals(4, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		RecommendationInsight mentalInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(mentalInsight);
		assertEquals(4, mentalInsight.getSupportingInteractions());
		assertEquals("MEDIUM", mentalInsight.getPriority());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldCountFiveDrainingInteractionsCorrectly() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		Interaction interaction1 = mock(Interaction.class);
		Interaction interaction2 = mock(Interaction.class);
		Interaction interaction3 = mock(Interaction.class);
		Interaction interaction4 = mock(Interaction.class);
		Interaction interaction5 = mock(Interaction.class);

		for (Interaction interaction : Arrays.asList(
				interaction1, interaction2, interaction3,
				interaction4, interaction5)) {

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Arrays.asList(
						interaction1, interaction2, interaction3,
						interaction4, interaction5));

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(drainingInsight);
		assertEquals(5, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		RecommendationInsight mentalInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(mentalInsight);
		assertEquals(5, mentalInsight.getSupportingInteractions());
		assertEquals("MEDIUM", mentalInsight.getPriority());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldCountAllTenRecentDrainingInteractionsCorrectly() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		List<Interaction> interactions = new java.util.ArrayList<>();

		for (int i = 0; i < 10; i++) {

			Interaction interaction = mock(Interaction.class);

			when(interaction.getType()).thenReturn("Friend");
			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(-5.0);
			when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			when(interaction.getMoodRating()).thenReturn(5);

			interactions.add(interaction);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(interactions);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(drainingInsight);
		assertEquals(10, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		RecommendationInsight mentalInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_NEGATIVE_MENTAL_EFFECT"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(mentalInsight);
		assertEquals(10, mentalInsight.getSupportingInteractions());
		assertEquals("MEDIUM", mentalInsight.getPriority());

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldKeepDifferentDrainingInteractionTypesSeparate() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		List<Interaction> interactions = new java.util.ArrayList<>();

		for (int i = 0; i < 10; i++) {

			Interaction interaction = mock(Interaction.class);

			when(interaction.getType()).thenReturn(
					i < 5 ? "Friend" : "Family");

			when(interaction.getSocialEffect()).thenReturn(-10.0);
			when(interaction.getMentalEffect()).thenReturn(0.0);
			when(interaction.getEmotionalEffect()).thenReturn(0.0);
			when(interaction.getMoodRating()).thenReturn(5);

			interactions.add(interaction);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(interactions);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		List<RecommendationInsight> drainingInsights = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.toList();

		assertEquals(2, drainingInsights.size());

		assertTrue(drainingInsights.stream()
				.allMatch(insight -> insight.getSupportingInteractions() == 5));

		assertTrue(drainingInsights.stream()
				.allMatch(insight -> "HIGH".equals(insight.getPriority())));

		assertEquals(2, response.getTotalInsights());
		assertEquals(2, response.getHighPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldExcludePositiveInteractionsFromDrainingCount() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		List<Interaction> interactions = new java.util.ArrayList<>();

		for (int i = 0; i < 10; i++) {

			Interaction interaction = mock(Interaction.class);

			when(interaction.getType()).thenReturn("Friend");

			if (i < 3) {
				when(interaction.getSocialEffect()).thenReturn(-10.0);
				when(interaction.getMentalEffect()).thenReturn(-5.0);
				when(interaction.getEmotionalEffect()).thenReturn(-3.0);
			} else {
				when(interaction.getSocialEffect()).thenReturn(10.0);
				when(interaction.getMentalEffect()).thenReturn(5.0);
				when(interaction.getEmotionalEffect()).thenReturn(3.0);
			}

			when(interaction.getMoodRating()).thenReturn(5);

			interactions.add(interaction);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(interactions);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		RecommendationInsight drainingInsight = response.getInsights().stream()
				.filter(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger()))
				.findFirst()
				.orElse(null);

		assertNotNull(drainingInsight);
		assertEquals(3, drainingInsight.getSupportingInteractions());
		assertEquals("HIGH", drainingInsight.getPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldNotGenerateDrainingInsightForZeroOrPositiveEffects() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		List<Interaction> interactions = new java.util.ArrayList<>();

		for (int i = 0; i < 10; i++) {

			Interaction interaction = mock(Interaction.class);

			when(interaction.getType()).thenReturn("Friend");

			if (i < 5) {
				when(interaction.getSocialEffect()).thenReturn(0.0);
				when(interaction.getMentalEffect()).thenReturn(0.0);
				when(interaction.getEmotionalEffect()).thenReturn(0.0);
			} else {
				when(interaction.getSocialEffect()).thenReturn(10.0);
				when(interaction.getMentalEffect()).thenReturn(5.0);
				when(interaction.getEmotionalEffect()).thenReturn(3.0);
			}

			when(interaction.getMoodRating()).thenReturn(5);

			interactions.add(interaction);
		}

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(interactions);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "REPEATED_DRAINING_INTERACTIONS"
						.equals(insight.getTrigger())));

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleNullInteractionHistorySafely() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(null);

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		assertTrue(response.getInsights().isEmpty());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleEmptyInteractionHistorySafely() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(80.0);
		when(battery.getMentalEnergy()).thenReturn(80.0);
		when(battery.getEmotionalEnergy()).thenReturn(80.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertTrue(response.getInsights().isEmpty());
		assertEquals(0, response.getTotalInsights());
		assertEquals(0, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals("NONE", response.getMostImportantPriority());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldGenerateBatteryInsightsWithoutInteractionHistory() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(15.0);
		when(battery.getMentalEnergy()).thenReturn(35.0);
		when(battery.getEmotionalEnergy()).thenReturn(10.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertEquals(3, response.getTotalInsights());
		assertEquals(2, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "SOCIAL".equals(insight.getCategory())
						&& "LOW_ENERGY".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "MENTAL".equals(insight.getCategory())
						&& "MODERATE_ENERGY".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "EMOTIONAL".equals(insight.getCategory())
						&& "LOW_ENERGY".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "REPEATED_DRAINING_INTERACTIONS".equals(insight.getTrigger())
						|| "POSITIVE_MOOD_PATTERN".equals(insight.getTrigger())
						|| "REPEATED_NEGATIVE_MENTAL_EFFECT"
								.equals(insight.getTrigger())));

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldHandleExactEnergyBoundariesCorrectly() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(20.0);
		when(battery.getMentalEnergy()).thenReturn(50.0);
		when(battery.getEmotionalEnergy()).thenReturn(51.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertEquals(2, response.getTotalInsights());
		assertEquals(1, response.getHighPriorityCount());
		assertEquals(1, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "SOCIAL".equals(insight.getCategory())
						&& "LOW_ENERGY".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.anyMatch(insight -> "MENTAL".equals(insight.getCategory())
						&& "MODERATE_ENERGY".equals(insight.getTrigger())));

		assertTrue(response.getInsights().stream()
				.noneMatch(insight -> "EMOTIONAL".equals(insight.getCategory())));

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

	@Test
	void shouldGenerateHighPriorityInsightsWhenAllEnergiesAreZero() {

		InteractionRepository repository = mock(InteractionRepository.class);
		Battery battery = mock(Battery.class);
		User user = mock(User.class);

		when(user.getId()).thenReturn(1L);
		when(battery.getUser()).thenReturn(user);

		when(battery.getSocialEnergy()).thenReturn(0.0);
		when(battery.getMentalEnergy()).thenReturn(0.0);
		when(battery.getEmotionalEnergy()).thenReturn(0.0);

		when(repository.findTop10ByUser_IdOrderByOccurredAtDesc(1L))
				.thenReturn(Collections.emptyList());

		BatteryRecommendationService service = new BatteryRecommendationService(repository);

		BatteryRecommendationResponse response = service.generateRecommendations(battery);

		assertNotNull(response);

		assertEquals(3, response.getTotalInsights());
		assertEquals(3, response.getHighPriorityCount());
		assertEquals(0, response.getMediumPriorityCount());
		assertEquals("HIGH", response.getMostImportantPriority());

		assertTrue(response.getInsights().stream()
				.allMatch(insight -> "LOW_ENERGY".equals(insight.getTrigger())
						&& "HIGH".equals(insight.getPriority())));

		assertEquals("NEEDS_RECOVERY", response.getOverallStatus());

		verify(repository, times(1))
				.findTop10ByUser_IdOrderByOccurredAtDesc(1L);
	}

}
