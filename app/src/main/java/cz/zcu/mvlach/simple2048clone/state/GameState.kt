package cz.zcu.mvlach.simple2048clone.state

import cz.zcu.mvlach.simple2048clone.game.logic.Game2048Session

/**
 * Data class representing the current state of the game.
 *
 * @param gameUIState the current state of the game
 * @param settingsState the current state of the settings
 * @param game the current game session
 */
data class GameState(
    var gameUIState : GameUIState = GameUIState.MAIN_MENU,
    val settingsState : SettingsState = SettingsState(),
    var game : Game2048Session? = null,
    var scoreState: ScoreState = ScoreState(),
    var leaderboardsSelectedTargetScore: Int? = null,
    var activityEndState: ActivityEndState = ActivityEndState()
)