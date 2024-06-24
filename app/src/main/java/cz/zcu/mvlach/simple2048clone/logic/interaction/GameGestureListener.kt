package cz.zcu.mvlach.simple2048clone.logic.interaction

import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel
import android.view.GestureDetector
import android.view.MotionEvent
import cz.zcu.mvlach.simple2048clone.logic.game.Direction
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.MoveResult
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.NewlyFormedTile
import kotlin.math.abs

class GameGestureListener(private val viewModel: GameViewModel) : GestureDetector.SimpleOnGestureListener() {
    private val swipeThreshold = 100
    private val swipeVelocityThreshold = 100
    private var updateResults: Pair<List<MoveResult>, List<NewlyFormedTile>>? = null

    /**
     * Notified of a fling event when it occurs with the initial on down MotionEvent and the matching up MotionEvent.
     * The calculated velocity is supplied along the x and y axis in pixels per second.
     *
     * @param e1 The first down motion event that started the fling. A null event indicates an incomplete event stream or error state.
     * @param e2 The move motion event that triggered the current onFling.
     * @param velocityX The velocity of this fling measured in pixels per second along the x axis.
     * @param velocityY The velocity of this fling measured in pixels per second along the y axis.
     * @return true if the event (game grid move) is consumed, else false
     */
    override fun onFling(
        e1: MotionEvent?,
        e2: MotionEvent,
        velocityX: Float,
        velocityY: Float
    ): Boolean
    {
        // some suitable threshold for the swipe
        val epsilon = 10f
        val diffY = e2.y - e1!!.y
        val diffX = e2.x - e1.x

        if (abs(diffX) < epsilon && abs(diffY) < epsilon) {
            return false
        }
        if (abs(diffX) > abs(diffY)) {
            if (abs(diffX) > swipeThreshold && abs(velocityX) > swipeVelocityThreshold) {
                if (diffX > 0) {
                    viewModel.gameSessionMove(Direction.RIGHT)
                } else {
                    viewModel.gameSessionMove(Direction.LEFT)
                }
            }
        } else {
            if (abs(diffY) > swipeThreshold && abs(velocityY) > swipeVelocityThreshold) {
                updateResults = if (diffY > 0) {
                    viewModel.gameSessionMove(Direction.DOWN)
                } else {
                    viewModel.gameSessionMove(Direction.UP)
                }
            }
        }

        return true
    }

    /**
     * Get the results of the game grid update.
     *
     * @return the results of the game grid update
     */
    fun getUpdateResults(): Pair<List<MoveResult>, List<NewlyFormedTile>>? {
        return updateResults
    }
}