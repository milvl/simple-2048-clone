package cz.zcu.mvlach.simple2048clone.ui.screens

import GameViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.zcu.mvlach.simple2048clone.R
import cz.zcu.mvlach.simple2048clone.constants.Constants
import cz.zcu.mvlach.simple2048clone.ui.theme.DarkerBackgroundGray
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlay
import cz.zcu.mvlach.simple2048clone.ui.theme.SettingsOptionOverlaySecondary

/**
 * Settings screen
 * @return a composable representing the settings screen
 */
@Composable
fun Settings(viewModel: GameViewModel, allowedTargetScores: List<Int>) {
    val context = LocalContext.current
    val localConf = LocalConfiguration.current
    val sidesPaddingToScreenWidthScale = 0.1f
    val gapToScreenHeightScale = 0.05f
    val columnSidesPadding: Dp = (localConf.screenWidthDp * sidesPaddingToScreenWidthScale).dp
    val rowHorizontalPadding: Dp = columnSidesPadding / 2
    val titleTopPadding = rowHorizontalPadding
    val rowVerticalGap: Dp = (localConf.screenHeightDp * gapToScreenHeightScale).dp

    // collecting settings values directly within the composable
    val soundSettingDBLabel = context.getString(R.string.settings_db_label_sound)
    val soundSetting = viewModel.getSettingValue(soundSettingDBLabel).collectAsStateWithLifecycle(initialValue = Constants.SETTING_SOUND_DEFAULT).value
    val vibrationSettingDBLabel = context.getString(R.string.settings_db_label_vibration)
    val vibrationSetting = viewModel.getSettingValue(vibrationSettingDBLabel).collectAsStateWithLifecycle(initialValue = Constants.SETTING_VIBRATION_DEFAULT).value
    val targetScoreSettingDBLabel = context.getString(R.string.settings_db_label_target_score)
    val targetScoreSetting = viewModel.getSettingValue(targetScoreSettingDBLabel).collectAsStateWithLifecycle(initialValue = Constants.SETTING_TARGET_SCORE_DEFAULT).value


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
                    isChecked = soundSetting.toBoolean(),
                    onCheckedChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_sound), it.toString())
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap
                )

                // vibration switch
                SettingsOptionSwitch(
                    label = context.getString(R.string.settings_label_switch_vibration),
                    isChecked = vibrationSetting.toBoolean(),
                    onCheckedChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_vibration), it.toString())
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap
                )

                // target score setting
                SettingsOptionPicker(
                    label = context.getString(R.string.settings_label_target_score),
                    value = if (targetScoreSetting.toIntOrNull() != null) targetScoreSetting.toInt() else 2048,
                    onValueChange = {
                        viewModel.saveSetting(context.getString(R.string.settings_db_label_target_score), it.toString())
                    },
                    background = SettingsOptionOverlay,
                    horizontalPadding = rowHorizontalPadding,
                    verticalMargin = rowVerticalGap,
                    options = allowedTargetScores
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
