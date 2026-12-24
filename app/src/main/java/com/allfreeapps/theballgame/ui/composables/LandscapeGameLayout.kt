package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.model.GameState
import com.allfreeapps.theballgame.model.GameUiState
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.AnimatedBallButton
import com.allfreeapps.theballgame.utils.Markers

@Composable
fun LandscapeView(
    modifier: Modifier = Modifier,
    uiState: GameUiState,
    topScore: Int,
    onSettingsClicked: () -> Unit,
    playClickSound: () -> Unit,
    changeSoundStatus: () -> Unit,
    restartButtonOnClick: () -> Unit,
    onCellClick: (Int) -> Unit,
    onBallAnimationFinished: (Int, Markers) -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Header(
            modifier = Modifier
                .weight(0.3f)
                .fillMaxHeight(),
            fontSize = 12f,
            content = listOf(
                { ScoreBoard(score = uiState.score) },
                {
                    MuteButton(
                        modifier = Modifier.padding(1.dp),
                        isMuted = uiState.isMuted,
                        onToggleMute = changeSoundStatus
                    )
                },
                {
                    SettingsButton(
                        modifier = Modifier
                            .width(50.dp)
                            .padding(1.dp),
                        onClick = {
                            playClickSound()
                            onSettingsClicked()
                        }
                    )
                }
            ),
            isLandscape = true
        )

        Spacer(modifier = Modifier.width(8.dp))

        ComparableScoreLine(
            modifier = Modifier
                .fillMaxHeight()
                .width(13.dp)
                .background(MaterialTheme.colorScheme.tertiary),
            score = uiState.score,
            topScore = topScore
        )

        Board(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            board = uiState.board,
            gameSpeed = uiState.gameSpeed,
            selectedBallIndex = uiState.selectedBallIndex,
            onBallAnimationFinished = onBallAnimationFinished,
            onCellClick = onCellClick
        )

        Spacer(modifier = Modifier.width(8.dp))

        FutureBalls(
            modifier = Modifier.weight(0.15f),
            upcomingBalls = uiState.upcomingBalls,
            isLandscape = true
        )

        Column(
            modifier = Modifier.weight(0.35f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedBallButton(
                modifier = Modifier.padding(1.dp),
                targetSize = 90.dp,
                textOnTheBall = stringResource(
                    if (uiState.gameState == GameState.GAME_STARTED) R.string.restart_game
                    else R.string.start_game
                ),
                onClick = restartButtonOnClick
            )
        }
    }
}
