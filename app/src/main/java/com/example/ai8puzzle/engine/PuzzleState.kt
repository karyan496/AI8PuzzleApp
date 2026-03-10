package com.example.ai8puzzle.engine

import com.example.ai8puzzle.model.Move

data class PuzzleState(
    val board: List<Int>,
    val g: Int = 0,
    val parent: PuzzleState? = null,
    val lastMove: Move? = null
) {
    val goalBoard = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    fun isGoal(): Boolean = board == goalBoard

    fun getBlankIndex(): Int = board.indexOf(0)

    fun getRow(index: Int): Int = index / 3

    fun getCol(index: Int): Int = index % 3

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PuzzleState) return false
        return board == other.board
    }

    override fun hashCode(): Int = board.hashCode()
}
