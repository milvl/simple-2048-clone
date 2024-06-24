package cz.zcu.mvlach.simple2048clone.utils

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
class VibrationManager(
    private val context: Context,
    private var isAllowed: Boolean = true
)
{
    companion object {
        private const val VIBRATION_DURATION = 500L

        /**
         * Triggers a vibration effect
         *
         * @param context the context
         */
        fun triggerVibrationWithContext(context: Context) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

            // New API for Android Oreo and above
            val effect = VibrationEffect.createOneShot(VIBRATION_DURATION, VibrationEffect.DEFAULT_AMPLITUDE) // 500 ms
            vibrator.vibrate(effect)
        }
    }

    /**
     * Triggers a vibration effect
     */
    fun triggerVibration() {
        if (isAllowed) {
            triggerVibrationWithContext(context)
        }
    }

    /**
     * Sets the value of the setting
     *
     * @param isAllowed the new value of the setting
     */
    fun setAllowed(isAllowed: Boolean) {
        this.isAllowed = isAllowed
    }
}