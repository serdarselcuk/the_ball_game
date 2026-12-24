package com.allfreeapps.theballgame

import com.allfreeapps.theballgame.game.BallGameEngine
import com.allfreeapps.theballgame.logger.AppLogger
import com.allfreeapps.theballgame.model.AppSettings
import com.allfreeapps.theballgame.model.GameState
import com.allfreeapps.theballgame.model.LearningMessages
import com.allfreeapps.theballgame.service.ScoreRepository
import com.allfreeapps.theballgame.service.SettingsRepository
import com.allfreeapps.theballgame.utils.Markers
import com.allfreeapps.theballgame.utils.SoundPlayerManager
import com.allfreeapps.theballgame.utils.Vibrator
import com.allfreeapps.theballgame.viewModels.BallGameViewModel
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class BallGameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var scoreRepository: ScoreRepository
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var vibrator: Vibrator
    private lateinit var soundPlayerManager: SoundPlayerManager
    private lateinit var appLogger: AppLogger
    private lateinit var engine: BallGameEngine
    private lateinit var viewModel: BallGameViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        scoreRepository = mock()
        settingsRepository = mock()
        vibrator = mock()
        soundPlayerManager = mock()
        appLogger = mock()
        engine = BallGameEngine(gridSize = 9, ballLimitToRemove = 5)

        whenever(scoreRepository.getAllScoresFlow()).thenReturn(flowOf(emptyList()))
        whenever(settingsRepository.settings).thenReturn(MutableStateFlow(AppSettings()))

        viewModel = BallGameViewModel(
            scoreRepository = scoreRepository,
            settingsRepository = settingsRepository,
            engine = engine,
            vibrator = vibrator,
            soundPlayerManager = soundPlayerManager,
            appLogger = appLogger,
            defaultDispatcher = testDispatcher,
            ioDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun restartButtonOnClick_startsGameAndSpawnsThreeBalls() = runTest {
        viewModel.restartButtonOnClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.gameState).isEqualTo(GameState.GAME_STARTED)
        assertThat(state.board.count { !it.isEmpty }).isEqualTo(3)
        assertThat(state.upcomingBalls).hasSize(3)
        assertThat(state.learningMessages).isEqualTo(LearningMessages.AFTER_START)
    }

    @Test
    fun selectingAndMovingBall_marksOriginShrinkingAndMovesBall() = runTest {
        viewModel.restartButtonOnClick()
        advanceUntilIdle()

        val initialState = viewModel.uiState.value
        val ballIndex = initialState.board.indexOfFirst { it.isInteractive }
        val emptyIndex = initialState.board.indexOfFirst { it.isEmpty }
        val originalColor = initialState.board[ballIndex].color

        viewModel.onCellClick(ballIndex)
        assertThat(viewModel.uiState.value.selectedBallIndex).isEqualTo(ballIndex)

        viewModel.onCellClick(emptyIndex)
        advanceUntilIdle()

        val movedState = viewModel.uiState.value
        assertThat(movedState.selectedBallIndex).isNull()
        assertThat(movedState.board[emptyIndex].color).isEqualTo(originalColor)
        assertThat(movedState.board[ballIndex].marker).isEqualTo(Markers.BALL_SHRINKING)

        viewModel.onBallAnimationFinished(ballIndex, Markers.BALL_SHRINKING)
        assertThat(viewModel.uiState.value.board[ballIndex].isEmpty).isTrue()
        verify(soundPlayerManager).playHissSound(false)
    }

    @Test
    fun dismissingLearningMessages_doesNotMutateStaticMessageLists() = runTest {
        val originalSize = LearningMessages.BEFORE_START.size
        viewModel.dismissCurrentLearningMessage()

        assertThat(viewModel.uiState.value.learningMessages).hasSize(originalSize - 1)
        assertThat(LearningMessages.BEFORE_START).hasSize(originalSize)
    }

    @Test
    fun toggleMute_flipsMuteState() = runTest {
        val initialMuted = viewModel.uiState.value.isMuted
        viewModel.toggleMute()
        assertThat(viewModel.uiState.value.isMuted).isEqualTo(!initialMuted)
    }
}
