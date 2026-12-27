package de.voomdoon.projecttime.adapter.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import de.voomdoon.projecttime.model.GroupName;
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
		ProjectGroup result = new ProjectGroup(readGroupName(file));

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

		return name.substring(0, name.length() - ".group.vdpt".length());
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
		List<String> lines = Files.readAllLines(file);

		validateHeadline(lines.isEmpty() ? null : lines.get(0), file);

		for (int i = 1; i < lines.size(); i++) {
			if (!lines.get(i).isBlank()) {
				readDay(lines.get(i), group, "line " + (i + 1) + " of " + file);
			}
		}
	}

	/**
	 * @param line
	 *            line of a day
	 * @param group
	 *            {@link ProjectGroup} to add the day to
	 * @param location
	 *            line number and file, for the error message
	 * @throws IOException
	 *             if the line cannot be parsed
	 * @since 0.1.0
	 */
	private void readDay(String line, ProjectGroup group, String location) throws IOException {
		try {
			group.addDay(parseDay(line));
		} catch (RuntimeException e) {
			throw new IOException("Invalid " + location, e);
		}
	}

	/**
	 * Rejects files that do not state UTC, as their hours would be misinterpreted.
	 * 
	 * @param headline
	 *            first line, {@code null} if the file is empty
	 * @param file
	 *            the group file, for the error message
	 * @throws IOException
	 *             if the headline does not match {@link ProjectGroupWriter#HEADLINE}
	 * @since 0.1.0
	 */
	private void validateHeadline(String headline, Path file) throws IOException {
		if (headline == null || !ProjectGroupWriter.HEADLINE.equals(headline.replace("\uFEFF", ""))) {
			throw new IOException("Unexpected headline in file: " + file + " (expected: " + ProjectGroupWriter.HEADLINE + ")");
		}
	}

	/**
	 * @param file
	 *            the group file
	 * @return the {@link GroupName} given by the file name
	 * @throws IOException
	 *             if the file name is not a valid group name
	 * @since 0.1.0
	 */
	private GroupName readGroupName(Path file) throws IOException {
		try {
			return new GroupName(getName(file));
		} catch (IllegalArgumentException e) {
			throw new IOException("Invalid group file name: " + file, e);
		}
	}
}
