package cz.zcu.mvlach.simple2048clone.ui.screens

import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.state.GameUIState
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerPrimaryOrange
import cz.zcu.mvlach.simple2048clone.ui.theme.PrimaryOrangeGradient
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
import kotlin.math.sqrt

/**
 * Main menu screen
 */
@Composable
fun MainMenu(viewModel: GameViewModel, soundManager: SoundManager, vibrationManager: VibrationManager) {
    val context = LocalContext.current
    val localConf = LocalConfiguration.current

    val buttonWidth = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 2).dp
    val buttonHeight = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 8).dp
    val headerHeight = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 5).dp
    val headerWidth = buttonWidth
    // determine the base dimension for scaling
    val aspectRatio = maxOf(localConf.screenWidthDp, localConf.screenHeightDp).toFloat() / minOf(localConf.screenWidthDp, localConf.screenHeightDp)
    val standardAspectRatio = 16f / 9f
    val referenceDimension = if (aspectRatio >= standardAspectRatio) {
        // use the smaller dimension for wider screens
        minOf(localConf.screenWidthDp, localConf.screenHeightDp).toFloat()
    } else {
        // use geometric mean for other aspect ratios
        sqrt((localConf.screenWidthDp * localConf.screenHeightDp).toDouble()).toFloat()
    }

    val fontSizeFactor = if (aspectRatio >= standardAspectRatio) 0.0215 else 0.02  // Adjust factor based on aspect ratio
    val headerFontSize = with(LocalDensity.current) { (referenceDimension.dp.toPx() * fontSizeFactor).sp }
    val buttonFontSize = with(LocalDensity.current) { (referenceDimension.dp.toPx() * fontSizeFactor * 0.75).sp }
    val buttonSpace = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 10).dp
    val buttonMod = Modifier
        .width(buttonWidth)
        .height(buttonHeight)
        .clip(MaterialTheme.shapes.extraLarge)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary,
                    PrimaryOrangeGradient,
                    MaterialTheme.colorScheme.primary
                )
            )
        )

    // button click functions
    val newGameFunction = {
        soundManager.playTileMoveSound()
        vibrationManager.triggerVibration()
        viewModel.navigateTo(GameUIState.GAME_SESSION)
    }
    val settingsFunction = {
        soundManager.playTileMoveSound()
        vibrationManager.triggerVibration()
        viewModel.navigateTo(GameUIState.SETTINGS)
    }
    val leaderboardsFunction = {
        soundManager.playTileMoveSound()
        vibrationManager.triggerVibration()
        viewModel.navigateTo(GameUIState.LEADERBOARDS)
    }

    val debugFillLeaderboards = {
        val targetScores = arrayOf(8, 16, 32, 64, 128, 256, 512, 1024, 2048, 4096)
        for (x in targetScores.iterator()) {
            for (i in 1..45)
                viewModel.insertNewScore("Test", targetScores.random(), x)
        }
    }

    // title
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(headerHeight)
                .width(headerWidth)
                .clip(MaterialTheme.shapes.medium)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            PrimaryOrangeGradient,
                            MaterialTheme.colorScheme.primary
                        )
                    )
                )
                .border(4.dp, DarkerPrimaryOrange, MaterialTheme.shapes.medium)
                .clickable {
                    soundManager.playGameWinSound()
                    vibrationManager.triggerVibration()
                    Toast
                        .makeText(context, context.getString(R.string.easter_egg_text), Toast.LENGTH_SHORT)
                        .show()
                    debugFillLeaderboards()  //TODO REMOVE FOR PRODUCTION
                }
        )
        {
            // text
            Text(
                text = context.getString(R.string.main_menu_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = headerFontSize),
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(headerHeight / 4, headerHeight / 4, headerHeight / 4, headerHeight / 4)
            )
            // text outline
            Text(
                text = context.getString(R.string.main_menu_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                            drawStyle = Stroke(
                                miter = 1f,
                                width = 4f,
                                join = StrokeJoin.Round
                            ),
                            color = DarkerBackgroundGray,
                            fontSize = headerFontSize
                        )
                ,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .padding(headerHeight / 4, headerHeight / 4, headerHeight / 4, headerHeight / 4)
            )
        }

        // new game button
        Spacer(Modifier.height(buttonSpace))
        Button(
            onClick = newGameFunction,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.main_menu_label_button_new_game),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = buttonFontSize)
            )
        }

        // settings button
        Spacer(modifier = Modifier.height(buttonSpace))
        Button(
            onClick = settingsFunction,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.main_menu_button_label_button_settings),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = buttonFontSize)
            )
        }

        // leaderboards button
        Spacer(modifier = Modifier.height(buttonSpace))
        Button(
            onClick = leaderboardsFunction,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.main_menu_label_button_leaderboards),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = buttonFontSize)
            )
        }
    }
}