package cz.zcu.mvlach.simple2048clone.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.ui.theme.BackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerPrimaryOrange
import cz.zcu.mvlach.simple2048clone.ui.theme.PrimaryOrangeGradient

/**
 * Main menu screen
 */
@Composable
fun MainMenu(onNewGame: () -> Unit, onSettings: () -> Unit, onLeaderboards: () -> Unit) {
    val context = LocalContext.current
    val localConf = LocalConfiguration.current
    val buttonWidth = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 2).dp
    val buttonHeight = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 8).dp
    val headerHeight = (minOf(localConf.screenWidthDp, localConf.screenHeightDp) / 5).dp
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

    // title
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .height(headerHeight)
                .clip(MaterialTheme.shapes.medium)
//                .background(MaterialTheme.colorScheme.primary)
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
        )
        {
            // text
            Text(
                text = context.getString(R.string.title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(headerHeight / 4, headerHeight / 4, headerHeight / 4, 0.dp)
            )
            // text outline
            Text(
                text = context.getString(R.string.title),
                style = MaterialTheme.typography.headlineLarge.copy(
                            drawStyle = Stroke(
                                miter = 1f,
                                width = 4f,
                                join = StrokeJoin.Round
                            ),
                            color = DarkerBackgroundGray,
                        )
                ,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .padding(headerHeight / 4, headerHeight / 4, headerHeight / 4, 0.dp)
            )
        }

        // new game button
        Spacer(Modifier.height(buttonSpace))
        Button(
            onClick = onNewGame,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_new_game),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // settings button
        Spacer(modifier = Modifier.height(buttonSpace))
        Button(
            onClick = onSettings,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_settings),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // leaderboards button
        Spacer(modifier = Modifier.height(buttonSpace))
        Button(
            onClick = onLeaderboards,
            modifier = buttonMod
        )
        {
            Text(
                text = context.getString(R.string.button_leaderboards),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}