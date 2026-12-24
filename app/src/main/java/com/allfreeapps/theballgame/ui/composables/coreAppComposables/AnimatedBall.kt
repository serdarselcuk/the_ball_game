package com.allfreeapps.theballgame.ui.composables.coreAppComposables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.ui.theme.reflectingSunLightColorOnTheBall
import com.allfreeapps.theballgame.utils.createBallRadialGradient

@Composable
fun AnimatedWelcomingBall(
    modifier: Modifier = Modifier,
    ballColor: Color = MaterialTheme.colorScheme.tertiary,
    targetSize: Dp,
    gameSpeed: Int = 1000,
    animationCompleted: () -> Unit = {},
    textOnTheBall: String? = null
) {
    val latestCompleted by rememberUpdatedState(animationCompleted)
    val scale = remember { Animatable(0f) }

    LaunchedEffect(targetSize, gameSpeed) {
        scale.snapTo(0f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = gameSpeed.coerceAtLeast(100),
                easing = LinearOutSlowInEasing
            )
        )
        latestCompleted()
    }

    val highlightColor = reflectingSunLightColorOnTheBall

    Box(
        modifier = modifier
            .size(targetSize)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
                alpha = s.coerceIn(0f, 1f)
            }
            .drawWithCache {
                val brush = createBallRadialGradient(
                    sizePx = size.minDimension,
                    baseColor = ballColor
                )
                val strokeWidth = (size.minDimension / 30f).coerceAtLeast(1f)
                val arcSize = Size(
                    width = (size.width - strokeWidth * 2f).coerceAtLeast(0f),
                    height = (size.height - strokeWidth * 2f).coerceAtLeast(0f)
                )
                val arcStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                onDrawBehind {
                    drawCircle(
                        brush = brush,
                        radius = size.minDimension / 2f,
                        center = center
                    )
                    drawArc(
                        color = highlightColor,
                        startAngle = 210f,
                        sweepAngle = 30f,
                        useCenter = false,
                        topLeft = Offset(strokeWidth, strokeWidth),
                        size = arcSize,
                        style = arcStroke
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        textOnTheBall?.let {
            GameText(
                text = it
                    .replace(" ", "\n")
                    .removeSurrounding("[", "]"),
                color = MaterialTheme.colorScheme.onTertiary,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
