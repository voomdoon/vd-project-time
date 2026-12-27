package de.voomdoon.projecttime.view;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.voomdoon.projecttime.adapter.file.ProjectGroupWriter;
import de.voomdoon.projecttime.model.GroupName;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.projecttime.service.ProjectTimeService;
import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link ProjectTimePresenter}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimePresenterTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	@TempDir
	Path directory;

	/**
	 * @since 0.1.0
	 */
	private ProjectTimePresenter presenter;

	/**
	 * @since 0.1.0
	 */
	@BeforeEach
	void setUp() throws IOException {
		new ProjectGroupWriter().write(new ProjectGroup(new GroupName("a")), directory);
		new ProjectGroupWriter().write(new ProjectGroup(new GroupName("b")), directory);
		presenter = new ProjectTimePresenter(new ProjectTimeService(directory, Clock.systemUTC()));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetRows() throws Exception {
		logTestStart();

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();

		assertThat(actuals).extracting(ProjectTimePresenter.Row::name,
				ProjectTimePresenter.Row::running).containsExactly(tuple("a", false), tuple("b", false));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testGetTitle() throws Exception {
		logTestStart();

		String actual = presenter.getTitle();

		assertThat(actual).isEqualTo(directory.getFileName() + " - ProjectTime");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToggle_startsTheGroup() throws Exception {
		logTestStart();

		ProjectGroup group = presenter.getRows().get(1).group();

		presenter.toggle(group);

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();
		assertThat(actuals).extracting(ProjectTimePresenter.Row::running).containsExactly(false, true);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToggle_startedGroup_offersStop() throws Exception {
		logTestStart();

		ProjectGroup group = presenter.getRows().get(1).group();

		presenter.toggle(group);

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();
		assertThat(actuals).extracting(ProjectTimePresenter.Row::buttonText).containsExactly("Start", "Stop");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToggle_runningGroup_stops() throws Exception {
		logTestStart();

		ProjectGroup group = presenter.getRows().get(0).group();
		presenter.toggle(group);

		presenter.toggle(group);

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();
		assertThat(actuals).extracting(ProjectTimePresenter.Row::running).containsExactly(false, false);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToggle_runningGroup_saves() throws Exception {
		logTestStart();

		ProjectGroup group = presenter.getRows().get(0).group();
		presenter.toggle(group);
		Path file = directory.resolve("a.group.vdpt");
		Files.delete(file);

		presenter.toggle(group);

		assertThat(file).exists();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testClose_stopsTheRunningGroup() throws Exception {
		logTestStart();

		ProjectGroup first = presenter.getRows().get(0).group();
		presenter.toggle(first);

		presenter.close();

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();
		assertThat(actuals).extracting(ProjectTimePresenter.Row::running).containsExactly(false, false);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToggle_otherGroupRunning_switches() throws Exception {
		logTestStart();

		ProjectGroup first = presenter.getRows().get(0).group();
		ProjectGroup second = presenter.getRows().get(1).group();
		presenter.toggle(first);

		presenter.toggle(second);

		List<ProjectTimePresenter.Row> actuals = presenter.getRows();
		assertThat(actuals).extracting(ProjectTimePresenter.Row::running).containsExactly(false, true);
	}
}
