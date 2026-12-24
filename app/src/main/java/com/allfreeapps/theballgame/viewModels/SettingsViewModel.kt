package com.allfreeapps.theballgame.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allfreeapps.theballgame.di.IoDispatcher
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.model.AppSettings
import com.allfreeapps.theballgame.service.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val appLogger: AppLogger,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    companion object {
        private const val TAG = "SettingsViewModel"
    }

    val settings: StateFlow<AppSettings> = settingsRepository.settings

    fun setVibrationTurnedOn(enabled: Boolean) = updateSetting("vibration") {
        settingsRepository.setVibrationTurnedOn(enabled)
    }

    fun setVolume(volumeLevel: Float) = updateSetting("masterVolume") {
        settingsRepository.setVolume(volumeLevel)
    }

    fun setIsMuteOnStart(muteOnStart: Boolean) = updateSetting("isMuteOnStart") {
        settingsRepository.setIsMuteOnStart(muteOnStart)
    }

    fun setDarkTheme(darkTheme: Boolean) = updateSetting("darkTheme") {
        settingsRepository.setDarkTheme(darkTheme)
    }

    fun setSystemDefaultMode(useSystemTheme: Boolean) = updateSetting("systemTheme") {
        settingsRepository.setSystemTheme(useSystemTheme)
    }

    fun setSpeed(gameSpeed: Float) = updateSetting("gameSpeed") {
        settingsRepository.setSpeed(gameSpeed)
    }

    fun setClickVolume(clickVolume: Float) = updateSetting("clickVolume") {
        settingsRepository.setClickVolume(clickVolume)
    }

    fun setBubbleSelectVolume(volume: Float) = updateSetting("bubbleSelectVolume") {
        settingsRepository.setBubbleSelectVolume(volume)
    }

    fun setBubbleExplodeVolume(volume: Float) = updateSetting("bubbleExplodeVolume") {
        settingsRepository.setBubbleExplodeVolume(volume)
    }

    fun setTappingVolume(volume: Float) = updateSetting("tappingVolume") {
        settingsRepository.setTappingVolume(volume)
    }

    fun setHissVolume(volume: Float) = updateSetting("hissVolume") {
        settingsRepository.setHissVolume(volume)
    }

    private fun updateSetting(name: String, block: suspend () -> Unit) {
        viewModelScope.launch(ioDispatcher) {
            try {
                block()
            } catch (e: Exception) {
                appLogger.e(TAG, "$name could not be updated", e)
            }
        }
    }
}
