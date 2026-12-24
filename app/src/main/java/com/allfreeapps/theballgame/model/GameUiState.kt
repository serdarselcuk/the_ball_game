package com.allfreeapps.theballgame.model

import androidx.compose.runtime.Immutable
import com.allfreeapps.theballgame.utils.Constants

@Immutable
data class GameUiState(
    val board: List<BallCell> = List(Constants.MAX_BALL_COUNT) { BallCell() },
    val upcomingBalls: List<Int> = emptyList(),
    val selectedBallIndex: Int? = null,
    val score: Int = 0,
    val gameState: GameState = GameState.GAME_NOT_STARTED,
    val isMuted: Boolean = false,
    val gameSpeed: Int = 50,
    val learningMessages: List<LearningMessage> = emptyList(),
    val isFreshUser: Boolean = true
)
