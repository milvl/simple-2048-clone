package cz.zcu.mvlach.simple2048clone.utils

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
class VibrationManager {
    fun triggerVibration(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        // New API for Android Oreo and above
        val effect = VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE) // 500 ms
        vibrator.vibrate(effect)
    }
}