package cz.zcu.mvlach.simple2048clone.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import cz.zcu.mvlach.simple2048clone.state.GameUIState

/**
 * Debug component to show the current state of the game.
 */
@Composable
fun DebugShowState(gameState: GameUIState) {
    Text(text = "Current state: $gameState")
}