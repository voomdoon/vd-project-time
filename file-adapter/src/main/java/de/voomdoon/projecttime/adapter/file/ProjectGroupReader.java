package de.voomdoon.projecttime.adapter.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Queue;

import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * Reader for {@link ProjectGroup}. Dates and hours in a group file are UTC.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectGroupReader {

	/**
	 * DOCME add JavaDoc for method read
	 * 
	 * @param file
	 * @return
	 * @throws IOException
	 * @since 0.1.0
	 */
	public ProjectGroup read(Path file) throws IOException {
		ProjectGroup result = new ProjectGroup(getName(file));

		readDays(file, result);

		return result;
	}

	/**
	 * DOCME add JavaDoc for method getName
	 * 
	 * @param file
	 * @return
	 * @since 0.1.0
	 */
	private String getName(Path file) {
		String name = file.getName(file.getNameCount() - 1).toFile().getName();

		return name.substring(0, name.indexOf(".group.vdpt"));
	}

	/**
	 * DOCME add JavaDoc for method parseDay
	 * 
	 * @param line
	 * @return
	 * @since 0.1.0
	 */
	private ProjectDay parseDay(String line) {
		String[] split = line.split("\t");

		ProjectDay result = new ProjectDay(LocalDate.parse(split[0]));

		int[] hours = new int[24];

		for (int i = 0; i < hours.length; i++) {
			hours[i] = Integer.parseInt(split[i + 1]);
		}

		result.addHours(hours);

		return result;
	}

	/**
	 * DOCME add JavaDoc for method readDays
	 * 
	 * @param file
	 * @param group
	 * @throws IOException
	 * @since 0.1.0
	 */
	private void readDays(Path file, ProjectGroup group) throws IOException {
		Queue<String> lines = new LinkedList<>(Files.readAllLines(file));

		validateHeadline(lines.poll(), file);

		while (!lines.isEmpty()) {
			group.addDay(parseDay(lines.poll()));
		}
	}

	/**
	 * Rejects files that do not state UTC, as their hours would be misinterpreted.
	 * 
	 * @param headline
	 * @param file
	 * @throws IOException
	 * @since 0.1.0
	 */
	private void validateHeadline(String headline, Path file) throws IOException {
		if (!ProjectGroupWriter.HEADLINE.equals(headline)) {
			throw new IOException("Unexpected headline in file (expected UTC format): " + file);
		}
	}
}
