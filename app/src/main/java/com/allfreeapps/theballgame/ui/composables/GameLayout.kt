package com.allfreeapps.theballgame.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.allfreeapps.theballgame.BuildConfig
import com.allfreeapps.theballgame.R
import com.allfreeapps.theballgame.model.LearningMessages
import com.allfreeapps.theballgame.model.entities.Score
import com.allfreeapps.theballgame.viewModels.BallGameViewModel
import kotlin.math.abs

@Composable
fun GameLayout(
    modifier: Modifier,
    viewModel: BallGameViewModel = hiltViewModel(),
    onSettingsClicked: () -> Unit = {},
    gameOver: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val orientation = LocalConfiguration.current.orientation
    val uiState by viewModel.uiState.collectAsState()
    val allScores by viewModel.allScores.collectAsState()
    val topScore = remember(allScores) { allScores.firstOrNull()?.score ?: 1 }

    var scoresTableVisible by remember { mutableStateOf(false) }
    var scoreTableIsFullSize by remember { mutableStateOf(false) }
    var scoreColumnWeight by remember { mutableFloatStateOf(0.15f) }
    var spacerWeight by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(Unit) {
        viewModel.gameOverEvent.collect { finalScore ->
            gameOver(finalScore)
        }
    }

    Column(modifier = modifier) {
        if (!scoreTableIsFullSize) {
            LearnerPopup(
                modifier = Modifier,
                color = Color.LightGray,
                messages = uiState.learningMessages,
                isFreshUser = uiState.isFreshUser,
                onDontShowAgainChanged = { checked ->
                    viewModel.setUserAsAFreshUser(!checked)
                },
                onNextClicked = viewModel::dismissCurrentLearningMessage,
                onDismissAll = viewModel::clearLearningMessages
            )

            val contentModifier = Modifier
                .weight(1f)
                .fillMaxWidth()

            when (orientation) {
                Configuration.ORIENTATION_LANDSCAPE -> {
                    LandscapeView(
                        modifier = contentModifier,
                        uiState = uiState,
                        topScore = topScore,
                        onSettingsClicked = onSettingsClicked,
                        playClickSound = viewModel::playClickSound,
                        changeSoundStatus = viewModel::toggleMute,
                        restartButtonOnClick = viewModel::restartButtonOnClick,
                        onCellClick = viewModel::onCellClick,
                        onBallAnimationFinished = viewModel::onBallAnimationFinished
                    )
                }

                else -> {
                    PortraitView(
                        modifier = contentModifier,
                        uiState = uiState,
                        topScore = topScore,
                        onSettingsClicked = onSettingsClicked,
                        playClickSound = viewModel::playClickSound,
                        changeSoundStatus = viewModel::toggleMute,
                        restartButtonOnClick = viewModel::restartButtonOnClick,
                        onCellClick = viewModel::onCellClick,
                        onBallAnimationFinished = viewModel::onBallAnimationFinished
                    )
                }
            }

            ButtonWithText(
                modifier = Modifier.padding(1.dp),
                buttonText = if (BuildConfig.DEBUG) "Send Logs" else "learn",
                onclick = {
                    if (BuildConfig.DEBUG) {
                        viewModel.sendLogs(context)
                    } else {
                        viewModel.showLearningMessages(LearningMessages.BEFORE_START)
                        viewModel.setUserAsAFreshUser(true)
                    }
                }
            )
        }

        OpenableScoreBoard(
            modifier = Modifier
                .weight(if (scoreTableIsFullSize) 1f else scoreColumnWeight)
                .fillMaxWidth(),
            allScores = allScores,
            spacerWeight = spacerWeight,
            scoresTableVisible = scoresTableVisible,
            onDeleteScore = viewModel::deleteScore,
            onOpenScoreboard = { makeFullSize ->
                scoresTableVisible = true
                scoreColumnWeight = 0.8f
                spacerWeight = 0.05f
                if (makeFullSize) {
                    scoreTableIsFullSize = true
                }
            },
            onCloseScoreboard = {
                scoresTableVisible = false
                scoreTableIsFullSize = false
                scoreColumnWeight = 0.15f
                spacerWeight = 1f
            }
        )
    }
}

@Composable
fun OpenableScoreBoard(
    modifier: Modifier,
    allScores: List<Score>,
    spacerWeight: Float,
    scoresTableVisible: Boolean,
    onDeleteScore: (Int?) -> Unit,
    onOpenScoreboard: (makeFullSize: Boolean) -> Unit,
    onCloseScoreboard: () -> Unit
) {
    val lastGestureTime = remember { mutableLongStateOf(0L) }

    Column(
        modifier = modifier
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        lastGestureTime.longValue = System.currentTimeMillis()
                    },
                    onDragCancel = {
                        lastGestureTime.longValue = System.currentTimeMillis()
                    },
                    onVerticalDrag = { change: PointerInputChange, dragAmount: Float ->
                        change.consume()
                        if (abs(dragAmount) > 20f) {
                            val currentTime = System.currentTimeMillis()
                            if (currentTime - lastGestureTime.longValue < 500L) {
                                return@detectVerticalDragGestures
                            }
                            lastGestureTime.longValue = currentTime
                            if (dragAmount < -20f) {
                                onOpenScoreboard(dragAmount < -45f)
                            } else {
                                onCloseScoreboard()
                            }
                        }
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!scoresTableVisible) {
            Spacer(Modifier.weight(spacerWeight))
        }
        Icon(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            imageVector = if (scoresTableVisible) {
                Icons.Default.KeyboardArrowDown
            } else {
                Icons.Default.KeyboardArrowUp
            },
            contentDescription = stringResource(
                if (scoresTableVisible) R.string.swipe_down_to_close
                else R.string.pull_up_for_scores
            )
        )
        Spacer(Modifier.height(4.dp))
        if (scoresTableVisible) {
            ScoresTable(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                scores = allScores,
                onDeleteClicked = onDeleteScore
            )
        }
    }
}
