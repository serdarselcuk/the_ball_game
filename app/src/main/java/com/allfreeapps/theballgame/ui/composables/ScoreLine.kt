package com.allfreeapps.theballgame.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.ui.composables.coreAppComposables.GameText
import com.allfreeapps.theballgame.ui.theme.lineColorScale

@Composable
fun ScoreBoard(modifier: Modifier = Modifier, score: Int) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.secondary)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.onSecondary
            )
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        GameText(
            text = "Score: $score",
            color = MaterialTheme.colorScheme.onSecondary
        )
    }
}

@Composable
fun ComparableScoreLine(
    modifier: Modifier = Modifier,
    score: Int = 0,
    topScore: Int = 1
) {
    val safeTopScore = topScore.coerceAtLeast(1)
    val scoreRatio = remember(score, safeTopScore) {
        (score.toFloat() / safeTopScore.toFloat()).coerceIn(0f, 1f)
    }

    val colorIndex = remember(scoreRatio) {
        (scoreRatio * (lineColorScale.size - 1)).toInt().coerceIn(0, lineColorScale.lastIndex)
    }
    val dynamicColor = lineColorScale[colorIndex]
    val isPortrait = LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE

    val tubeGradient = remember(dynamicColor, isPortrait) {
        val colors = listOf(
            dynamicColor.copy(alpha = 0.4f),
            dynamicColor.copy(alpha = 0.7f),
            dynamicColor,
            dynamicColor,
            dynamicColor.copy(alpha = 0.7f),
            dynamicColor.copy(alpha = 0.4f)
        )
        if (isPortrait) Brush.verticalGradient(colors) else Brush.horizontalGradient(colors)
    }

    val outerBoxModifier = modifier.then(
        if (isPortrait) Modifier.fillMaxWidth().height(16.dp)
        else Modifier.fillMaxHeight().width(16.dp)
    )

    val innerBoxModifier = Modifier
        .background(tubeGradient)
        .then(
            if (isPortrait) {
                Modifier
                    .fillMaxWidth(scoreRatio)
                    .fillMaxHeight()
            } else {
                Modifier
                    .fillMaxHeight(scoreRatio)
                    .fillMaxWidth()
            }
        )
        .border(width = 0.5.dp, color = dynamicColor.copy(alpha = 0.5f))

    Box(
        modifier = outerBoxModifier,
        contentAlignment = if (isPortrait) Alignment.CenterStart else Alignment.BottomStart
    ) {
        if (scoreRatio > 0f) {
            Box(modifier = innerBoxModifier)
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_7_PRO)
@Composable
fun PreviewOfScorelineOnPortrait() {
    ComparableScoreLine(score = 100, topScore = 150)
}
