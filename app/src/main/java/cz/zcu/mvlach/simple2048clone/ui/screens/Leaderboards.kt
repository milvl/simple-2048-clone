package cz.zcu.mvlach.simple2048clone.ui.screens

import GameViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlay
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlaySecondary

@Composable
fun Leaderboards(
    viewModel: GameViewModel,
    allowedTargetScores: Array<Int>
) {
    val context = LocalContext.current
    val localConf = LocalConfiguration.current
    val sidesPaddingToScreenWidthScale = 0.1f
    val gapToScreenHeightScale = 0.05f
    val columnSidesPadding: Dp = (localConf.screenWidthDp * sidesPaddingToScreenWidthScale).dp
    val rowHorizontalPadding: Dp = columnSidesPadding / 2
    val titleTopPadding = rowHorizontalPadding
    val rowVerticalGap: Dp = (localConf.screenHeightDp * gapToScreenHeightScale).dp

    var selectedTargetScore = viewModel.gameState.collectAsState().value.leaderboardsSelectedTargetScore!!
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = columnSidesPadding)
            .background(DarkerBackgroundGray),
        verticalArrangement = Arrangement.Top
    ) {
        // title
        Text(
            text = context.getString(R.string.leaderboards_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = titleTopPadding)
        )
        Spacer(modifier = Modifier.height(rowVerticalGap))

        // config bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .background(SettingsOptionOverlay)
                .fillMaxWidth()
        ) {
            Text(
                text = context.getString(R.string.leaderboards_label_choose_target_score),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = rowHorizontalPadding)
            )

            TextButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .padding(horizontal = rowHorizontalPadding)
                    .clip(MaterialTheme.shapes.medium)
                    .background(SettingsOptionOverlaySecondary)
            ) {
                Text(
                    text = selectedTargetScore.toString(),
                    color = MaterialTheme.colorScheme.tertiary
                    )

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    allowedTargetScores.forEach { score ->
                        DropdownMenuItem(
                            text = { Text(score.toString()) },
                            onClick = {
                                viewModel.setLeaderboardsScreenSelectedTargetScore(score)
                                selectedTargetScore = score
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        // Assuming the viewModel has a way to get the leaderboard entries that are exposed as a state
        val leaderboardEntries = viewModel.getLeaderboardEntries().collectAsState(initial = emptyList()).value
        val chosenLeaderboardEntries = leaderboardEntries.filter { it.targetScore == selectedTargetScore }

        if (chosenLeaderboardEntries.isEmpty()) {
            Text("No scores for chosen target score", style = MaterialTheme.typography.bodyLarge, modifier = Modifier
                .padding(top = 16.dp)
                .align(Alignment.CenterHorizontally))
        }
        else {
            Row(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            )
            {
                Text(
                    "Player Name:", style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = rowHorizontalPadding)
                )
                Text(
                    "Score:", style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = rowHorizontalPadding)
                )
            }
            HorizontalDivider()
            LazyColumn {
                items(chosenLeaderboardEntries) { entry ->
                    Row(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    )
                    {
                        Text(
                            entry.playerName,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = rowHorizontalPadding)
                        )
                        Text(
                            entry.score.toString(),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = rowHorizontalPadding)
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}


//
//import GameViewModel
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.Dp
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import cz.zcu.mvlach.simple2048clone.R
//import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
//import cz.zcu.mvlach.simple2048clone.utils.SoundManager
//import cz.zcu.mvlach.simple2048clone.utils.VibrationManager
//
//@Composable
//fun Leaderboards(viewModel: GameViewModel,
//                 soundManager: SoundManager,
//                 vibrationManager: VibrationManager,
//                 allowedTargetScores: Array<Int>)
//{
//    val context = LocalContext.current
//    val localConf = LocalConfiguration.current
//
//    // collecting settings values directly within the composable
//    val currentGameState = viewModel.gameState.collectAsStateWithLifecycle()
//    val paddingToScreenWidthScale = 0.1f
//    val titleTopPadding: Dp = (localConf.screenWidthDp * paddingToScreenWidthScale).dp / 2
//
//    Column (
//        modifier = Modifier
//            .fillMaxSize()
//            .background(DarkerBackgroundGray),
//        verticalArrangement = Arrangement.Top
//    )
//    {
//        Row (
//            modifier = Modifier
//                .padding(top = titleTopPadding)
//                .align(Alignment.CenterHorizontally)
//        )
//        {
//            // title
//            Text(
//                text = context.getString(R.string.leaderboards_title),
//                style = MaterialTheme.typography.headlineLarge,
//            )
//        }
//
//        // config bar
//        Row (
//            modifier = Modifier
//                .padding(top = titleTopPadding)
//                .align(Alignment.CenterHorizontally)
//        )
//        {
//            // config button
//            Text(
//                text = context.getString(R.string.leaderboards_label_choose_target_score),
//                style = MaterialTheme.typography.bodyMedium,
//            )
//        }
//
//
//    }
//}