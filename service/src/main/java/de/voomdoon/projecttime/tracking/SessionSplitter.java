package de.voomdoon.projecttime.tracking;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import de.voomdoon.projecttime.model.ProjectDay;

/**
 * Splits a session into seconds per UTC hour.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
final class SessionSplitter {

	/**
	 * Splits the time between start and end, both cut to whole seconds.
	 *
	 * @param start
	 *            start of the session
	 * @param end
	 *            end of the session
	 * @return one {@link ProjectDay} per UTC date with tracked time, in chronological order
	 * @since 0.1.0
	 */
	static List<ProjectDay> split(Instant start, Instant end) {
		Map<LocalDate, int[]> hoursByDate = new LinkedHashMap<>();
		Instant cursor = start.truncatedTo(ChronoUnit.SECONDS);
		Instant last = end.truncatedTo(ChronoUnit.SECONDS);

		while (cursor.isBefore(last)) {
			Instant nextHour = cursor.truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS);
			Instant next = nextHour.isBefore(last) ? nextHour : last;
			ZonedDateTime time = cursor.atZone(ZoneOffset.UTC);

			hoursByDate.computeIfAbsent(time.toLocalDate(), date -> new int[24])[time.getHour()] = (int) Duration
					.between(cursor, next).toSeconds();
			cursor = next;
		}

		List<ProjectDay> result = new ArrayList<>();
		hoursByDate.forEach((date, hours) -> result.add(new ProjectDay(date).addHours(hours)));

		return result;
	}

	/**
	 * @since 0.1.0
	 */
	private SessionSplitter() {
		// utility class
	}
}
