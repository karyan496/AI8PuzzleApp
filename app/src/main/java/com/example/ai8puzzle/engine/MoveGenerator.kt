package com.example.ai8puzzle.engine

import com.example.ai8puzzle.model.Move

object MoveGenerator {

    // Overload that takes blankIndex directly (used by AStarSolver)
    fun getValidMoves(blankIndex: Int): List<Move> {
        val row = blankIndex / 3
        val col = blankIndex % 3
        val validMoves = mutableListOf<Move>()
        if (row > 0) validMoves.add(Move.UP)
        if (row < 2) validMoves.add(Move.DOWN)
        if (col > 0) validMoves.add(Move.LEFT)
        if (col < 2) validMoves.add(Move.RIGHT)
        return validMoves
    }

    fun getValidMoves(state: PuzzleState): List<Move> {
        return getValidMoves(state.getBlankIndex())
    }

    fun getTargetIndex(blankIndex: Int, move: Move): Int {
        return when (move) {
            Move.UP    -> blankIndex - 3
            Move.DOWN  -> blankIndex + 3
            Move.LEFT  -> blankIndex - 1
            Move.RIGHT -> blankIndex + 1
        }
    }

    fun isOppositeMove(move1: Move, move2: Move): Boolean {
        return when (move1) {
            Move.UP    -> move2 == Move.DOWN
            Move.DOWN  -> move2 == Move.UP
            Move.LEFT  -> move2 == Move.RIGHT
            Move.RIGHT -> move2 == Move.LEFT
        }
    }
}
