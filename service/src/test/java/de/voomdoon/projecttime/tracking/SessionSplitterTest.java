package de.voomdoon.projecttime.tracking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link SessionSplitter}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class SessionSplitterTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_withinOneHour_date() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T10:00:00Z", "2024-03-01T10:25:00Z");

		assertThat(actuals).extracting(ProjectDay::getDate).containsExactly(LocalDate.of(2024, 3, 1));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_withinOneHour_hours() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T10:00:00Z", "2024-03-01T10:25:00Z");

		assertThat(actuals).extracting(ProjectDay::getHours).containsExactly(hours(10, 1500));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_acrossHours() throws Exception {
		logTestStart();

		int[] expected = new int[24];
		expected[10] = 600;
		expected[11] = 3600;
		expected[12] = 600;

		List<ProjectDay> actuals = split("2024-03-01T10:50:00Z", "2024-03-01T12:10:00Z");

		assertThat(actuals).singleElement().satisfies(day -> assertThat(day.getHours()).isEqualTo(expected));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_acrossMidnight_dates() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T23:50:00Z", "2024-03-02T00:10:00Z");

		assertThat(actuals).extracting(ProjectDay::getDate).containsExactly(LocalDate.of(2024, 3, 1),
				LocalDate.of(2024, 3, 2));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_acrossMidnight_hours() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T23:50:00Z", "2024-03-02T00:10:00Z");

		assertThat(actuals).extracting(ProjectDay::getHours).containsExactly(hours(23, 600), hours(0, 600));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_endingAtMidnight_noEmptyDay() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T23:00:00Z", "2024-03-02T00:00:00Z");

		assertThat(actuals).hasSize(1);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_fractionsOfSecondsAreCut() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T10:00:00.900Z", "2024-03-01T10:00:02.100Z");

		assertThat(actuals).singleElement().satisfies(day -> assertThat(day.getHours()).isEqualTo(hours(10, 2)));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_empty_whenLessThanASecond() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T10:00:00.100Z", "2024-03-01T10:00:00.900Z");

		assertThat(actuals).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testSplit_empty_whenEndIsBeforeStart() throws Exception {
		logTestStart();

		List<ProjectDay> actuals = split("2024-03-01T10:00:00Z", "2024-03-01T09:00:00Z");

		assertThat(actuals).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	private int[] hours(int hour, int seconds) {
		int[] result = new int[24];
		result[hour] = seconds;

		return result;
	}

	/**
	 * @since 0.1.0
	 */
	private List<ProjectDay> split(String start, String end) {
		return SessionSplitter.split(Instant.parse(start), Instant.parse(end));
	}
}
