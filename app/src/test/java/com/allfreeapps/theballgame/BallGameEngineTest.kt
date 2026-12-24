package com.allfreeapps.theballgame

import com.allfreeapps.theballgame.game.BallGameEngine
import com.allfreeapps.theballgame.model.BallCell
import com.allfreeapps.theballgame.utils.Markers
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BallGameEngineTest {

    private val engine = BallGameEngine(gridSize = 9, ballLimitToRemove = 5)
    private val testData = TestData()

    @Test
    fun findMatchingSeries_detectsAllDirectionalSeries() {
        val singleSeriesCases = listOf(
            testData.horizontal_Up.take(5),
            testData.vertical_left.take(5),
            testData.down_right_leftUpCorner,
            testData.down_right_rightUpCorner,
            testData.down_right_leftDownCorner,
            testData.down_right_rightDownCorner,
            testData.down_left_leftUpCorner,
            testData.down_left_rightDownCorner,
            testData.down_left_leftDownCorner,
            testData.down_left_rightUpCorner
        )

        singleSeriesCases.forEach { positions ->
            val board = engine.emptyBoard().toMutableList()
            positions.forEach { idx -> board[idx] = BallCell(color = 1) }

            val matched = engine.findMatchingSeries(board, listOf(positions.first()))
            assertThat(matched).hasSize(1)
            assertThat(matched.first()).containsExactlyElementsIn(positions)
        }
    }

    @Test
    fun findMatchingSeries_detectsCrossIntersectionAsTwoDistinctSeries() {
        val board = engine.emptyBoard().toMutableList()
        testData.midCross.forEach { idx -> board[idx] = BallCell(color = 2) }

        val matched = engine.findMatchingSeries(board, listOf(40))
        assertThat(matched).hasSize(2)
        val combined = matched.flatten().toSet()
        assertThat(combined).containsExactlyElementsIn(testData.midCross.toSet())
    }

    @Test
    fun findMatchingSeries_deduplicatesSameLineFromMultipleChangedIndices() {
        val board = engine.emptyBoard().toMutableList()
        val line = listOf(0, 1, 2, 3, 4)
        line.forEach { idx -> board[idx] = BallCell(color = 3) }

        val matched = engine.findMatchingSeries(board, listOf(0, 2, 4))
        assertThat(matched).hasSize(1)
        assertThat(matched.first()).containsExactlyElementsIn(line)
    }

    @Test
    fun findMatchingSeries_ignoresShrinkingOrExpandingBalls() {
        val board = engine.emptyBoard().toMutableList()
        listOf(0, 1, 2, 3).forEach { idx -> board[idx] = BallCell(color = 1) }
        board[4] = BallCell(color = 1, marker = Markers.BALL_SHRINKING)

        val matched = engine.findMatchingSeries(board, listOf(0))
        assertThat(matched).isEmpty()
    }

    @Test
    fun findPath_findsShortestPathAroundObstacles() {
        val board = engine.emptyBoard().toMutableList()
        board[0] = BallCell(color = 1)
        // Wall blocking direct right and down-right except via row 2
        board[1] = BallCell(color = 2)
        board[10] = BallCell(color = 2)

        val path = engine.findPath(board, startIndex = 0, destinationIndex = 2)
        assertThat(path).isNotNull()
        assertThat(path!!.first()).isEqualTo(0)
        assertThat(path.last()).isEqualTo(2)
        assertThat(path).doesNotContain(1)
        assertThat(path).doesNotContain(10)
    }

    @Test
    fun findPath_returnsNullWhenDestinationBlockedOff() {
        val board = engine.emptyBoard().toMutableList()
        board[0] = BallCell(color = 1)
        // Surround cell 0 on its two orthogonal neighbors (1 and 9)
        board[1] = BallCell(color = 2)
        board[9] = BallCell(color = 2)

        val path = engine.findPath(board, startIndex = 0, destinationIndex = 20)
        assertThat(path).isNull()
    }

    @Test
    fun calculateScore_matchesGameScoringRules() {
        assertThat(engine.calculateScore(4)).isEqualTo(0)
        assertThat(engine.calculateScore(5)).isEqualTo(5)
        assertThat(engine.calculateScore(6)).isEqualTo(7)
        assertThat(engine.calculateScore(9)).isEqualTo(13)
    }
}
