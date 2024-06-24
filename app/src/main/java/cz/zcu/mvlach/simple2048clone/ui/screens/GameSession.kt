package cz.zcu.mvlach.simple2048clone.ui.screens

import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel
import android.util.Log
import android.view.GestureDetector
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.NewlyFormedTile
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.MoveResult
import cz.zcu.mvlach.simple2048clone.logic.interaction.GameGestureListener
import cz.zcu.mvlach.simple2048clone.state.GameState

@Composable
fun GameSession(
    viewModel: GameViewModel,
    soundManager: SoundManager,
    vibrationManager: VibrationManager,
    )
{
    val gameState: GameState = viewModel.gameState.collectAsState().value
    val gestureHandler: GameGestureListener = GameGestureListener(viewModel)
    val newTiles: MutableList<NewlyFormedTile> = mutableListOf()
    val moveResults: MutableList<MoveResult> = mutableListOf()

    if (viewModel.checkGameSession() == null) {
        newTiles.add(viewModel.startGameSession())
    }

    // continuing work here
    GameInputHandler(viewModel)

}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GameInputHandler(viewModel: GameViewModel) {
    val context = LocalContext.current
    val gestureDetector = remember { GestureDetector(context, GameGestureListener(viewModel)) }
    Box(modifier = Modifier
        .fillMaxSize()
        .pointerInteropFilter { motionEvent ->
            gestureDetector.onTouchEvent(motionEvent)
            // debug log to see the touch events
            Log.d("gestureDetector", "onTouchEvent: $motionEvent")
            Log.d("gestureDetector DiffX, DiffY", "onTouchEvent: ${motionEvent.x}, ${motionEvent.y}")
            true
        }
    ) {
//        GameBoard(viewModel.gameState.value.game!!)
    }
}