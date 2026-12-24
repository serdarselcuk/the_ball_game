package com.allfreeapps.theballgame.ui.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.utils.Markers
import com.allfreeapps.theballgame.utils.createBallRadialGradient
import com.allfreeapps.theballgame.utils.toBallColor

private const val JUMP_DURATION_MS = 200
private const val BASE_ANIMATION_DURATION_MS = 280
private const val MIN_ANIMATION_DURATION_MS = 60
private const val SHRINK_TARGET_SCALE = 0.05f
private const val EXPAND_TARGET_SCALE = 1.25f
private val BALL_JUMP_HEIGHT = (-5).dp
private val BALL_SHADOW_COLOR = Color(0x40000000)

@Composable
fun AnimatedBall(
    cell: BallCell,
    ballMaxSize: Dp,
    isBallSelected: Boolean,
    gameSpeed: Int,
    onAnimationComplete: (Markers) -> Unit
) {
    if (cell.isEmpty) return

    Ball(
        colorValue = cell.color,
        marker = cell.marker,
        ballSize = ballMaxSize,
        isBallSelected = isBallSelected,
        gameSpeed = gameSpeed,
        onAnimationComplete = onAnimationComplete
    )
}

@Composable
fun Ball(
    colorValue: Int,
    marker: Markers = Markers.BALL_NOT_MARKED,
    ballSize: Dp,
    isBallSelected: Boolean = false,
    gameSpeed: Int = 75,
    onAnimationComplete: (Markers) -> Unit = {}
) {
    val latestOnComplete by rememberUpdatedState(onAnimationComplete)
    val durationMillis = (BASE_ANIMATION_DURATION_MS - (gameSpeed * 2)).coerceAtLeast(MIN_ANIMATION_DURATION_MS)

    val scaleAnimatable = remember { Animatable(0.15f) }

    LaunchedEffect(marker, colorValue) {
        val targetScale = when (marker) {
            Markers.BALL_SHRINKING -> SHRINK_TARGET_SCALE
            Markers.BALL_EXPANSION -> EXPAND_TARGET_SCALE
            Markers.BALL_NOT_MARKED -> 1f
        }
        if (marker == Markers.BALL_NOT_MARKED) {
            scaleAnimatable.snapTo(0.15f)
        }
        scaleAnimatable.animateTo(
            targetValue = targetScale,
            animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing)
        )
        if (marker != Markers.BALL_NOT_MARKED) {
            latestOnComplete(marker)
        }
    }

    val jumpOffsetPx = if (isBallSelected) {
        rememberSelectedJumpOffsetPx()
    } else {
        0f
    }

    val baseColor = remember(colorValue) { colorValue.toBallColor() }

    Spacer(
        modifier = Modifier
            .size(ballSize)
            .graphicsLayer {
                val s = scaleAnimatable.value
                scaleX = s
                scaleY = s
                translationY = jumpOffsetPx
            }
            .drawWithCache {
                val radius = size.minDimension / 2f
                val brush = createBallRadialGradient(
                    sizePx = size.minDimension,
                    baseColor = baseColor
                )
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val shadowOffset = Offset(centerX, centerY + (radius * 0.14f))
                onDrawBehind {
                    drawCircle(
                        color = BALL_SHADOW_COLOR,
                        radius = radius,
                        center = shadowOffset
                    )
                    drawCircle(
                        brush = brush,
                        radius = radius,
                        center = center
                    )
                }
            }
    )
}

@Composable
private fun rememberSelectedJumpOffsetPx(): Float {
    val jumpHeightPx = with(LocalDensity.current) { BALL_JUMP_HEIGHT.toPx() }
    val infiniteTransition = rememberInfiniteTransition(label = "SelectedBallJump")
    val jumpOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = jumpHeightPx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = JUMP_DURATION_MS, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "JumpOffsetPx"
    )
    return jumpOffset
}

@Preview(showBackground = true)
@Composable
fun NewBallPreview() {
    Ball(
        colorValue = 2,
        isBallSelected = true,
        ballSize = 50.dp,
        gameSpeed = 50
    )
}
