package de.voomdoon.projecttime.adapter.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assumptions.assumeThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import de.voomdoon.projecttime.model.GroupName;
import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.testing.file.TempFileExtension;
import de.voomdoon.testing.file.TempOutputDirectory;
import de.voomdoon.testing.file.WithTempOutputDirectories;
import de.voomdoon.testing.tests.TestBase;

/**
 * DOCME add JavaDoc for
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
@ExtendWith(TempFileExtension.class)
@WithTempOutputDirectories(create = true)
class ProjectGroupWriterTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	private static final LocalDate ANY_DATE = LocalDate.of(2024, 3, 1);

	/**
	 * @since 0.1.0
	 */
	private static final GroupName ANY_NAME = new GroupName("test-group");

	/**
	 * @since 0.1.0
	 */
	private final ProjectGroupWriter writer = new ProjectGroupWriter();

	/**
	 * DOCME add JavaDoc for method testWrite
	 * 
	 * @since 0.1.0
	 */
	@Test
	void testWrite_createsCorrectFile(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(ANY_NAME);
		group.addDay(constructDay1());

		Path file = new ProjectGroupWriter().write(group, output);

		assertThat(file).isRegularFile();
	}

	/**
	 * DOCME add JavaDoc for method testWrite
	 * 
	 * @since 0.1.0
	 */
	@Test
	void testWrite_producesCorrectContent(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(ANY_NAME);
		group.addDay(constructDay1());

		Path file = writer.write(group, output);

		assumeThat(file).isRegularFile();

		List<String> actuals = Files.readAllLines(file, StandardCharsets.UTF_8);

		assertThat(actuals).containsExactly(
				"date (UTC)\t0\t1\t2\t3\t4\t5\t6\t7\t8\t9\t10\t11\t12\t13\t14\t15\t16\t17\t18\t19\t20\t21\t22\t23",
				"2024-03-01\t1\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0\t0");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_error_IOException_whenTargetCannotBeReplaced(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		Files.createDirectories(output.resolve("test-group.group.vdpt").resolve("content"));
		ProjectGroup group = new ProjectGroup(ANY_NAME);

		ThrowingCallable action = () -> writer.write(group, output);

		assertThatThrownBy(action).isInstanceOf(IOException.class);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_error_IOException_leavesNoTemporaryFile(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		Files.createDirectories(output.resolve("test-group.group.vdpt").resolve("content"));
		ProjectGroup group = new ProjectGroup(ANY_NAME);

		catchThrowable(() -> writer.write(group, output));

		assertThat(output.toFile().list()).containsExactly("test-group.group.vdpt");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_existingFile_isReplaced(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(ANY_NAME);
		writer.write(group, output);
		group.addDay(constructDay1());

		Path file = writer.write(group, output);

		assertThat(Files.readAllLines(file)).hasSize(2);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_existingFile_leavesNoTemporaryFile(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(ANY_NAME);
		writer.write(group, output);
		group.addDay(constructDay1());

		writer.write(group, output);

		assertThat(output.toFile().list()).containsExactly("test-group.group.vdpt");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_longName(@TempOutputDirectory Path output) throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(new GroupName("a".repeat(200)));

		Path actual = writer.write(group, output);

		assertThat(actual).isRegularFile();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testWrite_currentDirectory() throws Exception {
		logTestStart();

		ProjectGroup group = new ProjectGroup(new GroupName("written-to-current-directory"));

		Path file = writer.write(group, Path.of(""));

		assertThat(file).isRegularFile();

		Files.delete(file);
	}

	/**
	 * @return
	 * @since 0.1.0
	 */
	private ProjectDay constructDay1() {
		ProjectDay result = new ProjectDay(ANY_DATE);
		result.addHours(constructHours1());

		return result;
	}

	/**
	 * @return
	 * @since 0.1.0
	 */
	private int[] constructHours1() {
		return new int[] { 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
	}
}
