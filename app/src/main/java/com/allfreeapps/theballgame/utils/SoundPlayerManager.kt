package com.allfreeapps.theballgame.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.di.ApplicationScope
import com.allfreeapps.theballgame.di.IoDispatcher
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.service.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

enum class SoundType(@RawRes val resourceId: Int) {
    DEFAULT_TAP(R.raw.empty_tap),
    BUBBLE_EXPLODE(R.raw.bubble_explode),
    EMPTY_TAP(R.raw.filled_tap),
    FILLED_TAP(R.raw.bubble),
    HISS(R.raw.hissing)
}

@Singleton
class SoundPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val appLogger: AppLogger,
    @ApplicationScope applicationScope: CoroutineScope,
    @IoDispatcher ioDispatcher: CoroutineDispatcher
) {
    companion object {
        private const val TAG = "SoundPlayerManager"
        private const val MAX_STREAMS = 5
    }

    private val soundIds = ConcurrentHashMap<SoundType, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedSoundIds.add(sampleId)
                } else {
                    appLogger.w(TAG, "Failed to load sound sampleId=$sampleId, status=$status")
                }
            }
        }

    init {
        applicationScope.launch(ioDispatcher) {
            SoundType.entries.forEach { soundType ->
                val sampleId = soundPool.load(context.applicationContext, soundType.resourceId, 1)
                soundIds[soundType] = sampleId
            }
        }
    }

    fun playBubbleExplodeSound(isMuted: Boolean) = playSound(isMuted, SoundType.BUBBLE_EXPLODE)

    fun playEmptyTapSound(isMuted: Boolean) = playSound(isMuted, SoundType.EMPTY_TAP)

    fun playFilledTapSound(isMuted: Boolean) = playSound(isMuted, SoundType.FILLED_TAP)

    fun playHissSound(isMuted: Boolean) = playSound(isMuted, SoundType.HISS)

    fun playClickSound(isMuted: Boolean) = playSound(isMuted, SoundType.DEFAULT_TAP)

    fun playSound(isMuted: Boolean, soundType: SoundType = SoundType.DEFAULT_TAP) {
        if (isMuted) return
        val sampleId = soundIds[soundType] ?: return
        if (!loadedSoundIds.contains(sampleId)) return
        val volume = settingsRepository.settings.value.effectiveVolumeFor(soundType)
        if (volume <= 0f) return
        soundPool.play(sampleId, volume, volume, 1, 0, 1f)
    }

    fun releaseAll() {
        loadedSoundIds.clear()
        soundIds.clear()
        soundPool.release()
    }
}
