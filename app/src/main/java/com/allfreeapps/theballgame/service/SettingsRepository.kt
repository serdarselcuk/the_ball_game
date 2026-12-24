package com.allfreeapps.theballgame.service

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.allfreeapps.theballgame.di.ApplicationScope
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.model.AppSettings
import com.allfreeapps.theballgame.model.entities.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val appLogger: AppLogger,
    @ApplicationScope applicationScope: CoroutineScope
) {
    companion object {
        private const val TAG = "SettingsRepository"
    }

    val settings: StateFlow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                appLogger.e(TAG, "Error reading settings preferences", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            AppSettings(
                isFreshUser = preferences[Settings.IS_A_FRESH_USER] ?: true,
                isVibrationTurnedOn = preferences[Settings.IS_VIBRATION_ON] ?: false,
                isMuteOnStart = preferences[Settings.IS_MUTE_ON_START] ?: false,
                darkTheme = preferences[Settings.DARK_THEME] ?: false,
                systemTheme = preferences[Settings.SYSTEM_THEME] ?: false,
                speed = preferences[Settings.SPEED] ?: 50,
                masterVolume = preferences[Settings.VOLUME] ?: 50,
                hissVolume = preferences[Settings.HISS_VOLUME] ?: 50,
                clickVolume = preferences[Settings.CLICK_VOLUME] ?: 50,
                bubbleSelectVolume = preferences[Settings.BUBBLE_SELECT_VOLUME] ?: 50,
                bubbleExplodeVolume = preferences[Settings.BUBBLE_EXPLODE_VOLUME] ?: 50,
                tappingVolume = preferences[Settings.TAPPING_VOLUME] ?: 50
            )
        }
        .stateIn(
            scope = applicationScope,
            started = SharingStarted.Eagerly,
            initialValue = AppSettings()
        )

    suspend fun setIsAFreshUser(isFreshUser: Boolean) = updatePreference {
        it[Settings.IS_A_FRESH_USER] = isFreshUser
    }

    suspend fun setVibrationTurnedOn(enabled: Boolean) = updatePreference {
        it[Settings.IS_VIBRATION_ON] = enabled
    }

    suspend fun setIsMuteOnStart(muteOnStart: Boolean) = updatePreference {
        it[Settings.IS_MUTE_ON_START] = muteOnStart
    }

    suspend fun setDarkTheme(darkTheme: Boolean) = updatePreference {
        it[Settings.DARK_THEME] = darkTheme
    }

    suspend fun setSystemTheme(useSystemTheme: Boolean) = updatePreference {
        it[Settings.SYSTEM_THEME] = useSystemTheme
    }

    suspend fun setSpeed(gameSpeed: Float) = updatePreference {
        it[Settings.SPEED] = gameSpeed.roundToInt().coerceIn(0, 100)
    }

    suspend fun setVolume(volumeLevel: Float) = updatePreference {
        it[Settings.VOLUME] = volumeLevel.roundToInt().coerceIn(0, 100)
    }

    suspend fun setClickVolume(clickVolume: Float) = updatePreference {
        it[Settings.CLICK_VOLUME] = clickVolume.roundToInt().coerceIn(0, 100)
    }

    suspend fun setBubbleSelectVolume(volume: Float) = updatePreference {
        it[Settings.BUBBLE_SELECT_VOLUME] = volume.roundToInt().coerceIn(0, 100)
    }

    suspend fun setBubbleExplodeVolume(volume: Float) = updatePreference {
        it[Settings.BUBBLE_EXPLODE_VOLUME] = volume.roundToInt().coerceIn(0, 100)
    }

    suspend fun setTappingVolume(volume: Float) = updatePreference {
        it[Settings.TAPPING_VOLUME] = volume.roundToInt().coerceIn(0, 100)
    }

    suspend fun setHissVolume(volume: Float) = updatePreference {
        it[Settings.HISS_VOLUME] = volume.roundToInt().coerceIn(0, 100)
    }

    private suspend fun updatePreference(
        block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit
    ) {
        dataStore.edit(block)
    }
}
