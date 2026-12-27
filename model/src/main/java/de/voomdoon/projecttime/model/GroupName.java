package de.voomdoon.projecttime.model;

import java.util.regex.Pattern;

/**
 * Name of a {@link ProjectGroup}. It is also used as a file name.
 * 
 * @param value
 *            the name
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public record GroupName(String value) {

	/**
	 * Characters that are not allowed in file names.
	 * 
	 * @since 0.1.0
	 */
	private static final Pattern FORBIDDEN_CHARACTERS = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");

	/**
	 * Leaves room for the file suffix within the file name length of common file systems.
	 * 
	 * @since 0.1.0
	 */
	private static final int MAXIMUM_LENGTH = 200;

	/**
	 * @throws IllegalArgumentException
	 *             if the name is blank, too long, starts with a dot or contains characters not allowed in file names
	 * @since 0.1.0
	 */
	public GroupName {
		if (value == null || value.codePoints().allMatch(Character::isSpaceChar) || value.startsWith(".")
				|| value.length() > MAXIMUM_LENGTH || FORBIDDEN_CHARACTERS.matcher(value).find()) {
			throw new IllegalArgumentException("Invalid group name: " + value);
		}
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	public String toString() {
		return value;
	}
}
