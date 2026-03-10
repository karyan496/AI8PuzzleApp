package com.example.ai8puzzle.engine

import com.example.ai8puzzle.model.HintResult
import com.example.ai8puzzle.model.Move

object PuzzleEngine {

    val goalBoard = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    fun createInitialState(): PuzzleState {
        return PuzzleState(board = goalBoard.toList(), g = 0)
    }

    fun getValidMoves(state: PuzzleState): List<Move> {
        return MoveGenerator.getValidMoves(state)
    }

    fun applyMove(state: PuzzleState, move: Move): PuzzleState {
        val validMoves = MoveGenerator.getValidMoves(state)
        if (move !in validMoves) return state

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

    fun generateNextStates(state: PuzzleState): List<PuzzleState> {
        return MoveGenerator.getValidMoves(state).map { move ->
            applyMove(state, move)
        }
    }

    fun calculateHeuristic(board: List<Int>): Int {
        return Heuristic.calculateManhattan(board)
    }

    fun evaluateState(state: PuzzleState): Int {
        return AStarEvaluator.computeF(state)
    }

    fun getHintStates(state: PuzzleState): List<HintResult> {
        return AStarEvaluator.evaluateSuccessors(state)
    }

    fun isGoal(state: PuzzleState): Boolean {
        return state.isGoal()
    }

    fun isTileAdjacentToBlank(state: PuzzleState, tileIndex: Int): Move? {
        val blankIndex = state.getBlankIndex()
        val blankRow = state.getRow(blankIndex)
        val blankCol = state.getCol(blankIndex)
        val tileRow = state.getRow(tileIndex)
        val tileCol = state.getCol(tileIndex)

        return when {
            tileRow == blankRow - 1 && tileCol == blankCol -> Move.UP
            tileRow == blankRow + 1 && tileCol == blankCol -> Move.DOWN
            tileRow == blankRow && tileCol == blankCol - 1 -> Move.LEFT
            tileRow == blankRow && tileCol == blankCol + 1 -> Move.RIGHT
            else -> null
        }
    }
}
