package com.allfreeapps.theballgame.model

import androidx.compose.runtime.Immutable
import com.allfreeapps.theballgame.utils.SoundType

@Immutable
data class AppSettings(
    val isFreshUser: Boolean = true,
    val isVibrationTurnedOn: Boolean = false,
    val isMuteOnStart: Boolean = false,
    val darkTheme: Boolean = false,
    val systemTheme: Boolean = false,
    val speed: Int = 50,
    val masterVolume: Int = 50,
    val hissVolume: Int = 50,
    val clickVolume: Int = 50,
    val bubbleSelectVolume: Int = 50,
    val bubbleExplodeVolume: Int = 50,
    val tappingVolume: Int = 50
) {
    fun effectiveVolumeFor(soundType: SoundType): Float {
        val channelVolume = when (soundType) {
            SoundType.DEFAULT_TAP -> clickVolume
            SoundType.BUBBLE_EXPLODE -> bubbleExplodeVolume
            SoundType.EMPTY_TAP -> tappingVolume
            SoundType.FILLED_TAP -> bubbleSelectVolume
            SoundType.HISS -> hissVolume
        }
        return ((channelVolume / 100f) * (masterVolume / 100f)).coerceIn(0f, 1f)
    }
}
