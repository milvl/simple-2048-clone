package cz.zcu.mvlach.simple2048clone.ui.screens

import android.content.Context
import android.content.res.Configuration
import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session.NewlyFormedTile
import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session.MoveResult
import cz.zcu.mvlach.simple2048clone.game.logic.Direction
import cz.zcu.mvlach.simple2048clone.game.logic.GameSessionState
import cz.zcu.mvlach.simple2048clone.state.GameState
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlaySecondary
import kotlin.math.abs

/**
 * Data class representing a tile on the game board.
 */
data class Tile(
    val value: Int,
    val x: Int,
    val y: Int,
    val isNew: Boolean = false,
    val hasMerged: Boolean = false
)

/**
 * Game session screen.
 *
 * @param viewModel the view model
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 */
@Composable
fun GameSession(
    viewModel: GameViewModel,
    soundManager: SoundManager,
    vibrationManager: VibrationManager,
    )
{
    val newTiles: MutableList<NewlyFormedTile> = mutableListOf()
    val moveResults: MutableList<MoveResult> = mutableListOf()

    if (viewModel.checkGameSession() == null) {
        newTiles.add(viewModel.startGameSession())
        viewModel.setScore(0)
    }

    val currentGameState = viewModel.gameState.collectAsState()
    Log.d("GameSession", "currentGameState: $currentGameState")

    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    val currState: GameState = currentGameState.value
    val score = remember { mutableIntStateOf(currState.scoreState.score) }
    val bestScore = remember { mutableIntStateOf(currState.scoreState.bestScore) }
    val showRestartPrompt = remember { mutableStateOf(false) }
    val showLeavePrompt = remember { mutableStateOf(false) }
    val gameWon = remember { mutableStateOf(false) }
    val gameLost = remember { mutableStateOf(false) }

    BackHandler(
        enabled = true,
        onBack = {
            showLeavePrompt.value = true
        }
    )

    GameScreen(
        viewModel,
        currentGameState,
        soundManager,
        vibrationManager,
        context,
        configuration,
        score,
        bestScore,
        showRestartPrompt,
        showLeavePrompt,
        gameWon,
        gameLost
    )

    if (gameWon.value) {
        viewModel.navigateTo(GameUIState.END_SCREEN)
    }
}

/**
 * Represents the game screen.
 *
 * @param viewModel the view model
 * @param gameState the game state
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 * @param context the context
 * @param configuration the configuration
 * @param score the current score
 * @param bestScore the best score
 * @param showRestartPrompt the state of the restart prompt
 * @param showLeavePrompt the state of the leave prompt
 * @param gameWon the state of the game
 * @param gameLost the state of the game
 */
@Composable
private fun GameScreen(viewModel: GameViewModel,
               gameState: State<GameState>,
               soundManager: SoundManager,
               vibrationManager: VibrationManager,
               context: Context,
               configuration: Configuration,
               score: MutableIntState,
               bestScore: MutableIntState,
               showRestartPrompt: MutableState<Boolean>,
               showLeavePrompt: MutableState<Boolean>,
               gameWon: MutableState<Boolean>,
               gameLost: MutableState<Boolean>)
{
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val boxSize = min(screenWidth, screenHeight)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
    )
    {
        if (isPortrait) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Column {
                    // toolbar content
                    Toolbar(
                        context = context,
                        score = score,
                        bestScore = bestScore,
                        onRestart = { showRestartPrompt.value = true },
                    )

                    Spacer(
                        modifier = Modifier
                            .height(16.dp)
                    )

                    // game
                    GameBoard(viewModel, gameState, soundManager, vibrationManager, score, gameWon, gameLost)
                }
            }
        }
        else {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly
                )
                {
                    // game
                    GameBoard(viewModel, gameState, soundManager, vibrationManager, score, gameWon, gameLost)
                    Spacer(
                        modifier = Modifier
                            .width(16.dp)
                    )
                    // toolbar content
                    Toolbar(
                        context = context,
                        isPortrait = isPortrait,
                        score = score,
                        bestScore = bestScore,
                        onRestart = { showRestartPrompt.value = true },
                    )
                }
            }
        }

        // restart prompt
        if (showRestartPrompt.value) {
            RestartDialog(
                context.getString(R.string.game_session_prompt_restart),
                context,
                showRestartPrompt,
                viewModel,
                score)
        }

        // leave prompt
        else if (showLeavePrompt.value) {
            LeavePrompt(context, showLeavePrompt, viewModel)
        }

        // game lost prompt
        else if (gameLost.value) {
            RestartDialog(
                context.getString(R.string.game_session_prompt_lost),
                context,
                showRestartPrompt,
                viewModel,
                score,
                gameLost,
                false)
        }
    }

}

/**
 * Restart prompt dialog.
 *
 * @param context the context
 * @param showRestartPrompt the state of the restart prompt
 * @param viewModel the view model
 * @param score the current score
 * @param gameLost the state of the game
 * @param cancellable true if the prompt is cancellable, false otherwise
 */
@Composable
private fun RestartDialog(
    promptMessage: String,
    context: Context,
    showRestartPrompt: MutableState<Boolean>,
    viewModel: GameViewModel,
    score: MutableIntState,
    gameLost: MutableState<Boolean>? = null,
    cancellable: Boolean = true
) {
    AlertDialog(
        title = { Text(context.getString(R.string.game_session_label_restart)) },
        text = { Text(text = promptMessage) },
        onDismissRequest = { if (!cancellable) showRestartPrompt.value = false },
        dismissButton = {
            Button(
                onClick = {
                    if (cancellable) {
                        showRestartPrompt.value = false
                    }
                    else {
                        viewModel.scrapGameSession()
                        viewModel.navigateTo(GameUIState.MAIN_MENU)
                    }
                }
            ) {
                Text(context.getString(R.string.game_session_prompt_negative))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    showRestartPrompt.value = false
                    if (gameLost != null) {
                        gameLost.value = false
                    }
                    viewModel.restartGameSession()
                    score.intValue = 0
                }
            ) {
                Text(context.getString(R.string.game_session_prompt_positive))
            }
        }
    )
}

/**
 * Leave prompt dialog.
 *
 * @param context the context
 * @param showLeavePrompt the state of the leave prompt
 * @param viewModel the view model
 */
@Composable
private fun LeavePrompt(
    context: Context,
    showLeavePrompt: MutableState<Boolean>,
    viewModel: GameViewModel
) {
    AlertDialog(
        title = { Text(context.getString(R.string.game_session_label_leave)) },
        text = { Text(context.getString(R.string.game_session_prompt_leave)) },
        onDismissRequest = { showLeavePrompt.value = false },
        dismissButton = {
            Button(
                onClick = { showLeavePrompt.value = false }
            ) {
                Text(context.getString(R.string.game_session_prompt_negative))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    showLeavePrompt.value = false
                    viewModel.scrapGameSession()
                    viewModel.navigateTo(GameUIState.MAIN_MENU)
                }
            ) {
                Text(context.getString(R.string.game_session_prompt_positive))
            }
        }
    )
}

/**
 * Represents the toolbar above the game board.
 *
 * @param context the context
 * @param score the current score
 * @param bestScore the best score
 * @param onRestart the restart callback
 * @param isPortrait the orientation of the screen
 */
@Composable
private fun Toolbar(
    context: Context,
    score: MutableIntState,
    bestScore: MutableIntState,
    onRestart: () -> Unit,
    isPortrait: Boolean = true)
{
    val textModifier: Modifier = Modifier
        .clip(MaterialTheme.shapes.medium)
        .background(SettingsOptionOverlaySecondary)
        .padding(10.dp)

    val scoreString: String = "Score: ${score.intValue}"
    val bestScoreString: String = if (bestScore.intValue == 0) {
        "Best: None"
    } else {
        "Best: ${bestScore.intValue}"
    }

    if (isPortrait) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
        )
        {
            Text(
                text = scoreString,
                style = MaterialTheme.typography.bodyLarge,
                modifier = textModifier
            )
            Text(
                text = bestScoreString,
                style = MaterialTheme.typography.bodyLarge,
                modifier = textModifier
            )

            // restart button
            Button(onClick = {
                onRestart()
            }) {
                Text(context.getString(R.string.game_session_label_restart))
            }
        }
    }
    else {
        Column (
            verticalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxHeight(),
        )
        {
            Text(
                text = scoreString,
                style = MaterialTheme.typography.bodyLarge,
                modifier = textModifier
            )
            Text(
                text = bestScoreString,
                style = MaterialTheme.typography.bodyLarge,
                modifier = textModifier
            )

            // Restart button
            Button(onClick = {
                onRestart()
            }) {
                Text(context.getString(R.string.game_session_label_restart))
            }
        }
    }
}

/**
 * Represents the game board.
 *
 * @param viewModel the view model
 * @param gameState the game state
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 * @param score the current score
 * @param gameWon the state of the game
 * @param gameLost the state of the game
 */
@Composable
private fun GameBoard(viewModel: GameViewModel,
              gameState: State<GameState>,
              soundManager: SoundManager,
              vibrationManager: VibrationManager,
              score: MutableIntState,
              gameWon: MutableState<Boolean>,
              gameLost: MutableState<Boolean>)
{
    val currState: GameState = gameState.value
    val gameBoard = currState.game!!.getGameBoard()

    // includes the game grid and the input handler
    GameInputHandler(
        viewModel,
        gameState,
        soundManager,
        vibrationManager,
        score,
        gameWon,
        gameLost
    )
}

/**
 * Represents the game grid.
 *
 * @param viewModel the view model
 * @param grid the game board
 * @param modifier the modifier
 */
@Composable
private fun GameGrid(viewModel: GameViewModel, grid: List<Tile>, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        userScrollEnabled = false,
        modifier = modifier
    ) {
        items(grid) { tile ->
            TileView(tile)
        }
    }
}

/**
 * Represents a single tile on the game board.
 *
 * @param tile the tile
 */
@Composable
private fun TileView(tile: Tile) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .background(color = determineTileColor(tile.value), shape = MaterialTheme.shapes.medium)
    ) {
        Text(
            text = if (tile.value > 0) tile.value.toString() else "",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/**
 * Determines the color of the tile based on its value.
 *
 * @param value the value of the tile
 * @return the color of the tile
 */
private fun determineTileColor(value: Int): Color {
    return when (value) {
        2 -> Color(0xFFEEE4DA)
        4 -> Color(0xFFEDE0C8)
        8 -> Color(0xFFF2B179)
        16 -> Color(0xFFF59563)
        32 -> Color(0xFFF67C5F)
        64 -> Color(0xFFF65E3B)
        128 -> Color(0xFFEDCF72)
        256 -> Color(0xFFEDCC61)
        512 -> Color(0xFFEDC850)
        1024 -> Color(0xFFEDC53F)
        2048 -> Color(0xFFEDC22E)
        4096 -> Color(0xFF50FA0F)
        8192 -> Color(0xFF00C896)
        16384 -> Color(0xFF00D9FF)
        32768 -> Color(0xFF009BFF)
        65536 -> Color(0xFFF700FF)
        131072 -> Color(0xFFC800FF)
        else -> Color.LightGray
    }
}

/**
 * Converts the game board to a list of [Tile] objects.
 *
 * @param gameBoard the game board
 * @return the list of [Tile] objects
 */
private fun getTiles(gameBoard: Array<Array<Int>>): List<Tile> {
    val tiles = mutableListOf<Tile>()
    for (i in gameBoard.indices) {
        for (j in gameBoard[i].indices) {
            tiles.add(Tile(value = gameBoard[i][j], x = i, y = j))
        }
    }
    return tiles
}

/**
 * Handles the swipe gesture and all the necessary updates.
 *
 * @param viewModel the view model
 * @param xOffset the x offset
 * @param yOffset the y offset
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 * @param score the current score
 * @param gameWon the state of the game

 */
private fun handleSwipe(viewModel: GameViewModel,
                xOffset: Float,
                yOffset: Float,
                soundManager: SoundManager,
                vibrationManager: VibrationManager,
                score: MutableIntState,
                gameWon: MutableState<Boolean>,
                gameLost: MutableState<Boolean>)
{
    val epsilon = 50f
    val isHorizontal = abs(xOffset) > abs(yOffset)
    var updateResult: Pair<List<MoveResult>, List<NewlyFormedTile>>? = null

    if (isHorizontal) {
        if (abs(xOffset) > epsilon) {
            if (xOffset > 0) {
                updateResult = viewModel.gameSessionMove(Direction.RIGHT)
//                Log.d("GameInputHandler", "Swiped right")
            } else {
                updateResult = viewModel.gameSessionMove(Direction.LEFT)
//                Log.d("GameInputHandler", "Swiped left")
            }
        }
    }
    else {
        if (abs(yOffset) > epsilon) {
            if (yOffset > 0) {
                updateResult = viewModel.gameSessionMove(Direction.DOWN)
//                Log.d("GameInputHandler", "Swiped down")
            } else {
                updateResult = viewModel.gameSessionMove(Direction.UP)
//                Log.d("GameInputHandler", "Swiped up")
            }
        }
    }

    var gainedScore = 0
    if (updateResult != null) {
        val (moveResults, newTiles) = updateResult

        if (newTiles.size > 1) {
            soundManager.playTileMergeSound()
            vibrationManager.triggerVibration()
        }
        else if (moveResults.isNotEmpty()) {
            soundManager.playTileMoveSound()
        }
        // ignore the last tile as it is the newly spawned tile
        for (i in 0..< newTiles.size - 1) {
            Log.d("GameInputHandler", "newTile: $newTiles[i]")
            gainedScore += newTiles[i].value
        }

        if (gainedScore > 0) {
            viewModel.setScore(viewModel.gameState.value.scoreState.score + gainedScore)
            score.intValue += gainedScore
        }

        if (viewModel.checkGameSession() == GameSessionState.GAME_SESSION_WIN) {
            soundManager.playGameWinSound()
            vibrationManager.triggerVibration()
            gameWon.value = true
        }
        else if (viewModel.checkGameSession() == GameSessionState.GAME_SESSION_END) {
            vibrationManager.triggerVibration()
            gameLost.value = true
        }
    }

}

/**
 * Handles the input from the user.
 *
 * @param viewModel the view model
 * @param gameState the game state
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 * @param score the current score
 * @param gameWon the state of the game
 * @param gameLost the state of the game
 */
@Composable
private fun GameInputHandler(
    viewModel: GameViewModel,
    gameState: State<GameState>,
    soundManager: SoundManager,
    vibrationManager: VibrationManager,
    score: MutableIntState,
    gameWon: MutableState<Boolean>,
    gameLost: MutableState<Boolean>)
{
    val size = remember { mutableStateOf(IntSize.Zero) }
    val xOffset = remember { mutableFloatStateOf(0f) }
    val yOffset = remember { mutableFloatStateOf(0f) }

    val currState: GameState = gameState.value

    GameGrid(
        viewModel = viewModel,
        grid = getTiles(currState.game!!.getGameBoard()),
        modifier = Modifier
            .padding(8.dp)
            .aspectRatio(1f)
            .fillMaxSize()
            .onSizeChanged { size.value = it }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
//                        Log.d("GameInputHandler", "offset: $it")
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
//                        Log.d("GameInputHandler", "dragAmount: $dragAmount")
                        xOffset.floatValue += dragAmount.x
                        yOffset.floatValue += dragAmount.y
                    },
                    onDragEnd = {
                        val finalXOffset = xOffset.floatValue
                        val finalYOffset = yOffset.floatValue
                        handleSwipe(
                            viewModel,
                            finalXOffset,
                            finalYOffset,
                            soundManager,
                            vibrationManager,
                            score,
                            gameWon,
                            gameLost
                        )
                        xOffset.floatValue = 0f
                        yOffset.floatValue = 0f
//                        Log.d("GameInputHandler", "onDragEnd")
                    }
                )
            }
    )
}
