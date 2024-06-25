package cz.zcu.mvlach.simple2048clone.state

/**
 * Data class representing the current state of the settings.
 *
 * @param isSoundEnabled true if sound is enabled, false otherwise
 * @param isVibrationEnabled true if vibration is enabled, false otherwise
 * @param targetScore the target score for the game
 */
data class SettingsState(
    var isSoundEnabled: Boolean = false,
    var isVibrationEnabled: Boolean = false,
    var targetScore: Int = 2048
)