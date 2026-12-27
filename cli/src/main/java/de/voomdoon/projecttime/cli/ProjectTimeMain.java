package de.voomdoon.projecttime.cli;

import de.voomdoon.projecttime.view.ProjectTimeViewProgram;

/**
 * Entry point of the ProjectTime JAR. Delegates to the GUI.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectTimeMain {

	/**
	 * @param args
	 *            arguments of the {@link ProjectTimeViewProgram}
	 * @since 0.1.0
	 */
	public static void main(String[] args) {
		ProjectTimeViewProgram.main(args);
	}
}
