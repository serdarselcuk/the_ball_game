package com.allfreeapps.theballgame.viewModels

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.allfreeapps.theballgame.di.DefaultDispatcher
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.utils.SoundPlayerManager
import com.allfreeapps.theballgame.utils.Vibrator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlin.math.abs
import kotlin.random.Random

@HiltViewModel
class WelcomeScreenViewModel @Inject constructor(
    soundPlayerManager: SoundPlayerManager,
    vibrator: Vibrator,
    settingsRepository: SettingsRepository,
    appLogger: AppLogger,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : BaseViewModel(
    soundPlayerManager = soundPlayerManager,
    vibrator = vibrator,
    settingsRepository = settingsRepository,
    appLogger = appLogger
) {
    companion object {
        private const val BALL_COUNT = 5
        private const val MIN_BALL_SIZE_DP = 32f
        private const val MAX_BALL_SIZE_DP = 96f
        private const val MIN_DURATION_MS = 900
        private const val MAX_DURATION_MS = 2200
        private const val MAX_PLACEMENT_ATTEMPTS = 20
    }

    @Immutable
    data class BallData(
        val id: Long,
        val colorValue: Int,
        val targetSizeDp: Float,
        val durationMs: Int,
        val offsetXDp: Float,
        val offsetYDp: Float
    ) {
        fun overlaps(xDp: Float, yDp: Float, sizeDp: Float): Boolean {
            val centerDistX = abs((offsetXDp + targetSizeDp / 2f) - (xDp + sizeDp / 2f))
            val centerDistY = abs((offsetYDp + targetSizeDp / 2f) - (yDp + sizeDp / 2f))
            val minDistance = (targetSizeDp + sizeDp) / 2f
            return centerDistX < minDistance && centerDistY < minDistance
        }
    }

    private val idGenerator = AtomicLong(1L)
    private var hasUserToggledMute = false
    private var boardWidthDp = 0f
    private var boardHeightDp = 0f

    private val _isMuted = MutableStateFlow(settingsRepository.settings.value.isMuteOnStart)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _welcomingBallList = MutableStateFlow<List<BallData>>(emptyList())
    val welcomingBallList: StateFlow<List<BallData>> = _welcomingBallList.asStateFlow()

    override val currentMutedState: Boolean
        get() = _isMuted.value

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                if (!hasUserToggledMute) {
                    _isMuted.value = settings.isMuteOnStart
                }
            }
        }
    }

    fun updateBoardBounds(widthDp: Float, heightDp: Float) {
        if (widthDp <= 0f || heightDp <= 0f) return
        val boundsChanged = abs(boardWidthDp - widthDp) > 1f || abs(boardHeightDp - heightDp) > 1f
        boardWidthDp = widthDp
        boardHeightDp = heightDp

        if (_welcomingBallList.value.isEmpty() || boundsChanged) {
            viewModelScope.launch {
                val generated = withContext(defaultDispatcher) {
                    val result = mutableListOf<BallData>()
                    repeat(BALL_COUNT) {
                        result.add(generateNonOverlappingBall(result, widthDp, heightDp))
                    }
                    result
                }
                _welcomingBallList.value = generated
            }
        }
    }

    fun changeBall(ballId: Long) {
        val width = boardWidthDp
        val height = boardHeightDp
        if (width <= 0f || height <= 0f) return

        viewModelScope.launch {
            val currentList = _welcomingBallList.value
            val index = currentList.indexOfFirst { it.id == ballId }
            if (index == -1) return@launch

            val replacement = withContext(defaultDispatcher) {
                val others = currentList.filterIndexed { i, _ -> i != index }
                generateNonOverlappingBall(others, width, height)
            }

            _welcomingBallList.update { list ->
                val currentIndex = list.indexOfFirst { it.id == ballId }
                if (currentIndex == -1) list
                else list.toMutableList().apply { set(currentIndex, replacement) }
            }
        }
    }

    private fun generateNonOverlappingBall(
        existing: List<BallData>,
        widthDp: Float,
        heightDp: Float
    ): BallData {
        val maxBallSize = minOf(MAX_BALL_SIZE_DP, widthDp * 0.35f, heightDp * 0.35f)
            .coerceAtLeast(MIN_BALL_SIZE_DP)
        val sizeDp = Random.nextFloat() * (maxBallSize - MIN_BALL_SIZE_DP) + MIN_BALL_SIZE_DP
        val maxX = (widthDp - sizeDp).coerceAtLeast(0f)
        val maxY = (heightDp - sizeDp).coerceAtLeast(0f)

        var chosenX = if (maxX > 0f) Random.nextFloat() * maxX else 0f
        var chosenY = if (maxY > 0f) Random.nextFloat() * maxY else 0f

        repeat(MAX_PLACEMENT_ATTEMPTS) {
            val candidateX = if (maxX > 0f) Random.nextFloat() * maxX else 0f
            val candidateY = if (maxY > 0f) Random.nextFloat() * maxY else 0f
            if (existing.none { it.overlaps(candidateX, candidateY, sizeDp) }) {
                chosenX = candidateX
                chosenY = candidateY
                return@repeat
            }
        }

        return BallData(
            id = idGenerator.getAndIncrement(),
            colorValue = Random.nextInt(1, 7),
            targetSizeDp = sizeDp,
            durationMs = Random.nextInt(MIN_DURATION_MS, MAX_DURATION_MS + 1),
            offsetXDp = chosenX,
            offsetYDp = chosenY
        )
    }

    fun toggleMute() {
        hasUserToggledMute = true
        playClickSound()
        _isMuted.update { !it }
    }
}
