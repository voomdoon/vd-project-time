package de.voomdoon.projecttime.adapter.file;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import de.voomdoon.projecttime.model.Project;
import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * Reader for {@link Project}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class ProjectReader {

	/**
	 * @since 0.1.0
	 */
	private final ProjectGroupReader groupReader = new ProjectGroupReader();

	/**
	 * DOCME add JavaDoc for method read
	 * 
	 * @param directory
	 * @return
	 * @throws IOException
	 * @since 0.1.0
	 */
	public Project read(Path directory) throws IOException {
		Project result = new Project(getName(directory));

		readGroups(directory, result);

		return result;
	}

	/**
	 * DOCME add JavaDoc for method getName
	 * 
	 * @param directory
	 * @return
	 * @since 0.1.0
	 */
	private String getName(Path directory) {
		return directory.getFileName().toString();
	}

	/**
	 * DOCME add JavaDoc for method readGroups
	 * 
	 * @param directory
	 * @param result
	 * @throws IOException
	 * @since 0.1.0
	 */
	private void readGroups(Path directory, Project result) throws IOException {
		for (File file : directory.toFile().listFiles()) {
			// dot files are not groups, e.g. the "._" copies created by macOS
			if (file.getName().endsWith(".group.vdpt") && !file.getName().startsWith(".")) {
				ProjectGroup group = groupReader.read(file.toPath());
				result.addGroup(group);
			}
		}
	}
}
