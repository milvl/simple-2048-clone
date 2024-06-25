package cz.zcu.mvlach.simple2048clone.ui.screens

import cz.zcu.mvlach.simple2048clone.viewmodel.GameViewModel
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlay
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlaySecondary
import cz.zcu.mvlach.simple2048clone.utils.SoundManager
import cz.zcu.mvlach.simple2048clone.utils.VibrationManager

/**
 * Settings screen
 * @return a composable representing the settings screen
 */
@Composable
fun Settings(viewModel: GameViewModel,
             soundManager: SoundManager,
             vibrationManager: VibrationManager,
             allowedTargetScores: Array<Int>) {
    val context = LocalContext.current
    val localConf = LocalConfiguration.current
    val sidesPaddingToScreenWidthScale = 0.1f
    val gapToScreenHeightScale = 0.05f
    val columnSidesPadding: Dp = (localConf.screenWidthDp * sidesPaddingToScreenWidthScale).dp
    val rowHorizontalPadding: Dp = columnSidesPadding / 2
    val titleTopPadding = rowHorizontalPadding
    val rowVerticalGap: Dp = (localConf.screenHeightDp * gapToScreenHeightScale).dp

    // collecting settings values directly within the composable
    val currentGameState = viewModel.gameState.collectAsState()
    val soundSetting = currentGameState.value.settingsState.isSoundEnabled
    val vibrationSetting = currentGameState.value.settingsState.isVibrationEnabled
    val targetScoreSetting = currentGameState.value.settingsState.targetScore

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = columnSidesPadding)
            .background(DarkerBackgroundGray),
        verticalArrangement = Arrangement.Top
    ) {
        // settings Title
        Text(
            text = context.getString(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = titleTopPadding),
            color = MaterialTheme.colorScheme.onBackground
        )

        // body
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkerBackgroundGray),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // sound switch
                SettingsOptionSwitch(
                    label = context.getString(R.string.settings_label_switch_sound),
                    isChecked = soundSetting,
                    onCheckedChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_sound), it.toString())
                        soundManager.setAllowed(it)
                        soundManager.playNavigationForwardSound()
                        vibrationManager.triggerVibration()
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap
                )

                // vibration switch
                SettingsOptionSwitch(
                    label = context.getString(R.string.settings_label_switch_vibration),
                    isChecked = vibrationSetting,
                    onCheckedChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_vibration), it.toString())
                        vibrationManager.setAllowed(it)
                        soundManager.playNavigationForwardSound()
                        vibrationManager.triggerVibration()
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap
                )

                // target score setting
                SettingsOptionPicker(
                    label = context.getString(R.string.settings_label_target_score),
                    value = targetScoreSetting,
                    onValueChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_target_score), it.toString())
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap,
                    options = allowedTargetScores.asList()
                )

                SettingsLeaderboardsResetButton(
                    context = context,
                    viewModel = viewModel,
                    soundManager = soundManager,
                    vibrationManager = vibrationManager
                )
            }
        }
    }
}

/**
 * Settings option with a switch
 *
 * @param label the label of the setting
 * @param isChecked the current state of the setting
 * @param onCheckedChange the callback to be called when the state changes
 * @param background the background color of the setting
 * @param horizontalPadding the horizontal padding of the setting
 * @param verticalMargin the vertical margin of the setting
 * @return a composable representing the setting
 */
@Composable
private fun SettingsOptionSwitch(label: String,
                                 isChecked: Boolean,
                                 onCheckedChange: (Boolean) -> Unit,
                                 background: Color = Color.Transparent,
                                 horizontalPadding: Dp = 0.dp,
                                 verticalMargin: Dp = 0.dp)
{
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
    Spacer(
        Modifier
            .height(verticalMargin)
            .width(0.dp)
    )
}

/**
 * Settings option with a dropdown picker
 *
 * @param label the label of the setting
 * @param value the current value of the setting
 * @param onValueChange the callback to be called when the value changes
 * @param background the background color of the setting
 * @param horizontalPadding the horizontal padding of the setting
 * @param verticalMargin the vertical margin of the setting
 * @param options the list of values for the dropdown
 * @return a composable representing the setting
 */
@Composable
private fun SettingsOptionPicker(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    background: Color = Color.Transparent,
    horizontalPadding: Dp = 0.dp,
    verticalMargin: Dp = 0.dp,
    options: List<Int> // List of values for the dropdown
) {
    var expanded by remember { mutableStateOf(false) }
    val currentValueText = options.firstOrNull { it == value }?.toString() ?: "Select"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    )
    {
        // label
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )

        // dropdown
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .background(DarkerBackgroundGray)
                .background(SettingsOptionOverlaySecondary)
        )
        {
            Text(
                currentValueText,
                color = MaterialTheme.colorScheme.tertiary
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.background(MaterialTheme.colorScheme.onPrimary)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        },
                        text = { Text(option.toString()) },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.onPrimary)
                    )
                }
            }
        }
    }
    Spacer(
        Modifier
            .height(verticalMargin)
            .width(0.dp)
    )
}

/**
 * Confirmation dialog for resetting the leaderboards
 *
 * @param context the context
 * @param onConfirm the callback to be called when the user confirms the action
 * @param onDismiss the callback to be called when the user dismisses the dialog
 */
@Composable
fun ResetLeaderboardsConfirmationDialog(
    context: Context,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = context.getString(R.string.settings_label_reset_leaderboards)) },
        text = { Text(text = context.getString(R.string.settings_prompt_reset_leaderboards)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = context.getString(R.string.settings_prompt_reset_leaderboards_positive),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = context.getString(R.string.settings_prompt_reset_leaderboards_negative)
                )
            }
        }
    )
}

/**
 * Button to reset the leaderboards
 *
 * @param context the context
 * @param viewModel the view model
 * @param soundManager the sound manager
 * @param vibrationManager the vibration manager
 */
@Composable
private fun SettingsLeaderboardsResetButton(
    context: Context,
    viewModel: GameViewModel,
    soundManager: SoundManager,
    vibrationManager: VibrationManager
) {
    var showConfirmationDialog by remember { mutableStateOf(false) }
    val buttonLabel = context.getString(R.string.settings_label_reset_leaderboards)
    val buttonFontSize = MaterialTheme.typography.bodyLarge.fontSize
    val buttonMod = Modifier
        .clip(MaterialTheme.shapes.medium)
        .background(DarkerBackgroundGray)
        .background(SettingsOptionOverlaySecondary)

    TextButton(
        onClick = {
            soundManager.playNavigationForwardSound()
            vibrationManager.triggerVibration()
            showConfirmationDialog = true
        },
        modifier = buttonMod
    ) {
        Text(
            text = buttonLabel,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = buttonFontSize),
            color = MaterialTheme.colorScheme.tertiary
        )
    }

    if (showConfirmationDialog) {
        ResetLeaderboardsConfirmationDialog(
            context = context,
            onConfirm = {
                viewModel.resetLeaderboards()
                showConfirmationDialog = false
            },
            onDismiss = {
                showConfirmationDialog = false
            }
        )
    }
}