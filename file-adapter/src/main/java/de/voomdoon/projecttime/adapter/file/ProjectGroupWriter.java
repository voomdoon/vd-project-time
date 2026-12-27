package de.voomdoon.projecttime.adapter.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import de.voomdoon.logging.LogManager;
import de.voomdoon.logging.Logger;
import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * Writer for {@link ProjectGroup}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectGroupWriter {

	/**
	 * Headline of a group file. It states that dates and hours are UTC.
	 * 
	 * @since 0.1.0
	 */
	static final String HEADLINE = "date (UTC)\t0\t1\t2\t3\t4\t5\t6\t7\t8\t9\t10\t11\t12\t13\t14\t15\t16\t17\t18\t19\t20\t21\t22\t23";

	/**
	 * @since 0.1.0
	 */
	private final Logger logger = LogManager.getLogger(getClass());

	/**
	 * DOCME add JavaDoc for method write
	 * 
	 * @param group
	 * @param directory
	 * @return
	 * @throws IOException
	 * @since 0.1.0
	 */
	public Path write(ProjectGroup group, Path directory) throws IOException {
		Path file = getFile(group, directory);
		logger.trace("writing to " + file);
		replace(file, getContent(group));

		return file;
	}

	/**
	 * DOCME add JavaDoc for method getContent
	 * 
	 * @param group
	 * @return
	 * @since 0.1.0
	 */
	private String getContent(ProjectGroup group) {
		StringBuilder sb = new StringBuilder();
		sb.append(HEADLINE);

		for (ProjectDay day : group.getDays()) {
			sb.append("\n");
			sb.append(day.getDate());

			for (int hour : day.getHours()) {
				sb.append("\t");
				sb.append(hour);
			}
		}

		return sb.toString();
	}

	/**
	 * DOCME add JavaDoc for method getFile
	 * 
	 * @param group
	 * @param directory
	 * @return
	 * @since 0.1.0
	 */
	private Path getFile(ProjectGroup group, Path directory) {
		return Path.of(directory.toString(), group.getName().value() + ".group.vdpt");
	}

	/**
	 * Writes to a temporary file first, so that a crash while writing does not destroy the existing file.
	 * 
	 * @param file
	 *            file to replace
	 * @param content
	 *            new content
	 * @throws IOException
	 *             if the file cannot be written or moved
	 * @since 0.1.0
	 */
	private void replace(Path file, String content) throws IOException {
		Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "group", ".tmp");

		try {
			Files.writeString(temporary, content);
			Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(temporary);
		}
	}
}
