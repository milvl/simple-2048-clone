package cz.zcu.mvlach.simple2048clone

import GameViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.zcu.mvlach.simple2048clone.state.GameState
import cz.zcu.mvlach.simple2048clone.ui.screens.EndScreen
import cz.zcu.mvlach.simple2048clone.ui.screens.GameSession
import cz.zcu.mvlach.simple2048clone.ui.screens.Leaderboards
import cz.zcu.mvlach.simple2048clone.ui.screens.MainMenu
import cz.zcu.mvlach.simple2048clone.ui.screens.Settings
import cz.zcu.mvlach.simple2048clone.ui.theme.Simple2048CloneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // equivalent to setContentView
        setContent {
            Simple2048CloneTheme {
                AppContent()
            }
        }
    }

    /**
     * Main content of the app.
     * Here the view model is initialized and the game state is observed.
     * Based on the game state, different screens are displayed.
     */
    @Composable
    fun AppContent(viewModel: GameViewModel = viewModel()) {
        // initialize the game state on first run
        val gameState = viewModel.uiState.collectAsState().value

        // function to navigate to different screens
        val navTo: (GameState) -> Unit = { state ->
            viewModel.navigateTo(state)
        }

        // handle back button
        BackHandler(enabled = true, onBack = {
            viewModel.navigateBack()
        })

        when (gameState) {
            GameState.MAIN_MENU -> {
                MainMenu(
                    onNewGame = { navTo(GameState.GAME_SESSION) },
                    onSettings = { navTo(GameState.SETTINGS) },
                    onLeaderboards = { navTo(GameState.LEADERBOARDS) }
                )
            }

            GameState.GAME_SESSION -> {
                GameSession()
            }

            GameState.END_SCREEN -> {
                EndScreen()
            }

            GameState.SETTINGS -> {
                Settings()
            }

            GameState.LEADERBOARDS -> {
                Leaderboards()
            }
        }
    }
}