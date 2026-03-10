package com.example.ai8puzzle.engine

import com.example.ai8puzzle.model.HintResult
import com.example.ai8puzzle.model.Move

object AStarEvaluator {

    fun computeF(state: PuzzleState): Int {
        val h = Heuristic.calculateManhattan(state.board)
        return state.g + h
    }

    fun evaluateSuccessors(currentState: PuzzleState): List<HintResult> {
        val validMoves = MoveGenerator.getValidMoves(currentState)
        val results = mutableListOf<HintResult>()

        // Filter out the reverse of the last move to prevent oscillation loops.
        // e.g. if the player just moved UP, don't suggest DOWN as a hint.
        val lastMove = currentState.lastMove
        val movesToEvaluate = if (lastMove != null) {
            validMoves.filter { move -> !MoveGenerator.isOppositeMove(move, lastMove) }
        } else {
            validMoves
        }

        // If filtering left us with no moves (shouldn't happen on a valid board),
        // fall back to all valid moves to avoid an empty hint list
        val finalMoves = if (movesToEvaluate.isEmpty()) validMoves else movesToEvaluate

        for (move in finalMoves) {
            val newState = applyMove(currentState, move)
            val g = newState.g
            val h = Heuristic.calculateManhattan(newState.board)
            val f = g + h

            results.add(
                HintResult(
                    move = move,
                    g = g,
                    h = h,
                    f = f,
                    resultingBoard = newState.board
                )
            )
        }

        return results.sortedBy { it.f }
    }

    private fun applyMove(state: PuzzleState, move: Move): PuzzleState {
        val blankIndex = state.getBlankIndex()
        val targetIndex = MoveGenerator.getTargetIndex(blankIndex, move)

        val newBoard = state.board.toMutableList()
        newBoard[blankIndex] = newBoard[targetIndex]
        newBoard[targetIndex] = 0

        return PuzzleState(
            board = newBoard,
            g = state.g + 1,
            parent = state,
            lastMove = move
        )
    }
}
