package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.GameText
import com.allfreeapps.theballgame.viewModels.SettingsViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    modifier: Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    onBackClicked: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()

    Column(
        modifier = modifier
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.Start) {
            BackButton(onClick = onBackClicked)
            GameText(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .align(Alignment.CenterVertically),
                text = stringResource(R.string.game_settings),
                style = typography.headlineMedium
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = colorScheme.secondary),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GameText(
                modifier = Modifier.padding(8.dp),
                text = stringResource(R.string.theme),
                style = typography.headlineSmall
            )

            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameText(text = stringResource(R.string.use_system))
                    Checkbox(
                        checked = settings.systemTheme,
                        onCheckedChange = viewModel::setSystemDefaultMode
                    )
                }

                SettingsToggle(
                    label = stringResource(R.string.settings_light),
                    secondaryLabel = stringResource(R.string.settings_dark),
                    checked = if (settings.systemTheme) isSystemInDarkTheme() else settings.darkTheme,
                    onCheckedChange = viewModel::setDarkTheme,
                    enabled = !settings.systemTheme
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsToggle(
                label = stringResource(R.string.mute_on_start),
                checked = settings.isMuteOnStart,
                onCheckedChange = viewModel::setIsMuteOnStart
            )

            SettingsToggle(
                label = stringResource(R.string.vibration),
                checked = settings.isVibrationTurnedOn,
                onCheckedChange = viewModel::setVibrationTurnedOn
            )
        }

        SettingsLevelControl(
            label = stringResource(R.string.game_speed),
            value = settings.speed,
            onValueChangeFinished = viewModel::setSpeed
        )

        SettingsLevelControl(
            label = stringResource(R.string.master_volume),
            value = settings.masterVolume,
            onValueChangeFinished = viewModel::setVolume
        )

        SettingsLevelControl(
            label = stringResource(R.string.click_volume),
            value = settings.clickVolume,
            onValueChangeFinished = viewModel::setClickVolume
        )

        SettingsLevelControl(
            label = stringResource(R.string.bubble_select_volume),
            value = settings.bubbleSelectVolume,
            onValueChangeFinished = viewModel::setBubbleSelectVolume
        )

        SettingsLevelControl(
            label = stringResource(R.string.bubble_explode_volume),
            value = settings.bubbleExplodeVolume,
            onValueChangeFinished = viewModel::setBubbleExplodeVolume
        )

        SettingsLevelControl(
            label = stringResource(R.string.empty_cell_volume),
            value = settings.tappingVolume,
            onValueChangeFinished = viewModel::setTappingVolume
        )

        SettingsLevelControl(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .fillMaxWidth(),
            label = stringResource(R.string.ball_movement_volume),
            value = settings.hissVolume,
            onValueChangeFinished = viewModel::setHissVolume
        )
    }
}

@Composable
fun SettingsToggle(
    label: String,
    secondaryLabel: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val fullColor = colorScheme.onPrimary
        val disabledColor = colorScheme.onPrimary.copy(alpha = 0.38f)
        GameText(
            text = label,
            modifier = Modifier.padding(end = 8.dp),
            color = if (checked == (secondaryLabel == null)) fullColor else disabledColor
        )

        Switch(
            modifier = Modifier.padding(horizontal = 8.dp),
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colorScheme.outline,
                checkedTrackColor = colorScheme.primaryContainer,
                uncheckedThumbColor = colorScheme.primary,
                uncheckedTrackColor = colorScheme.surfaceVariant,
                disabledCheckedThumbColor = colorScheme.onSurface.copy(alpha = 0.12f),
                disabledCheckedTrackColor = colorScheme.onSurface.copy(alpha = 0.12f)
            )
        )

        if (secondaryLabel != null) {
            GameText(
                text = secondaryLabel,
                modifier = Modifier.padding(end = 8.dp),
                color = if (checked) fullColor else disabledColor
            )
        }
    }
}

@Composable
fun SettingsLevelControl(
    modifier: Modifier = Modifier,
    label: String,
    value: Int,
    onValueChangeFinished: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f
) {
    var sliderPosition by remember(value) { mutableFloatStateOf(value.toFloat()) }

    Row(
        modifier = modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        GameText(
            modifier = Modifier
                .padding(start = 4.dp)
                .weight(1f),
            text = label
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(3f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Slider(
                value = sliderPosition,
                onValueChange = { sliderPosition = it },
                onValueChangeFinished = { onValueChangeFinished(sliderPosition) },
                valueRange = valueRange,
                modifier = Modifier.weight(5f)
            )

            GameText(
                modifier = Modifier.weight(1f),
                text = "${sliderPosition.roundToInt()}%"
            )
        }
    }
}
