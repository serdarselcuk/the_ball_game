package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.utils.Markers

@Composable
fun Cell(
    index: Int,
    cell: BallCell,
    isSelected: Boolean,
    gameSpeed: Int,
    ballMaxSize: Dp,
    borderStroke: BorderStroke,
    onCellClick: (Int) -> Unit,
    onBallAnimationFinished: (Int, Markers) -> Unit,
    modifier: Modifier = Modifier
) {
    val clickHandler = remember(index, onCellClick) { { onCellClick(index) } }
    val animationFinishedHandler = remember(index, onBallAnimationFinished) {
        { marker: Markers -> onBallAnimationFinished(index, marker) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .border(borderStroke)
            .clickable(onClick = clickHandler)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedBall(
            cell = cell,
            ballMaxSize = ballMaxSize,
            isBallSelected = isSelected,
            gameSpeed = gameSpeed,
            onAnimationComplete = animationFinishedHandler
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CellPreview() {
    Box(
        modifier = Modifier.size(64.dp),
        contentAlignment = Alignment.Center
    ) {
        Cell(
            index = 0,
            cell = BallCell(color = 3),
            isSelected = false,
            gameSpeed = 50,
            ballMaxSize = 52.dp,
            borderStroke = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
            onCellClick = {},
            onBallAnimationFinished = { _, _ -> }
        )
    }
}
