package de.voomdoon.projecttime.tracking;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * {@link Clock} that only advances when told to.
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public class TestClock extends Clock {

	/**
	 * @since 0.1.0
	 */
	private Instant now;

	/**
	 * @param start
	 *            initial instant, ISO-8601
	 * @since 0.1.0
	 */
	public TestClock(String start) {
		now = Instant.parse(start);
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	public ZoneId getZone() {
		return ZoneOffset.UTC;
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	public Instant instant() {
		return now;
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	public Clock withZone(ZoneId zone) {
		throw new UnsupportedOperationException();
	}

	/**
	 * @param duration
	 *            time to move forward
	 * @since 0.1.0
	 */
	public void advance(Duration duration) {
		now = now.plus(duration);
	}
}
