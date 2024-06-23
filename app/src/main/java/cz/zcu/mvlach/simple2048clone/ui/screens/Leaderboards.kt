package cz.zcu.mvlach.simple2048clone.ui.screens

import androidx.compose.runtime.Composable
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import cz.zcu.mvlach.simple2048clone.ui.components.DebugShowState

@Composable
fun Leaderboards() {
    DebugShowState(gameState = GameUIState.LEADERBOARDS)
}