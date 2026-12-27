package de.voomdoon.projecttime.tracking;

import de.voomdoon.projecttime.model.ProjectGroup;

/**
 * A {@link ProjectGroup} whose session has just been stopped and booked.
 * 
 * @param group
 *            the stopped {@link ProjectGroup}
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public record StoppedGroup(ProjectGroup group) {
}
