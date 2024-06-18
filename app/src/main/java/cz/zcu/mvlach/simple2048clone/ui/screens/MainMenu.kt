package cz.zcu.mvlach.simple2048clone.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cz.zcu.mvlach.simple2048clone.R

/**
 * Main menu screen
 */
@Composable
fun MainMenu(onNewGame: () -> Unit, onSettings: () -> Unit, onLeaderboards: () -> Unit) {
    val context = LocalContext.current
    val buttonWidth = 200.dp
    val buttonMod = Modifier.width(buttonWidth)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Simple 2048 Clone", style = MaterialTheme.typography.headlineLarge)

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onNewGame,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_new_game)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSettings,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_settings)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onLeaderboards,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_leaderboards)
            )
        }
    }
}