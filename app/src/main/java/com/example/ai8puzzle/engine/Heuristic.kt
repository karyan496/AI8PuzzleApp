package com.example.ai8puzzle.engine

object Heuristic {

    // Goal positions: tile value -> index in goal board
    // Goal board: [1,2,3,4,5,6,7,8,0]
    private val goalPositions = mapOf(
        1 to 0, 2 to 1, 3 to 2,
        4 to 3, 5 to 4, 6 to 5,
        7 to 6, 8 to 7, 0 to 8
    )

    fun calculateManhattan(board: List<Int>): Int {
        var totalDistance = 0

        for (index in board.indices) {
            val tile = board[index]
            if (tile == 0) continue // skip blank tile

            val goalIndex = goalPositions[tile] ?: continue

            val currentRow = index / 3
            val currentCol = index % 3
            val goalRow = goalIndex / 3
            val goalCol = goalIndex % 3

            totalDistance += Math.abs(currentRow - goalRow) + Math.abs(currentCol - goalCol)
        }

        return totalDistance
    }
}
