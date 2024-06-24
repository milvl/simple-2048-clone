package cz.zcu.mvlach.simple2048clone

import GameViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import cz.zcu.mvlach.simple2048clone.constants.Constants
import cz.zcu.mvlach.simple2048clone.db.AppDatabase
import cz.zcu.mvlach.simple2048clone.constants.DBSettingsLabels
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import cz.zcu.mvlach.simple2048clone.ui.screens.EndScreen
import cz.zcu.mvlach.simple2048clone.ui.screens.GameSession
import cz.zcu.mvlach.simple2048clone.ui.screens.Leaderboards
import cz.zcu.mvlach.simple2048clone.ui.screens.MainMenu
import cz.zcu.mvlach.simple2048clone.ui.screens.Settings
import cz.zcu.mvlach.simple2048clone.ui.theme.Simple2048CloneTheme
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModelFactory

/**
 * Main activity of the app.
 * Initializes the database and sets the content of the app.
 */
class MainActivity : ComponentActivity() {
    private lateinit var db : AppDatabase
    private lateinit var soundManager: SoundManager
    private lateinit var vibrationManager: VibrationManager
    private lateinit var leaderboardsSelectedTargetScore: MutableIntState

    /**
     * Initializes the database and sets the content of the app.
     *
     * @param savedInstanceState the saved instance state
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // initialize the database and managers
        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, applicationContext.getString(R.string.database_name)
        ).build()
        soundManager = SoundManager(applicationContext)
        vibrationManager = VibrationManager(applicationContext)

        // equivalent to setContentView
        setContent {
            Simple2048CloneTheme {
                AppContent(db, soundManager, vibrationManager)
            }
        }
    }

    /**
     * Main content of the app.
     * Here the view model is initialized and the game state is observed.
     * Based on the game state, different screens are displayed.
     */
    @Composable
    fun AppContent(db: AppDatabase, soundManager: SoundManager, vibrationManager: VibrationManager) {
        // initialize the game state on first run
        val context = LocalContext.current
        val dbSettingsLabels = DBSettingsLabels(
            sound = context.getString(R.string.settings_db_label_sound),
            vibration = context.getString(R.string.settings_db_label_vibration),
            targetScore = context.getString(R.string.settings_db_label_target_score)
        )
        val viewModel: GameViewModel = viewModel(factory = GameViewModelFactory(db, dbSettingsLabels))
        val gameState = viewModel.gameState.collectAsStateWithLifecycle().value
        leaderboardsSelectedTargetScore = remember { mutableIntStateOf(gameState.settingsState.targetScore) }

        // setup sound and vibration managers
        soundManager.setAllowed(gameState.settingsState.isSoundEnabled)
        vibrationManager.setAllowed(gameState.settingsState.isVibrationEnabled)

        // handle back button
        BackHandler(enabled = true, onBack = {
            soundManager.playNavigationBackSound()
            vibrationManager.triggerVibration()
            viewModel.navigateBack()
        })

        when (gameState.gameUIState) {
            GameUIState.MAIN_MENU -> {
                MainMenu(viewModel, soundManager, vibrationManager)
            }

            GameUIState.GAME_SESSION -> {
                GameSession()
            }

            GameUIState.END_SCREEN -> {
                EndScreen()
            }

            GameUIState.SETTINGS -> {
                Settings(viewModel, soundManager, vibrationManager, Constants.ALLOWED_TARGET_SCORES)
            }

            GameUIState.LEADERBOARDS -> {
                Leaderboards(viewModel, Constants.ALLOWED_TARGET_SCORES)
            }
        }
    }
}