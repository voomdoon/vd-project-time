package de.voomdoon.projecttime.view;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link ProjectTimeViewProgram}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class ProjectTimeViewProgramTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToDirectory() throws Exception {
		logTestStart();

		List<String> arguments = List.of("some/directory");

		Optional<Path> actual = ProjectTimeViewProgram.toDirectory(arguments);

		assertThat(actual).contains(Path.of("some/directory"));
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToDirectory_empty_noArgument() throws Exception {
		logTestStart();

		List<String> arguments = List.of();

		Optional<Path> actual = ProjectTimeViewProgram.toDirectory(arguments);

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToDirectory_empty_furtherArguments() throws Exception {
		logTestStart();

		List<String> arguments = List.of("some", "directory");

		Optional<Path> actual = ProjectTimeViewProgram.toDirectory(arguments);

		assertThat(actual).isEmpty();
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToDirectory_error_InvalidPathException() throws Exception {
		logTestStart();

		List<String> arguments = List.of("invalid\0path");

		ThrowingCallable action = () -> ProjectTimeViewProgram.toDirectory(arguments);

		assertThatThrownBy(action).isInstanceOf(InvalidPathException.class);
	}
}
