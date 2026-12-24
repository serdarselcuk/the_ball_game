package com.allfreeapps.theballgame.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.utils.Constants
import com.allfreeapps.theballgame.utils.Markers

private val BOARD_PADDING = 2.dp
private val CELL_INNER_PADDING = 6.dp

@Composable
fun Board(
    modifier: Modifier = Modifier,
    board: List<BallCell>,
    gameSpeed: Int = 50,
    selectedBallIndex: Int? = null,
    onBallAnimationFinished: (Int, Markers) -> Unit,
    onCellClick: (Int) -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.secondary
    val cellBorder = remember(borderColor) { BorderStroke(width = 1.dp, color = borderColor) }

    BoxWithConstraints(
        modifier = modifier.padding(BOARD_PADDING),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val availableSideDp = min(maxWidth, maxHeight)
        val cellSizePx = remember(availableSideDp, density) {
            with(density) { (availableSideDp.toPx() / Constants.GRID_SIZE).toInt().coerceAtLeast(1) }
        }
        val ballMaxSizeDp = remember(cellSizePx, density) {
            with(density) { (cellSizePx.toDp() - (CELL_INNER_PADDING * 2)).coerceAtLeast(4.dp) }
        }

        Layout(
            content = {
                board.forEachIndexed { index, cell ->
                    Cell(
                        index = index,
                        cell = cell,
                        isSelected = selectedBallIndex == index,
                        gameSpeed = gameSpeed,
                        ballMaxSize = ballMaxSizeDp,
                        borderStroke = cellBorder,
                        onCellClick = onCellClick,
                        onBallAnimationFinished = onBallAnimationFinished
                    )
                }
            },
            measurePolicy = { measurables, constraints ->
                val cellConstraints = Constraints.fixed(cellSizePx, cellSizePx)
                val placeables = measurables.map { it.measure(cellConstraints) }

                val totalSidePx = Constants.GRID_SIZE * cellSizePx
                val finalWidth = totalSidePx.coerceIn(constraints.minWidth, constraints.maxWidth)
                val finalHeight = totalSidePx.coerceIn(constraints.minHeight, constraints.maxHeight)

                layout(finalWidth, finalHeight) {
                    var currentX = 0
                    var currentY = 0
                    placeables.forEachIndexed { index, placeable ->
                        placeable.placeRelative(currentX, currentY)
                        currentX += cellSizePx
                        if ((index + 1) % Constants.GRID_SIZE == 0) {
                            currentX = 0
                            currentY += cellSizePx
                        }
                    }
                }
            }
        )
    }
}

@Composable
@Preview(
    showBackground = true,
    name = "Board Portrait",
    device = "id:pixel_9_pro_xl"
)
fun BoardPreviewOnPortrait() {
    val sampleBoard = List(Constants.MAX_BALL_COUNT) { index ->
        when (index) {
            2 -> BallCell(color = 1)
            21 -> BallCell(color = 2)
            32 -> BallCell(color = 3)
            42 -> BallCell(color = 4)
            else -> BallCell()
        }
    }
    Board(
        modifier = Modifier.fillMaxSize(),
        board = sampleBoard,
        gameSpeed = 50,
        selectedBallIndex = 32,
        onBallAnimationFinished = { _, _ -> },
        onCellClick = {}
    )
}
