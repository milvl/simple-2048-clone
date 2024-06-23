package cz.zcu.mvlach.simple2048clone.utils

import android.content.Context
import android.media.MediaPlayer
import cz.zcu.mvlach.simple2048clone.R

class SoundManager {
    fun playSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.game_win)
        mediaPlayer.setOnCompletionListener {
            it.release() // release the MediaPlayer once the sound has finished playing
        }
        mediaPlayer.start()
    }
}