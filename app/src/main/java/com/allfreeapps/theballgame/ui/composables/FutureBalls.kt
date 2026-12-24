package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.ui.theme.TheBallGameTheme
import com.allfreeapps.theballgame.utils.createBallRadialGradient
import com.allfreeapps.theballgame.utils.toBallColor

private val FUTURE_BALL_SIZE = 24.dp

@Composable
fun FutureBalls(
    upcomingBalls: List<Int>,
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false
) {
    if (isLandscape) {
        Column(
            modifier = modifier.width(25.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FutureBallItems(upcomingBalls)
        }
    } else {
        Row(
            modifier = modifier.height(25.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FutureBallItems(upcomingBalls)
        }
    }
}

@Composable
private fun FutureBallItems(upcomingBalls: List<Int>) {
    upcomingBalls.forEach { ballColorInt ->
        val baseColor = remember(ballColorInt) { ballColorInt.toBallColor() }
        Spacer(
            modifier = Modifier
                .size(FUTURE_BALL_SIZE)
                .drawWithCache {
                    val brush = createBallRadialGradient(
                        sizePx = size.minDimension,
                        baseColor = baseColor
                    )
                    onDrawBehind {
                        drawCircle(
                            brush = brush,
                            radius = size.minDimension / 2f,
                            center = center
                        )
                    }
                }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FutureBallsPreview() {
    TheBallGameTheme {
        FutureBalls(listOf(1, 2, 3))
    }
}
