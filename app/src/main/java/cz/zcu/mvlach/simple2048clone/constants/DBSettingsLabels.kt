package cz.zcu.mvlach.simple2048clone.constants

/**
 * Labels for settings.
 * Used as dependency injection
 * to combat DRY principle.
 */
data class DBSettingsLabels (
    val sound : String? = "sound",
    val vibration : String? = "vibration",
    val targetScore : String? = "target_score",
)