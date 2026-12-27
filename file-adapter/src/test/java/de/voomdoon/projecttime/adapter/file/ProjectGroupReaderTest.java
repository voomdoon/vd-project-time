package de.voomdoon.projecttime.adapter.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.voomdoon.projecttime.model.GroupName;
import de.voomdoon.projecttime.model.ProjectDay;
import de.voomdoon.projecttime.model.ProjectGroup;
import de.voomdoon.testing.tests.TestBase;

/**
 * DOCME add JavaDoc for
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectGroupReaderTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	private static final String HEADLINE = "date (UTC)\t0\t1\t2\t3\t4\t5\t6\t7\t8\t9\t10\t11\t12\t13\t14\t15\t16\t17\t18\t19\t20\t21\t22\t23";

	/**
	 * @since 0.1.0
	 */
	private static final LocalDate ANY_DATE = LocalDate.of(2024, 3, 1);

	/**
	 * @since 0.1.0
	 */
	private static final GroupName ANY_GROUP_NAME = new GroupName("test-group");

	/**
	 * DOCME add JavaDoc for method testRead
	 * 
	 * @since 0.1.0
	 */
	@Test
	void testRead() throws Exception {
		logTestStart();

		ProjectGroupReader reader = new ProjectGroupReader();

		ProjectGroup actual = reader.read(Path.of("src/test/resources/group/1day/test-group.group.vdpt"));

		assertThat(actual).extracting(ProjectGroup::getName).isEqualTo(ANY_GROUP_NAME);
		assertThat(actual).extracting(ProjectGroup::getDays).asInstanceOf(InstanceOfAssertFactories.LIST)
				.satisfiesExactly(day -> {
					assertThat((ProjectDay) day).extracting(ProjectDay::getDate).isEqualTo(ANY_DATE);
					assertThat((ProjectDay) day).extracting(ProjectDay::getHours).isEqualTo(constructHours1());
				});
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testRead_error_IOException_whenHeadlineDoesNotStateUtc() throws Exception {
		logTestStart();

		ProjectGroupReader reader = new ProjectGroupReader();
		Path file = Path.of("src/test/resources/group/noUtcHeadline/test-group.group.vdpt");

		ThrowingCallable action = () -> reader.read(file);

		assertThatThrownBy(action).isInstanceOf(IOException.class)
				.hasMessageContaining("headline");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testRead_error_IOException_invalidGroupName() throws Exception {
		logTestStart();

		ProjectGroupReader reader = new ProjectGroupReader();
		Path file = Path.of("src/test/resources/group/invalidName/.backup.group.vdpt");

		ThrowingCallable action = () -> reader.read(file);

		assertThatThrownBy(action).isInstanceOf(IOException.class).hasMessageContaining(".backup");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testRead_nameContainingTheSuffix(@TempDir Path directory) throws Exception {
		logTestStart();

		Path file = Files.writeString(directory.resolve("a.group.vdpt.group.vdpt"), HEADLINE);

		ProjectGroup actual = new ProjectGroupReader().read(file);

		assertThat(actual.getName()).isEqualTo(new GroupName("a.group.vdpt"));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testRead_byteOrderMarkAndBlankLines(@TempDir Path directory) throws Exception {
		logTestStart();

		String row = "\n2024-03-01" + "\t1".repeat(24) + "\n\n";
		Path file = Files.writeString(directory.resolve("a.group.vdpt"), "\uFEFF" + HEADLINE + row);

		ProjectGroup actual = new ProjectGroupReader().read(file);

		assertThat(actual.getDays()).hasSize(1);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testRead_error_IOException_brokenLine(@TempDir Path directory) throws Exception {
		logTestStart();

		Path file = Files.writeString(directory.resolve("a.group.vdpt"), HEADLINE + "\nbroken");
		ProjectGroupReader reader = new ProjectGroupReader();

		ThrowingCallable action = () -> reader.read(file);

		assertThatThrownBy(action).isInstanceOf(IOException.class).hasMessageContaining("line 2");
	}

	/**
	 * @return
	 * @since 0.1.0
	 */
	private int[] constructHours1() {
		return new int[] { 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
	}
}
