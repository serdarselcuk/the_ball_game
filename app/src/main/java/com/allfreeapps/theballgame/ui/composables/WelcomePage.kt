package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.AnimatedBallButton
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.AnimatedWelcomingBall
import com.allfreeapps.theballgame.utils.toBallColor
import com.allfreeapps.theballgame.viewModels.WelcomeScreenViewModel
import kotlin.math.roundToInt

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    viewModel: WelcomeScreenViewModel = hiltViewModel(),
    onSettingsClicked: () -> Unit = {},
    onStartButtonClicked: () -> Unit = {}
) {
    val isMuted by viewModel.isMuted.collectAsState()
    val welcomingBalls by viewModel.welcomingBallList.collectAsState()
    var buttonCreationCompleted by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            content = listOf(
                {
                    MuteButton(
                        isMuted = isMuted,
                        onToggleMute = viewModel::toggleMute
                    )
                },
                {
                    SettingsButton(
                        modifier = Modifier.width(50.dp),
                        onClick = {
                            viewModel.playClickSound()
                            onSettingsClicked()
                        }
                    )
                }
            )
        )

        StartButton(
            initiateAnimatingForBoard = { buttonCreationCompleted = true },
            onStartButtonClicked = onStartButtonClicked
        )

        WelcomingBoard(
            modifier = Modifier.fillMaxSize(),
            ballList = welcomingBalls,
            initiateAnimatingForBoard = buttonCreationCompleted,
            onBoundsChanged = viewModel::updateBoardBounds,
            onBallAnimationCompleted = viewModel::changeBall
        )
    }
}

@Composable
fun StartButton(
    modifier: Modifier = Modifier,
    initiateAnimatingForBoard: () -> Unit = {},
    onStartButtonClicked: () -> Unit = {}
) {
    AnimatedBallButton(
        modifier = modifier,
        targetSize = 90.dp,
        animationCompleted = initiateAnimatingForBoard,
        textOnTheBall = stringResource(R.string.start_game),
        onClick = onStartButtonClicked
    )
}

@Composable
fun WelcomingBoard(
    modifier: Modifier,
    ballList: List<WelcomeScreenViewModel.BallData>,
    initiateAnimatingForBoard: Boolean,
    onBoundsChanged: (Float, Float) -> Unit,
    onBallAnimationCompleted: (Long) -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        LaunchedEffect(maxWidth, maxHeight) {
            onBoundsChanged(maxWidth.value, maxHeight.value)
        }

        if (initiateAnimatingForBoard) {
            val density = LocalDensity.current
            ballList.forEach { ballData ->
                key(ballData.id) {
                    val xPx = remember(ballData.offsetXDp, density) {
                        with(density) { ballData.offsetXDp.dp.toPx().roundToInt() }
                    }
                    val yPx = remember(ballData.offsetYDp, density) {
                        with(density) { ballData.offsetYDp.dp.toPx().roundToInt() }
                    }
                    AnimatedWelcomingBall(
                        modifier = Modifier.offset { IntOffset(xPx, yPx) },
                        ballColor = ballData.colorValue.toBallColor(),
                        gameSpeed = ballData.durationMs,
                        targetSize = ballData.targetSizeDp.dp,
                        animationCompleted = { onBallAnimationCompleted(ballData.id) }
                    )
                }
            }
        }
    }
}
