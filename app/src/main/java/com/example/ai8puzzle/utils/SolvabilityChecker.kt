package com.example.ai8puzzle.utils

object SolvabilityChecker {

    fun isSolvable(board: List<Int>): Boolean {
        val tilesOnly = board.filter { it != 0 }
        var inversions = 0

        for (i in tilesOnly.indices) {
            for (j in i + 1 until tilesOnly.size) {
                if (tilesOnly[i] > tilesOnly[j]) {
                    inversions++
                }
            }
        }

        return inversions % 2 == 0
    }
}
