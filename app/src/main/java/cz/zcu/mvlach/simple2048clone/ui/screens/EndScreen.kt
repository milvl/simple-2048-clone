package cz.zcu.mvlach.simple2048clone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlaySecondary
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel

/**
 * End screen of the game.
 */
@Composable
fun EndScreen(
    viewModel: GameViewModel,
    soundManager: SoundManager,
    vibrationManager: VibrationManager)
{
    val context = LocalContext.current
    val gameState = viewModel.gameState.collectAsState().value
    val name = remember { mutableStateOf(context.getString(R.string.game_end_dummy_name)) }

    val textModifier = Modifier
        .clip(MaterialTheme.shapes.medium)
        .background(SettingsOptionOverlaySecondary)
        .padding(16.dp)

    // Show the end screen
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxSize()
    )
    {
        Text(
            text = context.getString(R.string.game_end_win_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = textModifier
        )

        Text(
            text = "Score: ${gameState.scoreState.score}",
            style = MaterialTheme.typography.headlineLarge,
            modifier = textModifier
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        )
        {
            Text(
                text = context.getString(R.string.game_end_prompt_win),
                style = MaterialTheme.typography.headlineLarge,
                modifier = textModifier
            )
            TextField(
                value = name.value,
                onValueChange = { value: String ->
                    val entered = value.trim()
                    if (entered.isEmpty()) {
                        name.value = context.getString(R.string.game_end_dummy_name)
                    }
                    else if (entered.length <= 10) {
                        name.value = entered
                    }
                    else {
                        name.value = entered.substring(0, 10)
                    }
                },
                modifier = textModifier
            )
        }

        Button(
            onClick = {
                viewModel.insertNewScore(name.value, gameState.scoreState.score, gameState.settingsState.targetScore)
                soundManager.playNavigationForwardSound()
                vibrationManager.triggerVibration()
                viewModel.scrapGameSession()
                viewModel.navigateTo(GameUIState.LEADERBOARDS)
            }
        )
        {
            Text(text = context.getString(R.string.game_end_prompt_win_positive))
        }
    }
}