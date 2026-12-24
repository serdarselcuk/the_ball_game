package com.allfreeapps.theballgame.viewModels

import androidx.lifecycle.viewModelScope
import com.allfreeapps.theballgame.di.IoDispatcher
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.model.entities.Score
import com.allfreeapps.theballgame.service.ScoreRepository
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.utils.SoundPlayerManager
import com.allfreeapps.theballgame.utils.Vibrator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class GameOverScreenViewModel @Inject constructor(
    private val scoreRepository: ScoreRepository,
    vibrator: Vibrator,
    soundPlayerManager: SoundPlayerManager,
    appLogger: AppLogger,
    settingsRepository: SettingsRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BaseViewModel(
    soundPlayerManager = soundPlayerManager,
    vibrator = vibrator,
    settingsRepository = settingsRepository,
    appLogger = appLogger
) {
    companion object {
        private const val TAG = "GameOverScreenViewModel"
    }

    fun saveScoreClicked(userName: String, score: Int) {
        playClickSound()
        val trimmedName = userName.trim()
        if (trimmedName.isEmpty()) return

        viewModelScope.launch(ioDispatcher) {
            try {
                scoreRepository.insertScore(
                    Score(
                        id = null,
                        firstName = trimmedName,
                        lastName = "",
                        score = score,
                        date = Date()
                    )
                )
            } catch (e: Exception) {
                appLogger.e(TAG, "Failed to save score", e)
            }
        }
    }

    fun skipClicked() {
        playClickSound()
    }
}
