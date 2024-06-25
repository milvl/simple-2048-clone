package cz.zcu.mvlach.simple2048clone.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.zcu.mvlach.simple2048clone.constants.Constants
import cz.zcu.mvlach.simple2048clone.db.AppDatabase
import cz.zcu.mvlach.simple2048clone.constants.DBSettingsLabels
import cz.zcu.mvlach.simple2048clone.db.entities.LeaderboardEntry
import cz.zcu.mvlach.simple2048clone.db.entities.Setting
import cz.zcu.mvlach.simple2048clone.game.logic.Direction
import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session
import cz.zcu.mvlach.simple2048clone.state.GameState
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session.NewlyFormedTile
import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session.MoveResult
import cz.zcu.mvlach.simple2048clone.game.logic.GameSessionState

/**
 * ViewModel for the game.
 * It holds the current state of the game.
 * Used for business logic and navigation.
 *
 * @param db the database
 */
class GameViewModel(private val db: AppDatabase, private val dbSettingsLabels: DBSettingsLabels) : ViewModel() {
    private val _gameState: MutableStateFlow<GameState> = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState

    /**
     * The current UI state.
     */
    init {
        loadSettings()
    }

    /**
     * Updates the current game state.
     */
    private fun loadSettings() {
        viewModelScope.launch {
            var soundEnabled = db.settingsDao().getSetting(dbSettingsLabels.sound!!).firstOrNull()
            var vibrationEnabled = db.settingsDao().getSetting(dbSettingsLabels.vibration!!).firstOrNull()
            var targetScore = db.settingsDao().getSetting(dbSettingsLabels.targetScore!!).firstOrNull()

            // if any of the settings is not present, set the default value
            if (soundEnabled == null) {
                soundEnabled = Constants.SETTING_SOUND_DEFAULT
                saveSetting(dbSettingsLabels.sound, soundEnabled)
            }
            if (vibrationEnabled == null) {
                vibrationEnabled = Constants.SETTING_VIBRATION_DEFAULT
                saveSetting(dbSettingsLabels.vibration, vibrationEnabled)
            }
            if (targetScore == null) {
                targetScore = Constants.SETTING_TARGET_SCORE_DEFAULT
                saveSetting(dbSettingsLabels.targetScore, targetScore)
            }

            val settingsState = _gameState.value.settingsState.copy()
            settingsState.isSoundEnabled = soundEnabled.toBoolean()
            settingsState.isVibrationEnabled = vibrationEnabled.toBoolean()
            settingsState.targetScore = targetScore.toInt()
            _gameState.value = _gameState.value.copy(settingsState = settingsState)

            if (_gameState.value.leaderboardsSelectedTargetScore == null) {
                _gameState.value.leaderboardsSelectedTargetScore = targetScore.toInt()
            }

            // get best score
            val bestScore = db.leaderboardDao().getBestScore(targetScore.toInt()).firstOrNull()
            if (bestScore != null) {
                _gameState.value.scoreState = _gameState.value.scoreState.copy(bestScore = bestScore)
            }
        }

    }

    /**
     * Saves a setting to the database.
     *
     * @param settingName the name of the setting
     * @param settingValue the value of the setting
     */
    fun saveSetting(settingName: String, settingValue: String) {
        viewModelScope.launch {
            db.settingsDao().saveSetting(Setting(settingName, settingValue))
        }

        // update the current state to trigger recomposition if needed
        val newSettingsState = _gameState.value.settingsState.copy()
        when (settingName) {
            dbSettingsLabels.sound -> newSettingsState.isSoundEnabled = settingValue.toBoolean()
            dbSettingsLabels.vibration -> newSettingsState.isVibrationEnabled = settingValue.toBoolean()
            dbSettingsLabels.targetScore -> newSettingsState.targetScore = settingValue.toInt()
        }
        _gameState.value = _gameState.value.copy(settingsState = newSettingsState)
    }

    /**
     * Gets a setting value from the database.
     *
     * @param settingName the name of the setting
     * @return the value of the setting
     */
    fun getSettingValue(settingName: String): Flow<String> {
        return db.settingsDao().getSetting(settingName)
    }

    /**
     * Navigates to a different screen based on provided state.
     */
    fun navigateTo(state: GameUIState) {
        _gameState.value = _gameState.value.copy(gameUIState = state)
    }

    /**
     * Navigates back to a different screen based on the current state.
     */
    fun navigateBack() {
        when (_gameState.value.gameUIState) {
            // end the activity
            GameUIState.MAIN_MENU -> { _gameState.value.activityEndState = _gameState.value.activityEndState.copy(exit = true)}
            GameUIState.SETTINGS -> navigateTo(GameUIState.MAIN_MENU)
            GameUIState.LEADERBOARDS -> navigateTo(GameUIState.MAIN_MENU)
            else -> {}  // or finish the activity
        }
    }

    /**
     * Checks if the activity should exit.
     *
     * @return true if the activity should exit, false otherwise
     */
    fun shouldExit(): Boolean {
        return _gameState.value.activityEndState.exit
    }

    /**
     * Updates the current score.
     *
     * @param score the new score
     */
    fun insertNewScore(playerName: String, score: Int, targetScore: Int) {
        viewModelScope.launch {
            val newEntry = LeaderboardEntry(playerName = playerName, score = score, targetScore = targetScore)
            db.leaderboardDao().insertLeaderboardEntry(newEntry)
        }
    }

    /**
     * Resets the leaderboards.
     */
    fun resetLeaderboards() {
        viewModelScope.launch {
            db.leaderboardDao().clearLeaderboards()
        }
    }

    /**
     * Gets the leaderboard entries.
     *
     * @return the leaderboard entries
     */
    fun getLeaderboardEntries(): Flow<List<LeaderboardEntry>> {
        return db.leaderboardDao().getLeaderboardEntries()
    }

    /**
     * Sets the target score for the leaderboards screen.
     *
     * @param score the target score
     */
    fun setLeaderboardsScreenSelectedTargetScore(score: Int) {
        _gameState.value = _gameState.value.copy(leaderboardsSelectedTargetScore = score)
    }

    /**
     * Starts a new game session.
     */
    fun startGameSession(): NewlyFormedTile {
        _gameState.value = _gameState.value.copy(game = Game2048Session(_gameState.value.settingsState.targetScore, null))
        return _gameState.value.game!!.startGame()!!
    }

    /**
     * Checks the current game session.
     *
     * @return the state of the game session
     */
    fun checkGameSession(): GameSessionState? {
        if (_gameState.value.gameUIState != GameUIState.GAME_SESSION) {
            throw IllegalStateException("Game session not started.")
        }
        if (_gameState.value.game == null) {
            return null
        }
        return _gameState.value.game!!.checkBoard()
    }

    /**
     * Moves the game session in the provided direction.
     *
     * @param direction the direction of the move
     * @return the move result and newly formed tiles
     */
    fun gameSessionMove(direction: Direction): Pair<List<MoveResult>, List<NewlyFormedTile>> {
        if (_gameState.value.gameUIState != GameUIState.GAME_SESSION || _gameState.value.game == null) {
            throw IllegalStateException("Game session not started.")
        }

        val stateCopy = _gameState.value.copy()
        stateCopy.game = stateCopy.game!!.getGameCopy()
        val res = stateCopy.game!!.newMove(direction)
//        Log.d("GameViewModel", stateCopy.game!!.debugPrintBoard())
        _gameState.value = stateCopy
        return res
    }

    /**
     * Sets the score.
     *
     * @param score the new score
     */
    fun setScore(score: Int) {
        _gameState.value.scoreState = _gameState.value.scoreState.copy(score = score)
    }

    /**
     * Restarts the game session.
     */
    fun restartGameSession() {
        _gameState.value = _gameState.value.copy(
            game = Game2048Session(_gameState.value.settingsState.targetScore, null),
            scoreState = _gameState.value.scoreState.copy(score = 0)
        )
        _gameState.value.game!!.startGame()
    }

    /**
     * Leaves the game session.
     */
    fun scrapGameSession() {
        _gameState.value = _gameState.value.copy(
            game = null,
            scoreState = _gameState.value.scoreState.copy(score = 0)
        )
    }
}