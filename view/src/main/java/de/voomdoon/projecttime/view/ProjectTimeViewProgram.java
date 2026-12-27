package de.voomdoon.projecttime.view;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import de.voomdoon.projecttime.service.ProjectTimeService;
import de.voomdoon.util.cli.Program;

/**
 * {@link Program} that opens the {@link ProjectTimeFrame} for the project in the directory given as argument.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectTimeViewProgram extends Program {

	/**
	 * @param args
	 *            the project directory
	 * @since 0.1.0
	 */
	public static void main(String[] args) {
		Program.run(args);
	}

	/**
	 * @param arguments
	 *            arguments of the program
	 * @return the project directory, empty if there is not exactly one argument
	 * @throws java.nio.file.InvalidPathException
	 *             if the argument is not a path
	 * @since 0.1.0
	 */
	static Optional<Path> toDirectory(List<String> arguments) {
		return arguments.size() == 1 ? Optional.of(Path.of(arguments.get(0))) : Optional.empty();
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	protected void run() {
		List<String> arguments = getArguments().pollAllArgs();

		SwingUtilities.invokeLater(() -> open(arguments));
	}

	/**
	 * Opens the window, or shows why that is not possible.
	 * 
	 * @param arguments
	 *            arguments of the program
	 * @since 0.1.0
	 */
	private void open(List<String> arguments) {
		try {
			Optional<Path> directory = toDirectory(arguments);

			if (directory.isEmpty()) {
				showError("Usage: <project directory>");
				return;
			}

			ProjectTimeService service = new ProjectTimeService(directory.get(), Clock.systemUTC());
			new ProjectTimeFrame(new ProjectTimePresenter(service)).setVisible(true);
		} catch (IOException | RuntimeException e) {
			logger.error("startup failed", e);
			showError("Startup failed: " + e.getMessage());
		}
	}

	/**
	 * @param message
	 *            text of the dialog
	 * @since 0.1.0
	 */
	private void showError(String message) {
		JOptionPane.showMessageDialog(null, message, "ProjectTime", JOptionPane.ERROR_MESSAGE);
	}
}
