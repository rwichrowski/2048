package com.diligentia.a2048

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {

    /** Ustawia stan planszy ręcznie do testów (z pominięciem losowości spawnTile). */
    private fun Board.setState(rows: Array<IntArray>) {
        for (r in 0 until size) for (c in 0 until size) cells[r][c] = rows[r][c]
    }

    @Test
    fun slideLeftMergesEqualTiles() {
        val board = Board(4)
        board.setState(
            arrayOf(
                intArrayOf(2, 2, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0)
            )
        )
        board.move(Board.Direction.LEFT)
        assertEquals(4, board.cells[0][0])
        assertEquals(4, board.score)
    }

    @Test
    fun doesNotMergeTwiceInOneMove() {
        val board = Board(4)
        board.setState(
            arrayOf(
                intArrayOf(2, 2, 2, 2),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0)
            )
        )
        board.move(Board.Direction.LEFT)
        // 2,2,2,2 -> 4,4 (nie 8)
        assertEquals(4, board.cells[0][0])
        assertEquals(4, board.cells[0][1])
        assertEquals(8, board.score)
    }

    @Test
    fun moveRightShiftsTilesToEdge() {
        val board = Board(4)
        board.setState(
            arrayOf(
                intArrayOf(0, 2, 0, 4),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0)
            )
        )
        board.move(Board.Direction.RIGHT)
        assertArrayEquals(intArrayOf(0, 0, 2, 4), board.cells[0])
    }

    @Test
    fun gameOverWhenNoMovesPossible() {
        val board = Board(4)
        board.setState(
            arrayOf(
                intArrayOf(2, 4, 2, 4),
                intArrayOf(4, 2, 4, 2),
                intArrayOf(2, 4, 2, 4),
                intArrayOf(4, 2, 4, 2)
            )
        )
        assertFalse(board.canMove())
    }

    @Test
    fun detects2048() {
        val board = Board(4)
        board.setState(
            arrayOf(
                intArrayOf(1024, 1024, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0),
                intArrayOf(0, 0, 0, 0)
            )
        )
        board.move(Board.Direction.LEFT)
        assertTrue(board.hasReached2048())
    }
}
