package de.voomdoon.projecttime.tracking;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

import de.voomdoon.projecttime.model.Project;
import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * Tracks which group of a {@link Project} is running and books its time when it is stopped. Not thread safe.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectTimeTracker {

	/**
	 * The running session.
	 * 
	 * @param group
	 *            the running {@link ProjectGroup}
	 * @param start
	 *            when it was started
	 *
	 * @since 0.1.0
	 */
	private record Session(ProjectGroup group, Instant start) {
	}

	/**
	 * @since 0.1.0
	 */
	private final Clock clock;

	/**
	 * @since 0.1.0
	 */
	private final Project project;

	/**
	 * {@code null} if nothing is running.
	 * 
	 * @since 0.1.0
	 */
	private Session session;

	/**
	 * @param project
	 *            the {@link Project} whose groups can be tracked
	 * @param clock
	 *            source of the current time
	 * @since 0.1.0
	 */
	public ProjectTimeTracker(Project project, Clock clock) {
		this.project = Objects.requireNonNull(project, "project");
		this.clock = Objects.requireNonNull(clock, "clock");
	}

	/**
	 * @return the running {@link ProjectGroup}
	 * @since 0.1.0
	 */
	public Optional<ProjectGroup> getActiveGroup() {
		return Optional.ofNullable(session).map(Session::group);
	}

	/**
	 * @return the duration of the running session in whole seconds, zero if nothing is running
	 * @since 0.1.0
	 */
	public Duration getSessionDuration() {
		if (session == null) {
			return Duration.ZERO;
		}

		Duration result = Duration.between(session.start().truncatedTo(ChronoUnit.SECONDS),
				clock.instant().truncatedTo(ChronoUnit.SECONDS));

		return result.isNegative() ? Duration.ZERO : result;
	}

	/**
	 * Starts a group. A running other group is stopped at the same instant. Starting the running group keeps its
	 * session.
	 * 
	 * @param group
	 *            a group of the project
	 * @return the {@link StoppedGroup}, not the started one
	 * @throws IllegalArgumentException
	 *             if the group is not part of the project
	 * @since 0.1.0
	 */
	public Optional<StoppedGroup> startGroup(ProjectGroup group) {
		if (project.getGroups().stream().noneMatch(g -> g == group)) {
			throw new IllegalArgumentException("Group is not part of the project: " + group.getName());
		}

		if (session != null && session.group() == group) {
			return Optional.empty();
		}

		Instant now = clock.instant();
		Optional<StoppedGroup> stopped = stop(now);
		session = new Session(group, now);

		return stopped;
	}

	/**
	 * @return the {@link StoppedGroup}, empty if nothing was running
	 * @since 0.1.0
	 */
	public Optional<StoppedGroup> stopActiveGroup() {
		return stop(clock.instant());
	}

	/**
	 * @param end
	 *            end of the session
	 * @return the {@link StoppedGroup}, empty if nothing was running
	 * @since 0.1.0
	 */
	private Optional<StoppedGroup> stop(Instant end) {
		if (session == null) {
			return Optional.empty();
		}

		ProjectGroup group = session.group();
		SessionSplitter.split(session.start(), end).forEach(group::addDay);
		session = null;

		return Optional.of(new StoppedGroup(group));
	}
}
