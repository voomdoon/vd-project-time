package de.voomdoon.projecttime.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import de.voomdoon.projecttime.adapter.file.ProjectGroupWriter;
import de.voomdoon.projecttime.adapter.file.ProjectReader;
import de.voomdoon.projecttime.model.Project;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.projecttime.tracking.ProjectTimeTracker;
import de.voomdoon.projecttime.tracking.StoppedGroup;

/**
 * Tracks the time of the {@link Project} in a directory and saves it. Not thread safe.
 * <p>
 * A group that could not be saved keeps its time in memory and is saved again by the next call that saves.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectTimeService implements AutoCloseable {

	/**
	 * @since 0.1.0
	 */
	private final Clock clock;

	/**
	 * @since 0.1.0
	 */
	private final Path directory;

	/**
	 * @since 0.1.0
	 */
	private final Project project;

	/**
	 * @since 0.1.0
	 */
	private final ProjectTimeTracker tracker;

	/**
	 * @since 0.1.0
	 */
	private final Set<ProjectGroup> unsaved = new LinkedHashSet<>();

	/**
	 * @since 0.1.0
	 */
	private final ProjectGroupWriter writer = new ProjectGroupWriter();

	/**
	 * @param directory
	 *            directory of the group files
	 * @param clock
	 *            source of the current time
	 * @throws IOException
	 *             if the directory cannot be read
	 * @since 0.1.0
	 */
	public ProjectTimeService(Path directory, Clock clock) throws IOException {
		this.directory = directory.toAbsolutePath().normalize();
		this.clock = clock;

		if (!Files.isDirectory(this.directory)) {
			throw new IOException("Not a directory: " + this.directory);
		}

		project = new ProjectReader().read(this.directory);
		tracker = new ProjectTimeTracker(project, clock);
	}

	/**
	 * Stops and saves the running group.
	 * 
	 * @throws IOException
	 *             if saving fails
	 * @since 0.1.0
	 */
	@Override
	public void close() throws IOException {
		stopActiveGroup();
	}

	/**
	 * @return the running {@link ProjectGroup}
	 * @since 0.1.0
	 */
	public Optional<ProjectGroup> getActiveGroup() {
		return tracker.getActiveGroup();
	}

	/**
	 * @return the {@link ProjectGroup}s, sorted by name ignoring case
	 * @since 0.1.0
	 */
	public List<ProjectGroup> getGroups() {
		return project.getGroups().stream()
				.sorted(Comparator.comparing(g -> g.getName().value(), String.CASE_INSENSITIVE_ORDER)).toList();
	}

	/**
	 * @return the name of the {@link Project}
	 * @since 0.1.0
	 */
	public String getProjectName() {
		return project.getName();
	}

	/**
	 * @return the duration of the running session, zero if nothing is running
	 * @since 0.1.0
	 */
	public Duration getSessionDuration() {
		return tracker.getSessionDuration();
	}

	/**
	 * Starts a group, a running other group is stopped and saved.
	 * 
	 * @param group
	 *            a group of the project
	 * @throws IOException
	 *             if saving fails, the group is started nevertheless
	 * @since 0.1.0
	 */
	public void startGroup(ProjectGroup group) throws IOException {
		Optional<StoppedGroup> stopped = tracker.startGroup(group);

		save(stopped);
	}

	/**
	 * Stops and saves the running group.
	 * 
	 * @throws IOException
	 *             if saving fails
	 * @since 0.1.0
	 */
	public void stopActiveGroup() throws IOException {
		Optional<StoppedGroup> stopped = tracker.stopActiveGroup();

		save(stopped);
	}

	/**
	 * Saves the {@link StoppedGroup} and all groups that could not be saved before.
	 * 
	 * @param stopped
	 *            the group that was just stopped, if any
	 * @throws IOException
	 *             the first failure, further ones are suppressed
	 * @since 0.1.0
	 */
	private void save(Optional<StoppedGroup> stopped) throws IOException {
		stopped.ifPresent(s -> unsaved.add(s.group()));

		IOException failure = null;

		for (ProjectGroup group : List.copyOf(unsaved)) {
			try {
				writer.write(group, directory);
				unsaved.remove(group);
			} catch (IOException e) {
				if (failure == null) {
					failure = e;
				} else {
					failure.addSuppressed(e);
				}
			}
		}

		if (failure != null) {
			throw failure;
		}
	}
}
