package de.voomdoon.projecttime.tracking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.voomdoon.projecttime.model.GroupName;
import de.voomdoon.projecttime.model.Project;
import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link ProjectTimeTracker}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimeTrackerTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	private final TestClock clock = new TestClock("2024-03-01T10:00:00Z");

	/**
	 * @since 0.1.0
	 */
	private final ProjectGroup first = new ProjectGroup(new GroupName("first"));

	/**
	 * @since 0.1.0
	 */
	private final ProjectGroup second = new ProjectGroup(new GroupName("second"));

	/**
	 * @since 0.1.0
	 */
	private ProjectTimeTracker tracker;

	/**
	 * @since 0.1.0
	 */
	@BeforeEach
	void setUp() {
		Project project = new Project("test-project");
		project.addGroup(first);
		project.addGroup(second);
		tracker = new ProjectTimeTracker(project, clock);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetActiveGroup_empty_initially() throws Exception {
		logTestStart();

		Optional<ProjectGroup> actual = tracker.getActiveGroup();

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetSessionDuration() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(90));

		Duration actual = tracker.getSessionDuration();

		assertThat(actual).isEqualTo(Duration.ofSeconds(90));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetSessionDuration_zero_whenNothingIsRunning() throws Exception {
		logTestStart();

		Duration actual = tracker.getSessionDuration();

		assertThat(actual).isZero();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup() throws Exception {
		logTestStart();

		tracker.startGroup(first);

		Optional<ProjectGroup> actual = tracker.getActiveGroup();

		assertThat(actual).containsSame(first);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_returnsNothing_whenNothingWasRunning() throws Exception {
		logTestStart();

		Optional<StoppedGroup> actual = tracker.startGroup(first);

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_alreadyActive_keepsSession() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		tracker.startGroup(first);

		Duration actual = tracker.getSessionDuration();
		assertThat(actual).isEqualTo(Duration.ofSeconds(60));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_alreadyActive_returnsNothing() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		Optional<StoppedGroup> actual = tracker.startGroup(first);

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_error_IllegalArgumentException_foreignGroupWithSameName() throws Exception {
		logTestStart();

		ProjectGroup foreign = new ProjectGroup(new GroupName("first"));

		ThrowingCallable action = () -> tracker.startGroup(foreign);

		assertThatThrownBy(action).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("first");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_switch_returnsPreviousGroup() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		Optional<StoppedGroup> actual = tracker.startGroup(second);

		assertThat(actual).contains(new StoppedGroup(first));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_switch_booksPreviousGroup() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		tracker.startGroup(second);

		assertThat(first.getDays()).extracting(ProjectDay::getHours).containsExactly(hours(10, 60));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_switch_activatesNewGroup() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		tracker.startGroup(second);

		Optional<ProjectGroup> actual = tracker.getActiveGroup();
		assertThat(actual).containsSame(second);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_returnsStoppedGroup() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		Optional<StoppedGroup> actual = tracker.stopActiveGroup();

		assertThat(actual).contains(new StoppedGroup(first));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_booksTime() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		tracker.stopActiveGroup();

		assertThat(first.getDays()).extracting(ProjectDay::getHours).containsExactly(hours(10, 60));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_nothingIsActiveAfterwards() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));

		tracker.stopActiveGroup();

		Optional<ProjectGroup> actual = tracker.getActiveGroup();
		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_empty_whenNothingIsRunning() throws Exception {
		logTestStart();

		Optional<StoppedGroup> actual = tracker.stopActiveGroup();

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_twoSessionsInSameHourAreSummed() throws Exception {
		logTestStart();

		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(60));
		tracker.stopActiveGroup();
		tracker.startGroup(first);
		clock.advance(Duration.ofSeconds(30));

		tracker.stopActiveGroup();

		assertThat(first.getDays()).extracting(ProjectDay::getHours).containsExactly(hours(10, 90));
	}

	/**
	 * @since 0.1.0
	 */
	private int[] hours(int hour, int seconds) {
		int[] result = new int[24];
		result[hour] = seconds;

		return result;
	}
}
