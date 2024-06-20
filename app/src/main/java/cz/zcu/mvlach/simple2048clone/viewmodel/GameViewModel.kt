import androidx.lifecycle.ViewModel
import cz.zcu.mvlach.simple2048clone.state.GameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel for the game screen.
 * It holds the current state of the game screen.
 * Used for business logic and navigation.
 */
class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameState.MAIN_MENU)
    val uiState: StateFlow<GameState> = _uiState

    /**
     * Navigates to a different screen based on provided state.
     */
    fun navigateTo(state: GameState) {
        _uiState.value = state
    }

    /**
     * Navigates back to a different screen based on the current state.
     */
    fun navigateBack() {
        when (_uiState.value) {
            GameState.GAME_SESSION -> navigateTo(GameState.MAIN_MENU)
            GameState.SETTINGS -> navigateTo(GameState.MAIN_MENU)
            GameState.LEADERBOARDS -> navigateTo(GameState.MAIN_MENU)
            else -> {}  // or finish the activity
        }
    }
}