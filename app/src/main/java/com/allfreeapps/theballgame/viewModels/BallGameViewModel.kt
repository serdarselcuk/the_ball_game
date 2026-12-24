package com.allfreeapps.theballgame.viewModels

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.allfreeapps.theballgame.di.DefaultDispatcher
import com.allfreeapps.theballgame.di.IoDispatcher
import com.allfreeapps.theballgame.game.BallGameEngine
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.model.GameState
import com.allfreeapps.theballgame.model.GameUiState
import com.allfreeapps.theballgame.model.LearningMessage
import com.allfreeapps.theballgame.model.LearningMessages
import com.allfreeapps.theballgame.model.entities.Score
import com.allfreeapps.theballgame.service.ScoreRepository
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.utils.Markers
import com.allfreeapps.theballgame.utils.SoundPlayerManager
import com.allfreeapps.theballgame.utils.Vibrator
import com.allfreeapps.theballgame.utils.shareLogFile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class BallGameViewModel @Inject constructor(
    private val scoreRepository: ScoreRepository,
    settingsRepository: SettingsRepository,
    private val engine: BallGameEngine,
    vibrator: Vibrator,
    soundPlayerManager: SoundPlayerManager,
    appLogger: AppLogger,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BaseViewModel(
    soundPlayerManager = soundPlayerManager,
    vibrator = vibrator,
    settingsRepository = settingsRepository,
    appLogger = appLogger
) {
    companion object {
        const val TAG = "BallGameViewModel"
        const val REMOVE_BALLS_VIBRATION_DURATION = 100L
        const val CLICK_VIBRATION_DURATION = 3L
        const val NO_WAY_TO_MOVE_BALL_VIBRATION_DURATION = 50L
        const val GAME_OVER_VIBRATION_DURATION = 1000L
    }

    private val moveMutex = Mutex()
    private var hasUserToggledMute = false

    private val _uiState = MutableStateFlow(
        GameUiState(
            board = engine.emptyBoard(),
            isMuted = settingsRepository.settings.value.isMuteOnStart,
            gameSpeed = settingsRepository.settings.value.speed,
            isFreshUser = settingsRepository.settings.value.isFreshUser,
            learningMessages = LearningMessages.BEFORE_START
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val allScores: StateFlow<List<Score>> = scoreRepository.getAllScoresFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _gameOverEvent = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val gameOverEvent: SharedFlow<Int> = _gameOverEvent.asSharedFlow()

    override val currentMutedState: Boolean
        get() = _uiState.value.isMuted

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { current ->
                    current.copy(
                        gameSpeed = settings.speed,
                        isFreshUser = settings.isFreshUser,
                        isMuted = if (hasUserToggledMute) current.isMuted else settings.isMuteOnStart
                    )
                }
            }
        }
    }

    fun toggleMute() {
        hasUserToggledMute = true
        _uiState.update { it.copy(isMuted = !it.isMuted) }
    }

    fun restartButtonOnClick() {
        playClickSound()
        val isInitialStart = _uiState.value.gameState == GameState.GAME_NOT_STARTED
        startNewGame(showAfterStartTips = isInitialStart)
    }

    private fun startNewGame(showAfterStartTips: Boolean) {
        viewModelScope.launch {
            moveMutex.withLock {
                val initialSetup = withContext(defaultDispatcher) {
                    val board = engine.emptyBoard().toMutableList()
                    val firstWave = engine.generateUpcomingBalls()
                    val spawnedIndices = mutableListOf<Int>()

                    for (color in firstWave) {
                        val pos = engine.pickRandomEmptyIndex(board) ?: break
                        board[pos] = BallCell(color = color)
                        spawnedIndices.add(pos)
                    }

                    val nextUpcoming = engine.generateUpcomingBalls()
                    val matchedSeries = engine.findMatchingSeries(board, spawnedIndices)
                    val scoreGain = matchedSeries.sumOf { engine.calculateScore(it.size) }
                    val expandIndices = matchedSeries.flatten()
                    val finalBoard = engine.markCells(board, expandIndices, Markers.BALL_EXPANSION)

                    Triple(finalBoard, nextUpcoming, scoreGain)
                }

                _uiState.update { current ->
                    current.copy(
                        board = initialSetup.first,
                        upcomingBalls = initialSetup.second,
                        selectedBallIndex = null,
                        score = initialSetup.third,
                        gameState = GameState.GAME_STARTED,
                        learningMessages = if (showAfterStartTips) {
                            LearningMessages.AFTER_START
                        } else {
                            current.learningMessages
                        }
                    )
                }
            }
        }
    }

    fun onCellClick(index: Int) {
        val snapshot = _uiState.value
        if (snapshot.gameState != GameState.GAME_STARTED) return
        if (index !in snapshot.board.indices) return

        val cell = snapshot.board[index]
        when {
            cell.isEmpty -> handleEmptyCellClick(index)
            cell.isInteractive -> handleBallCellClick(index)
            else -> Unit // Ignore clicks on balls mid-animation
        }
    }

    private fun handleBallCellClick(index: Int) {
        playFilledTapSound()
        vibrate(CLICK_VIBRATION_DURATION)
        _uiState.update { current ->
            val newSelection = if (current.selectedBallIndex == index) null else index
            current.copy(selectedBallIndex = newSelection)
        }
    }

    private fun handleEmptyCellClick(destinationIndex: Int) {
        playEmptyTapSound()
        vibrate(CLICK_VIBRATION_DURATION)

        if (_uiState.value.selectedBallIndex == null) return

        viewModelScope.launch {
            moveMutex.withLock {
                val state = _uiState.value
                val selectedIndex = state.selectedBallIndex ?: return@withLock
                if (state.gameState != GameState.GAME_STARTED) return@withLock

                try {
                    val moveResult = withContext(defaultDispatcher) {
                        computeMove(
                            board = state.board,
                            selectedIndex = selectedIndex,
                            destinationIndex = destinationIndex,
                            upcomingBalls = state.upcomingBalls
                        )
                    }

                    if (moveResult == null) {
                        vibrate(NO_WAY_TO_MOVE_BALL_VIBRATION_DURATION)
                        _uiState.update { it.copy(selectedBallIndex = null) }
                        return@withLock
                    }

                    var finalScoreForGameOver: Int? = null
                    _uiState.update { current ->
                        val updatedBoard = current.board.toMutableList()
                        updatedBoard[destinationIndex] = BallCell(color = moveResult.movedColor)
                        if (!updatedBoard[selectedIndex].isEmpty) {
                            updatedBoard[selectedIndex] = BallCell(
                                color = moveResult.movedColor,
                                marker = Markers.BALL_SHRINKING
                            )
                        }
                        for ((spawnIndex, spawnColor) in moveResult.spawnedBalls) {
                            updatedBoard[spawnIndex] = BallCell(color = spawnColor)
                        }
                        for (expandIndex in moveResult.expandIndices) {
                            if (!updatedBoard[expandIndex].isEmpty) {
                                updatedBoard[expandIndex] = updatedBoard[expandIndex].copy(
                                    marker = Markers.BALL_EXPANSION
                                )
                            }
                        }

                        val newScore = current.score + moveResult.scoreDelta
                        val isGameOver = engine.countActiveBalls(updatedBoard) >= engine.maxBallCount
                        if (isGameOver) {
                            finalScoreForGameOver = newScore
                        }

                        current.copy(
                            board = updatedBoard,
                            upcomingBalls = moveResult.nextUpcomingBalls,
                            selectedBallIndex = null,
                            score = newScore,
                            gameState = if (isGameOver) GameState.GAME_OVER else current.gameState
                        )
                    }

                    finalScoreForGameOver?.let { finalScore ->
                        vibrate(GAME_OVER_VIBRATION_DURATION)
                        _gameOverEvent.tryEmit(finalScore)
                    }
                } catch (e: Exception) {
                    appLogger.e(TAG, "Error processing move to $destinationIndex", e)
                    _uiState.update { it.copy(selectedBallIndex = null) }
                }
            }
        }
    }

    private data class MoveComputation(
        val movedColor: Int,
        val spawnedBalls: List<Pair<Int, Int>>,
        val expandIndices: Set<Int>,
        val nextUpcomingBalls: List<Int>,
        val scoreDelta: Int
    )

    private fun computeMove(
        board: List<BallCell>,
        selectedIndex: Int,
        destinationIndex: Int,
        upcomingBalls: List<Int>,
        random: Random = Random.Default
    ): MoveComputation? {
        val path = engine.findPath(board, selectedIndex, destinationIndex) ?: return null
        if (path.isEmpty()) return null

        val movedColor = board[selectedIndex].color
        val workingBoard = board.toMutableList()
        workingBoard[destinationIndex] = BallCell(color = movedColor)
        workingBoard[selectedIndex] = BallCell(color = movedColor, marker = Markers.BALL_SHRINKING)

        val seriesAfterMove = engine.findMatchingSeries(workingBoard, listOf(destinationIndex))
        if (seriesAfterMove.isNotEmpty()) {
            val scoreDelta = seriesAfterMove.sumOf { engine.calculateScore(it.size) }
            return MoveComputation(
                movedColor = movedColor,
                spawnedBalls = emptyList(),
                expandIndices = seriesAfterMove.flatten().toSet(),
                nextUpcomingBalls = upcomingBalls,
                scoreDelta = scoreDelta
            )
        }

        val spawnedBalls = mutableListOf<Pair<Int, Int>>()
        val spawnedIndices = mutableListOf<Int>()
        for (color in upcomingBalls) {
            val emptyIndex = engine.pickRandomEmptyIndex(workingBoard, random) ?: break
            workingBoard[emptyIndex] = BallCell(color = color)
            spawnedBalls.add(emptyIndex to color)
            spawnedIndices.add(emptyIndex)
        }

        val nextUpcomingBalls = engine.generateUpcomingBalls(random = random)
        val seriesAfterSpawn = engine.findMatchingSeries(workingBoard, spawnedIndices)
        val scoreDelta = seriesAfterSpawn.sumOf { engine.calculateScore(it.size) }

        return MoveComputation(
            movedColor = movedColor,
            spawnedBalls = spawnedBalls,
            expandIndices = seriesAfterSpawn.flatten().toSet(),
            nextUpcomingBalls = nextUpcomingBalls,
            scoreDelta = scoreDelta
        )
    }

    fun onBallAnimationFinished(index: Int, marker: Markers) {
        if (marker == Markers.BALL_NOT_MARKED) return

        var wasRemoved = false
        _uiState.update { current ->
            if (index !in current.board.indices) return@update current
            val cell = current.board[index]
            if (cell.isEmpty || cell.marker != marker) return@update current

            wasRemoved = true
            val updatedBoard = current.board.toMutableList()
            updatedBoard[index] = BallCell()
            current.copy(board = updatedBoard)
        }

        if (wasRemoved) {
            when (marker) {
                Markers.BALL_EXPANSION -> playBubbleExplodeSound()
                Markers.BALL_SHRINKING -> playHissSound()
                Markers.BALL_NOT_MARKED -> Unit
            }
        }
    }

    fun deleteScore(id: Int?) {
        playClickSound()
        viewModelScope.launch(ioDispatcher) {
            try {
                if (id == null) {
                    scoreRepository.deleteAllScores()
                } else {
                    scoreRepository.deleteScore(id)
                }
            } catch (e: Exception) {
                appLogger.e(TAG, "Failed to delete score(s): id=$id", e)
            }
        }
    }

    fun sendLogs(context: Context) {
        shareLogFile(context, appLogger.getLogFile())
    }

    fun setUserAsAFreshUser(isFresh: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            try {
                settingsRepository.setIsAFreshUser(isFresh)
            } catch (e: Exception) {
                appLogger.e(TAG, "Failed to update isFreshUser", e)
            }
        }
    }

    fun showLearningMessages(messages: List<LearningMessage>) {
        _uiState.update { it.copy(learningMessages = messages) }
    }

    fun dismissCurrentLearningMessage() {
        _uiState.update { current ->
            current.copy(learningMessages = current.learningMessages.drop(1))
        }
    }

    fun clearLearningMessages() {
        _uiState.update { it.copy(learningMessages = emptyList()) }
    }
}
