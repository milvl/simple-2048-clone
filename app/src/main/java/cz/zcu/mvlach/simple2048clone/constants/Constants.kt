package cz.zcu.mvlach.simple2048clone.constants

/**
 * Constants used in the app.
 */
class Constants {
    companion object {
        val ALLOWED_TARGET_SCORES: Array<Int> = arrayOf(
            8,
            16,
            32,
            64,
            128,
            254,
            512,
            1024,
            2048,
            4096,
            8192,
            16384,
            32768,
            65536,
            131072
        )

        val SETTING_SOUND_DEFAULT: String = "true"
        val SETTING_VIBRATION_DEFAULT: String = "true"
        val SETTING_TARGET_SCORE_DEFAULT: String = "2048"
    }
}