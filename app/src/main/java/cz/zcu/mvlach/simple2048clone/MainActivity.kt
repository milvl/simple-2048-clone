package cz.zcu.mvlach.simple2048clone

import GameViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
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
                // initialize the game state on first run
                val viewModel = remember { GameViewModel() }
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
    }
}

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    // to stack them vertically
//    Column (
//        modifier = modifier
//            .padding(16.dp)
//            .size(400.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    )
//    {
//        Text(
//            text = "Hello $name!",
//            modifier = modifier,
//            color = MaterialTheme.colorScheme.primary,
//            fontSize = 30.sp
//        )
//        Text(text = "Some other text")
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    Simple2048CloneTheme {
//        Greeting("mvlach")
//    }
//}