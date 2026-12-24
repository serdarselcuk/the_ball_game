package com.allfreeapps.theballgame.ui.composables.coreAppComposables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedBallButton(
    modifier: Modifier = Modifier,
    targetSize: Dp = 90.dp,
    onClick: () -> Unit = {},
    animationCompleted: () -> Unit = {},
    textOnTheBall: String? = null
) {
    var showText by remember { mutableStateOf(false) }

    AnimatedWelcomingBall(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        targetSize = targetSize,
        textOnTheBall = if (showText) textOnTheBall else null,
        animationCompleted = {
            showText = true
            animationCompleted()
        }
    )
}
