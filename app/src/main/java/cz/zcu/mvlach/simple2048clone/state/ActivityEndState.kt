package cz.zcu.mvlach.simple2048clone.state

/**
 * Data class representing the current state of the activity.
 *
 * @param exit true if the activity should exit, false otherwise
 */
data class ActivityEndState(
    var exit: Boolean = false,
)