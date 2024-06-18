package cz.zcu.mvlach.simple2048clone.ui.screens

import androidx.compose.runtime.Composable
import cz.zcu.mvlach.simple2048clone.state.GameState
import cz.zcu.mvlach.simple2048clone.ui.components.DebugShowState

@Composable
fun Leaderboards() {
    DebugShowState(gameState = GameState.LEADERBOARDS)
}