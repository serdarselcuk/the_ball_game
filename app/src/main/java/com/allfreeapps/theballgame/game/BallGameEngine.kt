package com.allfreeapps.theballgame.game

import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.model.Direction
import com.allfreeapps.theballgame.utils.Constants
import com.allfreeapps.theballgame.utils.Markers
import kotlin.random.Random

class BallGameEngine(
    val gridSize: Int = Constants.GRID_SIZE,
    val ballLimitToRemove: Int = Constants.BALL_LIMIT_TO_REMOVE
) {
    val maxBallCount: Int = gridSize * gridSize

    companion object {
        const val MIN_COLOR = 1
        const val MAX_COLOR = 6
        const val UPCOMING_BALL_COUNT = 3

        private val CARDINAL_MOVEMENTS = listOf(
            Direction.UP,
            Direction.DOWN,
            Direction.LEFT,
            Direction.RIGHT
        )

        private val DIRECTION_PAIRS = listOf(
            Direction.UP to Direction.DOWN,
            Direction.LEFT to Direction.RIGHT,
            Direction.UP_LEFT to Direction.DOWN_RIGHT,
            Direction.UP_RIGHT to Direction.DOWN_LEFT
        )
    }

    fun emptyBoard(): List<BallCell> = List(maxBallCount) { BallCell() }

    fun positionToIndex(row: Int, column: Int): Int = (row * gridSize) + column

    fun isOutOfBounds(row: Int, column: Int): Boolean =
        row !in 0 until gridSize || column !in 0 until gridSize

    fun countActiveBalls(board: List<BallCell>): Int =
        board.count { it.isInteractive }

    fun countOccupiedCells(board: List<BallCell>): Int =
        board.count { !it.isEmpty }

    fun generateUpcomingBalls(
        count: Int = UPCOMING_BALL_COUNT,
        random: Random = Random.Default
    ): List<Int> = List(count) { random.nextInt(MIN_COLOR, MAX_COLOR + 1) }

    fun pickRandomEmptyIndex(
        board: List<BallCell>,
        random: Random = Random.Default
    ): Int? {
        val emptyIndices = ArrayList<Int>(maxBallCount)
        for (i in board.indices) {
            if (board[i].isEmpty) {
                emptyIndices.add(i)
            }
        }
        if (emptyIndices.isEmpty()) return null
        return emptyIndices[random.nextInt(emptyIndices.size)]
    }

    /**
     * Breadth-First Search on the grid using primitive IntArray structures
     * to avoid boxing and HashMap allocations on low-end devices.
     */
    fun findPath(
        board: List<BallCell>,
        startIndex: Int,
        destinationIndex: Int
    ): List<Int>? {
        if (startIndex !in board.indices || destinationIndex !in board.indices) return null
        if (startIndex == destinationIndex) return null
        if (!board[startIndex].isInteractive || !board[destinationIndex].isEmpty) return null

        val visited = BooleanArray(maxBallCount)
        val parent = IntArray(maxBallCount) { -1 }
        val queue = ArrayDeque<Int>(maxBallCount)

        visited[startIndex] = true
        queue.addLast(startIndex)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == destinationIndex) {
                return reconstructPath(parent, startIndex, destinationIndex)
            }

            val row = current / gridSize
            val col = current % gridSize

            for (direction in CARDINAL_MOVEMENTS) {
                val nextRow = row + direction.rowOffset
                val nextCol = col + direction.colOffset
                if (isOutOfBounds(nextRow, nextCol)) continue

                val neighbor = positionToIndex(nextRow, nextCol)
                if (!visited[neighbor] && board[neighbor].isEmpty) {
                    visited[neighbor] = true
                    parent[neighbor] = current
                    queue.addLast(neighbor)
                }
            }
        }
        return null
    }

    private fun reconstructPath(
        parent: IntArray,
        startIndex: Int,
        targetIndex: Int
    ): List<Int> {
        val reversed = ArrayList<Int>()
        var current = targetIndex
        while (current != -1 && current != startIndex) {
            reversed.add(current)
            current = parent[current]
        }
        reversed.add(startIndex)
        reversed.reverse()
        return reversed
    }

    /**
     * Finds all distinct horizontal, vertical, and diagonal series of length >= [ballLimitToRemove]
     * passing through any of [changedIndices].
     */
    fun findMatchingSeries(
        board: List<BallCell>,
        changedIndices: List<Int>
    ): List<Set<Int>> {
        val uniqueSeries = LinkedHashSet<Set<Int>>()

        for (position in changedIndices) {
            if (position !in board.indices) continue
            val startCell = board[position]
            if (!startCell.isInteractive) continue

            val startColor = startCell.color
            val row = position / gridSize
            val col = position % gridSize

            for ((dir1, dir2) in DIRECTION_PAIRS) {
                val series = LinkedHashSet<Int>()
                series.add(position)
                exploreDirection(board, startColor, row, col, dir1, series)
                exploreDirection(board, startColor, row, col, dir2, series)

                if (series.size >= ballLimitToRemove) {
                    uniqueSeries.add(series)
                }
            }
        }

        return uniqueSeries.toList()
    }

    private fun exploreDirection(
        board: List<BallCell>,
        targetColor: Int,
        startRow: Int,
        startCol: Int,
        direction: Direction,
        outSeries: MutableSet<Int>
    ) {
        for (step in 1 until gridSize) {
            val nextRow = startRow + step * direction.rowOffset
            val nextCol = startCol + step * direction.colOffset
            if (isOutOfBounds(nextRow, nextCol)) break

            val index = positionToIndex(nextRow, nextCol)
            val cell = board[index]
            if (cell.isInteractive && cell.color == targetColor) {
                outSeries.add(index)
            } else {
                break
            }
        }
    }

    fun calculateScore(seriesSize: Int): Int {
        if (seriesSize < ballLimitToRemove) return 0
        val baseScore = ballLimitToRemove
        val bonusScore = 2 * (seriesSize - ballLimitToRemove)
        return baseScore + bonusScore
    }

    fun markCells(
        board: List<BallCell>,
        indices: Collection<Int>,
        marker: Markers
    ): List<BallCell> {
        if (indices.isEmpty()) return board
        val mutable = board.toMutableList()
        for (index in indices) {
            if (index in mutable.indices && !mutable[index].isEmpty) {
                mutable[index] = mutable[index].copy(marker = marker)
            }
        }
        return mutable
    }
}
