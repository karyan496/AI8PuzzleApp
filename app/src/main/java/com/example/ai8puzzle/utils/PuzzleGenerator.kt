package com.example.ai8puzzle.utils

import com.example.ai8puzzle.engine.MoveGenerator
import com.example.ai8puzzle.engine.PuzzleState
import com.example.ai8puzzle.model.Move

object PuzzleGenerator {

    private val goalBoard = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    fun generateSolvableBoard(shuffleMoves: Int = 150): List<Int> {
        var currentState = PuzzleState(board = goalBoard.toList(), g = 0)
        var lastMove: Move? = null

        repeat(shuffleMoves) {
            val validMoves = MoveGenerator.getValidMoves(currentState)
                .filter { move ->
                    lastMove == null || !MoveGenerator.isOppositeMove(move, lastMove!!)
                }

            val randomMove = validMoves.random()
            val blankIndex = currentState.getBlankIndex()
            val targetIndex = MoveGenerator.getTargetIndex(blankIndex, randomMove)

            val newBoard = currentState.board.toMutableList()
            newBoard[blankIndex] = newBoard[targetIndex]
            newBoard[targetIndex] = 0

            currentState = PuzzleState(board = newBoard, g = 0)
            lastMove = randomMove
        }

        return currentState.board
    }

    fun generateEasyBoard(): List<Int> = generateSolvableBoard(shuffleMoves = 10)

    fun generateMediumBoard(): List<Int> = generateSolvableBoard(shuffleMoves = 50)

    fun generateHardBoard(): List<Int> = generateSolvableBoard(shuffleMoves = 150)
}
