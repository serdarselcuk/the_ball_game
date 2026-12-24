package com.allfreeapps.theballgame.viewModels

import androidx.lifecycle.ViewModel
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.utils.SoundPlayerManager
import com.allfreeapps.theballgame.utils.Vibrator

abstract class BaseViewModel(
    private val soundPlayerManager: SoundPlayerManager,
    private val vibrator: Vibrator,
    protected val settingsRepository: SettingsRepository,
    protected val appLogger: AppLogger
) : ViewModel() {

    protected open val currentMutedState: Boolean
        get() = settingsRepository.settings.value.isMuteOnStart

    fun vibrate(durationMillis: Long) {
        if (settingsRepository.settings.value.isVibrationTurnedOn) {
            vibrator.vibrate(durationMillis)
        }
    }

    fun playClickSound() {
        soundPlayerManager.playClickSound(currentMutedState)
    }

    fun playBubbleExplodeSound() {
        vibrate(BallGameViewModel.REMOVE_BALLS_VIBRATION_DURATION)
        soundPlayerManager.playBubbleExplodeSound(currentMutedState)
    }

    fun playEmptyTapSound() {
        soundPlayerManager.playEmptyTapSound(currentMutedState)
    }

    fun playFilledTapSound() {
        soundPlayerManager.playFilledTapSound(currentMutedState)
    }

    fun playHissSound() {
        soundPlayerManager.playHissSound(currentMutedState)
    }
}
