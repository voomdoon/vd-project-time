package de.voomdoon.projecttime.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.voomdoon.projecttime.adapter.file.ProjectGroupWriter;
import de.voomdoon.projecttime.model.GroupName;
import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.projecttime.tracking.TestClock;
import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link ProjectTimeService}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimeServiceTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	private final TestClock clock = new TestClock("2024-03-01T10:00:00Z");

	/**
	 * @since 0.1.0
	 */
	@TempDir
	Path directory;

	/**
	 * @since 0.1.0
	 */
	private ProjectTimeService service;

	/**
	 * @since 0.1.0
	 */
	@BeforeEach
	void setUp() throws IOException {
		new ProjectGroupWriter().write(new ProjectGroup(new GroupName("b")), directory);
		new ProjectGroupWriter().write(new ProjectGroup(new GroupName("A")), directory);
		service = new ProjectTimeService(directory, clock);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testClose_savesTheRunningGroup() throws Exception {
		logTestStart();

		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));

		service.close();

		List<ProjectDay> actuals = reload().getGroups().get(0).getDays();
		assertThat(actuals).extracting(ProjectDay::getHours).containsExactly(hours(10, 60));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testConstructor_error_IOException_notADirectory() throws Exception {
		logTestStart();

		Path missing = directory.resolve("missing");

		ThrowingCallable action = () -> new ProjectTimeService(missing, clock);

		assertThatThrownBy(action).isInstanceOf(IOException.class)
				.hasMessageContaining("missing");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetGroups_sortedIgnoringCase() throws Exception {
		logTestStart();

		List<ProjectGroup> actuals = service.getGroups();

		assertThat(actuals).extracting(g -> g.getName().value()).containsExactly("A", "b");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetProjectName() throws Exception {
		logTestStart();

		String actual = service.getProjectName();

		assertThat(actual).isEqualTo(directory.getFileName().toString());
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStartGroup_switch_savesThePreviousGroup() throws Exception {
		logTestStart();

		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));

		service.startGroup(group("b"));

		assertThat(Files.readString(file("A"))).contains("2024-03-01");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_nothingRunning_writesNothing() throws Exception {
		logTestStart();

		Files.delete(file("A"));

		service.stopActiveGroup();

		assertThat(file("A")).doesNotExist();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_error_IOException_whenSavingFails() throws Exception {
		logTestStart();

		Files.delete(file("A"));
		Path blocker = Files.createDirectories(file("A").resolve("blocker"));
		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));

		ThrowingCallable action = () -> service.stopActiveGroup();

		assertThatThrownBy(action).isInstanceOf(IOException.class);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_error_IOException_nextSaveRetries() throws Exception {
		logTestStart();

		Files.delete(file("A"));
		Path blocker = Files.createDirectories(file("A").resolve("blocker"));
		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));
		catchThrowable(() -> service.stopActiveGroup());
		Files.delete(blocker);
		Files.delete(file("A"));

		service.stopActiveGroup();

		assertThat(Files.readString(file("A"))).contains("2024-03-01");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_error_IOException_whenAnotherGroupIsSaved() throws Exception {
		logTestStart();

		Files.delete(file("A"));
		Files.createDirectories(file("A").resolve("blocker"));
		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));
		catchThrowable(() -> service.startGroup(group("b")));
		clock.advance(Duration.ofSeconds(60));

		ThrowingCallable action = () -> service.stopActiveGroup();

		assertThatThrownBy(action).isInstanceOf(IOException.class);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_error_IOException_otherGroupsAreStillSaved() throws Exception {
		logTestStart();

		Files.delete(file("A"));
		Files.createDirectories(file("A").resolve("blocker"));
		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));
		catchThrowable(() -> service.startGroup(group("b")));
		clock.advance(Duration.ofSeconds(60));

		catchThrowable(() -> service.stopActiveGroup());

		assertThat(Files.readString(file("b"))).contains("2024-03-01");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetActiveGroup() throws Exception {
		logTestStart();

		service.startGroup(group("A"));

		Optional<ProjectGroup> actual = service.getActiveGroup();

		assertThat(actual).contains(group("A"));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetSessionDuration() throws Exception {
		logTestStart();

		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(5));

		Duration actual = service.getSessionDuration();

		assertThat(actual).isEqualTo(Duration.ofSeconds(5));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetGroups_sortedByName_notByFileListing() throws Exception {
		logTestStart();

		new ProjectGroupWriter().write(new ProjectGroup(new GroupName("_c")), directory);
		ProjectTimeService reloaded = reload();

		List<ProjectGroup> actuals = reloaded.getGroups();

		assertThat(actuals).extracting(g -> g.getName().value()).containsExactly("_c", "A", "b");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testStopActiveGroup_error_IOException_keepsFurtherErrors() throws Exception {
		logTestStart();

		Files.delete(file("A"));
		Files.createDirectories(file("A").resolve("blocker"));
		Files.delete(file("b"));
		Files.createDirectories(file("b").resolve("blocker"));
		service.startGroup(group("A"));
		clock.advance(Duration.ofSeconds(60));
		catchThrowable(() -> service.startGroup(group("b")));
		clock.advance(Duration.ofSeconds(60));

		Throwable actual = catchThrowable(() -> service.stopActiveGroup());

		assertThat(actual.getSuppressed()).hasSize(1);
	}

	/**
	 * @since 0.1.0
	 */
	private Path file(String name) {
		return directory.resolve(name + ".group.vdpt");
	}

	/**
	 * @since 0.1.0
	 */
	private ProjectGroup group(String name) {
		return service.getGroups().stream().filter(g -> g.getName().value().equals(name)).findFirst().orElseThrow();
	}

	/**
	 * @param hour
	 *            hour of the day
	 * @param seconds
	 *            seconds booked in that hour
	 * @return the hours of a day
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
	private ProjectTimeService reload() throws IOException {
		return new ProjectTimeService(directory, clock);
	}
}
