package de.voomdoon.projecttime.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import de.voomdoon.testing.tests.TestBase;

/**
 * Test class for {@link GroupName}.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
class GroupNameTest extends TestBase {

	/**
	 * @since 0.1.0
	 */
	@ParameterizedTest
	@ValueSource(strings = { "test-group", "Test Group 2", "a.b", "Büro" })
	void testConstructor(String value) throws Exception {
		logTestStart();

		GroupName actual = new GroupName(value);

		assertThat(actual.value()).isEqualTo(value);
	}

	/**
	 * @since 0.1.0
	 */
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { " ", ".hidden", "a/b", "a\\b", "a:b", "a*b", "a?b", "a\"b", "a<b", "a>b", "a|b", "a\nb", "\u00A0" })
	void testConstructor_error_IllegalArgumentException(String value) throws Exception {
		logTestStart();

		ThrowingCallable action = () -> new GroupName(value);

		assertThatThrownBy(action).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("Invalid group name");
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testConstructor_error_IllegalArgumentException_tooLong() throws Exception {
		logTestStart();

		String value = "a".repeat(201);

		ThrowingCallable action = () -> new GroupName(value);

		assertThatThrownBy(action).isInstanceOf(IllegalArgumentException.class);
	}

	/**
	 * @since 0.1.0
	 */
	@Test
	void testToString() throws Exception {
		logTestStart();

		GroupName name = new GroupName("test-group");

		String actual = name.toString();

		assertThat(actual).isEqualTo("test-group");
	}
}
