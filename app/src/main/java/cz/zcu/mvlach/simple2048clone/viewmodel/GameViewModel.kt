import androidx.lifecycle.ViewModel
import cz.zcu.mvlach.simple2048clone.state.GameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<GameState>(GameState.MAIN_MENU)
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    fun navigateTo(state: GameState) {
        _uiState.value = state
    }

    fun navigateBack() {
        when (_uiState.value) {
            GameState.GAME_SESSION -> _uiState.value = GameState.MAIN_MENU
            GameState.SETTINGS -> _uiState.value = GameState.MAIN_MENU
            GameState.LEADERBOARDS -> _uiState.value = GameState.MAIN_MENU
            else -> {}  // or finish the activity
        }
    }
}