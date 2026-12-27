package de.voomdoon.projecttime.view;

import java.io.IOException;
import java.util.List;

import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.projecttime.service.ProjectTimeService;

/**
 * Prepares the data of a {@link ProjectTimeService} for display and handles the actions of the user.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimePresenter {

	/**
	 * Display data of a {@link ProjectGroup}.
	 * 
	 * @param group
	 *            the {@link ProjectGroup}
	 * @param running
	 *            whether it is running
	 *
	 * @since 0.1.0
	 */
	record Row(ProjectGroup group, boolean running) {

		/**
		 * @return the name of the {@link ProjectGroup}
		 * @since 0.1.0
		 */
		String name() {
			return group.getName().value();
		}

		/**
		 * @return the text of the toggle button
		 * @since 0.1.0
		 */
		String buttonText() {
			return running ? "Stop" : "Start";
		}
	}

	/**
	 * @since 0.1.0
	 */
	private final ProjectTimeService service;

	/**
	 * @param service
	 *            the {@link ProjectTimeService} to display
	 * @since 0.1.0
	 */
	ProjectTimePresenter(ProjectTimeService service) {
		this.service = service;
	}

	/**
	 * Stops and saves the running group.
	 * 
	 * @throws IOException
	 *             if saving fails
	 * @since 0.1.0
	 */
	void close() throws IOException {
		service.close();
	}

	/**
	 * @return one {@link Row} per {@link ProjectGroup}
	 * @since 0.1.0
	 */
	List<Row> getRows() {
		ProjectGroup active = service.getActiveGroup().orElse(null);

		return service.getGroups().stream().map(group -> new Row(group, group == active)).toList();
	}

	/**
	 * @return the window title
	 * @since 0.1.0
	 */
	String getTitle() {
		return service.getProjectName() + " - ProjectTime";
	}

	/**
	 * Stops the group if it is running and starts it otherwise.
	 * 
	 * @param group
	 *            {@link ProjectGroup} to start or stop
	 * @throws IOException
	 *             if saving fails
	 * @since 0.1.0
	 */
	void toggle(ProjectGroup group) throws IOException {
		if (service.getActiveGroup().filter(active -> active == group).isPresent()) {
			service.stopActiveGroup();
		} else {
			service.startGroup(group);
		}
	}
}
