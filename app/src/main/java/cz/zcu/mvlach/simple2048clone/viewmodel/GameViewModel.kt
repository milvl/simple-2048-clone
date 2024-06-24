package cz.zcu.mvlach.simple2048clone.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.zcu.mvlach.simple2048clone.constants.Constants
import cz.zcu.mvlach.simple2048clone.db.AppDatabase
import cz.zcu.mvlach.simple2048clone.constants.DBSettingsLabels
import cz.zcu.mvlach.simple2048clone.db.entities.LeaderboardEntry
import cz.zcu.mvlach.simple2048clone.db.entities.Setting
import cz.zcu.mvlach.simple2048clone.logic.game.Direction
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session
import cz.zcu.mvlach.simple2048clone.state.GameState
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.NewlyFormedTile
import cz.zcu.mvlach.simple2048clone.logic.game.Game2048Session.MoveResult
import cz.zcu.mvlach.simple2048clone.logic.game.GameSessionState

/**
 * ViewModel for the game.
 * It holds the current state of the game.
 * Used for business logic and navigation.
 *
 * @param db the database
 */
class GameViewModel(private val db: AppDatabase, private val dbSettingsLabels: DBSettingsLabels) : ViewModel() {
    private val _gameState = MutableStateFlow(GameState())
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
            _gameState.value.settingsState.isSoundEnabled = soundEnabled.toBoolean()
            _gameState.value.settingsState.isVibrationEnabled = vibrationEnabled.toBoolean()
            _gameState.value.settingsState.targetScore = targetScore.toInt()

            if (_gameState.value.leaderboardsSelectedTargetScore == null) {
                _gameState.value.leaderboardsSelectedTargetScore = targetScore.toInt()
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
            GameUIState.GAME_SESSION -> navigateTo(GameUIState.MAIN_MENU)
            GameUIState.SETTINGS -> navigateTo(GameUIState.MAIN_MENU)
            GameUIState.LEADERBOARDS -> navigateTo(GameUIState.MAIN_MENU)
            else -> {}  // or finish the activity
        }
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
        return _gameState.value.game!!.startGame()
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

        return _gameState.value.game!!.newMove(direction)
    }
}