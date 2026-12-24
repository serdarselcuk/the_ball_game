package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.model.GameState
import com.allfreeapps.theballgame.model.GameUiState
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.AnimatedBallButton
import com.allfreeapps.theballgame.utils.Markers

@Composable
fun PortraitView(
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
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(
            modifier = Modifier
                .weight(0.2f)
                .fillMaxWidth(),
            fontSize = 12f,
            content = listOf(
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
            isLandscape = false
        )

        AnimatedBallButton(
            targetSize = 90.dp,
            textOnTheBall = stringResource(
                if (uiState.gameState == GameState.GAME_STARTED) R.string.restart_game
                else R.string.start_game
            ),
            onClick = restartButtonOnClick
        )

        Spacer(Modifier.height(8.dp))

        ComparableScoreLine(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.tertiary),
            score = uiState.score,
            topScore = topScore
        )

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScoreBoard(score = uiState.score)
            FutureBalls(upcomingBalls = uiState.upcomingBalls)
        }

        Spacer(Modifier.height(8.dp))

        Board(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            board = uiState.board,
            gameSpeed = uiState.gameSpeed,
            selectedBallIndex = uiState.selectedBallIndex,
            onBallAnimationFinished = onBallAnimationFinished,
            onCellClick = onCellClick
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PortraitViewPreview() {
    PortraitView(
        modifier = Modifier.fillMaxSize(),
        uiState = GameUiState(
            score = 157,
            upcomingBalls = listOf(1, 2, 3),
            gameState = GameState.GAME_STARTED
        ),
        topScore = 250,
        onSettingsClicked = {},
        playClickSound = {},
        changeSoundStatus = {},
        restartButtonOnClick = {},
        onCellClick = {},
        onBallAnimationFinished = { _, _ -> }
    )
}
