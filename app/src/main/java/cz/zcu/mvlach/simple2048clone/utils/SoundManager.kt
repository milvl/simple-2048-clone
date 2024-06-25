package cz.zcu.mvlach.simple2048clone.utils

import android.content.Context
import android.media.MediaPlayer
import cz.zcu.mvlach.simple2048clone.R

/**
 * Handles playing sound effects
 */
class SoundManager(
    private val context: Context,
    private var isAllowed: Boolean = true
)
{
    companion object {
        val TILE_MERGE = R.raw.tile_merge
        val GAME_WIN = R.raw.game_win
        val NAVIGATION_FORWARD = R.raw.nav_fwd
        val NAVIGATION_BACK = R.raw.nav_back
        val TILE_MOVE_VARIANTS = arrayOf(
            R.raw.tile_move_variant_01,
            R.raw.tile_move_variant_02,
            R.raw.tile_move_variant_03,
            R.raw.tile_move_variant_04)

        /**
         * Plays a sound effect
         *
         * @param context the context
         * @param resourcesId the id of the sound effect
         */
        fun playSoundWithContext(context: Context, resourcesId: Int) {
            var mediaPlayer: MediaPlayer? = null
            try {
                mediaPlayer = MediaPlayer.create(context, resourcesId)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            mediaPlayer!!.setOnCompletionListener {
                it.release() // release the MediaPlayer once the sound has finished playing
            }
            mediaPlayer.start()
        }
    }

    /**
     * Plays a sound effect
     *
     * @param resourcesId the id of the sound effect
     */
    private fun playSound(resourcesId: Int) {
        if (isAllowed) {
            playSoundWithContext(context, resourcesId)
        }
    }

    /**
     * Plays the tile move sound effect
     */
    fun playTileMoveSound() {
        val choice = TILE_MOVE_VARIANTS[TILE_MOVE_VARIANTS.indices.random()]
        playSound(choice)
    }

    /**
     * Plays the tile merge sound effect
     */
    fun playTileMergeSound() {
        playSound(TILE_MERGE)
    }

    /**
     * Plays the game win sound effect
     */
    fun playGameWinSound() {
        playSound(GAME_WIN)
    }

    /**
     * Plays the navigation forward sound effect
     */
    fun playNavigationForwardSound() {
        playSound(NAVIGATION_FORWARD)
    }

    /**
     * Plays the navigation back sound effect
     */
    fun playNavigationBackSound() {
        playSound(NAVIGATION_BACK)
    }

    /**
     * Sets whether the sound is allowed
     *
     * @param isAllowed whether the sound is allowed
     */
    fun setAllowed(isAllowed: Boolean) {
        this.isAllowed = isAllowed
    }
}