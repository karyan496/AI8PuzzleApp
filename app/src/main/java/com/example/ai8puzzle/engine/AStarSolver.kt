package com.example.ai8puzzle.engine

import com.example.ai8puzzle.model.Move
import java.util.PriorityQueue

/**
 * Full A* solver.
 *
 * Returns the optimal sequence of moves (blank-centric) from [start] to the
 * goal state, or null if the board is unsolvable / too complex.
 *
 * f(n) = g(n) + h(n)
 *   g = moves made so far
 *   h = Manhattan distance heuristic
 */
object AStarSolver {

    private val GOAL = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    data class Node(
        val board: List<Int>,
        val g: Int,
        val h: Int,
        val parent: Node?,
        val move: Move?          // move that produced this node from parent
    ) {
        val f get() = g + h
    }

    fun solve(startBoard: List<Int>): List<Move>? {
        if (startBoard == GOAL) return emptyList()

        // Priority queue ordered by f, then h (prefer states closer to goal)
        val open = PriorityQueue<Node>(compareBy({ it.f }, { it.h }))
        // Visited map: board → best g seen
        val visited = HashMap<List<Int>, Int>()

        val startH = Heuristic.calculateManhattan(startBoard)
        open.add(Node(startBoard, 0, startH, null, null))

        while (open.isNotEmpty()) {
            val current = open.poll() ?: break

            // Skip if we already found a cheaper path to this board
            val prevG = visited[current.board]
            if (prevG != null && prevG <= current.g) continue
            visited[current.board] = current.g

            if (current.board == GOAL) {
                return reconstructPath(current)
            }

            // Safety cap: don't search beyond 50 moves (covers all 8-puzzle cases)
            if (current.g >= 50) continue

            val blankIndex = current.board.indexOf(0)
            for (move in MoveGenerator.getValidMoves(blankIndex)) {
                val targetIndex = MoveGenerator.getTargetIndex(blankIndex, move)
                val newBoard = current.board.toMutableList()
                newBoard[blankIndex] = newBoard[targetIndex]
                newBoard[targetIndex] = 0

                val newG = current.g + 1
                val seenG = visited[newBoard]
                if (seenG != null && seenG <= newG) continue

                val newH = Heuristic.calculateManhattan(newBoard)
                open.add(Node(newBoard, newG, newH, current, move))
            }
        }

        return null // unsolvable
    }

    private fun reconstructPath(goalNode: Node): List<Move> {
        val moves = mutableListOf<Move>()
        var node: Node? = goalNode
        while (node?.move != null) {
            moves.add(node.move)
            node = node.parent
        }
        moves.reverse()
        return moves
    }
}
