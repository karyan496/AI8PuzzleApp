package com.example.ai8puzzle.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai8puzzle.engine.AStarSolver
import com.example.ai8puzzle.engine.PuzzleEngine
import com.example.ai8puzzle.engine.PuzzleState
import com.example.ai8puzzle.model.HintResult
import com.example.ai8puzzle.model.Move
import com.example.ai8puzzle.utils.PuzzleGenerator
import com.example.ai8puzzle.utils.TimerManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GameUiState(
    val puzzleState: PuzzleState = PuzzleEngine.createInitialState(),
    val moveCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val isAiAssistActive: Boolean = false,
    val isAiThinking: Boolean = false,      // true while A* runs in background
    val hints: List<HintResult> = emptyList(),
    val bestHintMove: Move? = null,
    val isGameSolved: Boolean = false,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

enum class Difficulty { EASY, MEDIUM, HARD }

class GameViewModel : ViewModel() {

    var uiState by mutableStateOf(GameUiState())
        private set

    private val timerManager = TimerManager { seconds ->
        uiState = uiState.copy(elapsedSeconds = seconds)
    }

    // Full optimal move sequence computed by A*; index 0 = next move to make
    private var aiPlan: List<Move> = emptyList()
    private var solverJob: Job? = null

    // ── New Game ─────────────────────────────────────────────────────────────

    fun newGame(difficulty: Difficulty = Difficulty.MEDIUM) {
        solverJob?.cancel()
        timerManager.reset()

        val board = when (difficulty) {
            Difficulty.EASY   -> PuzzleGenerator.generateEasyBoard()
            Difficulty.MEDIUM -> PuzzleGenerator.generateMediumBoard()
            Difficulty.HARD   -> PuzzleGenerator.generateHardBoard()
        }

        val newState = PuzzleState(board = board, g = 0)
        aiPlan = emptyList()

        uiState = GameUiState(
            puzzleState = newState,
            difficulty = difficulty,
            isGameSolved = false,
            isAiAssistActive = false
        )

        timerManager.start()
    }

    // ── Player swipe / move ──────────────────────────────────────────────────

    fun onSwipe(move: Move) = moveTile(move)

    fun moveTile(move: Move) {
        if (uiState.isGameSolved) return

        val currentState = uiState.puzzleState
        val validMoves = PuzzleEngine.getValidMoves(currentState)
        if (move !in validMoves) return

        val newMoveCount = uiState.moveCount + 1
        val newState = PuzzleEngine.applyMove(currentState, move)
                           .copy(g = newMoveCount, lastMove = move)

        val isSolved = PuzzleEngine.isGoal(newState)
        if (isSolved) {
            timerManager.stop()
            aiPlan = emptyList()
            uiState = uiState.copy(
                puzzleState = newState,
                moveCount   = newMoveCount,
                isGameSolved = true,
                isAiAssistActive = false,
                hints = emptyList(),
                bestHintMove = null
            )
            return
        }

        if (uiState.isAiAssistActive) {
            // Check if the player followed the plan
            if (aiPlan.isNotEmpty() && aiPlan.first() == move) {
                // On-plan: advance by one step, no need to recompute
                aiPlan = aiPlan.drop(1)
                uiState = uiState.copy(
                    puzzleState  = newState,
                    moveCount    = newMoveCount,
                    hints        = hintsFromPlan(aiPlan, newState, newMoveCount),
                    bestHintMove = aiPlan.firstOrNull()
                )
            } else {
                // Off-plan: player deviated — recompute A* from the new state
                uiState = uiState.copy(
                    puzzleState   = newState,
                    moveCount     = newMoveCount,
                    isAiThinking  = true,
                    hints         = emptyList(),
                    bestHintMove  = null
                )
                runSolver(newState)
            }
        } else {
            uiState = uiState.copy(
                puzzleState = newState,
                moveCount   = newMoveCount
            )
        }
    }

    // ── AI Assist toggle ──────────────────────────────────────────────────────

    fun toggleAiAssist() {
        if (uiState.isAiAssistActive) {
            solverJob?.cancel()
            aiPlan = emptyList()
            uiState = uiState.copy(
                isAiAssistActive = false,
                isAiThinking     = false,
                hints            = emptyList(),
                bestHintMove     = null
            )
        } else {
            uiState = uiState.copy(
                isAiAssistActive = true,
                isAiThinking     = true,
                hints            = emptyList(),
                bestHintMove     = null
            )
            runSolver(uiState.puzzleState)
        }
    }

    fun applyHintMove(move: Move) = moveTile(move)

    // ── A* solver ─────────────────────────────────────────────────────────────

    /**
     * Run A* on a background thread.
     * On completion, store the plan and update hints.
     */
    private fun runSolver(state: PuzzleState) {
        solverJob?.cancel()
        solverJob = viewModelScope.launch {
            val plan = withContext(Dispatchers.Default) {
                AStarSolver.solve(state.board)
            }

            aiPlan = plan ?: emptyList()

            uiState = uiState.copy(
                isAiThinking = false,
                hints        = hintsFromPlan(aiPlan, uiState.puzzleState, uiState.moveCount),
                bestHintMove = aiPlan.firstOrNull()
            )
        }
    }

    /**
     * Convert the A* plan into HintResult objects for the UI.
     *
     * The best hint is always the FIRST move of the plan.
     * We also surface all other currently-valid moves with their true A* f scores,
     * so the UI can show why non-optimal moves are worse.
     */
    private fun hintsFromPlan(
        plan: List<Move>,
        state: PuzzleState,
        moveCount: Int
    ): List<HintResult> {
        if (plan.isEmpty()) return emptyList()

        val validMoves = PuzzleEngine.getValidMoves(state)
        val blankIndex = state.getBlankIndex()

        return validMoves.map { move ->
            val newBoard = state.board.toMutableList()
            val targetIdx = com.example.ai8puzzle.engine.MoveGenerator.getTargetIndex(blankIndex, move)
            newBoard[blankIndex] = newBoard[targetIdx]
            newBoard[targetIdx] = 0

            val g = moveCount + 1
            val h = com.example.ai8puzzle.engine.Heuristic.calculateManhattan(newBoard)
            HintResult(move = move, g = g, h = h, f = g + h, resultingBoard = newBoard)
        }.sortedWith(compareBy(
            // Plan's first move sorts first; then by f score
            { if (it.move == plan.first()) 0 else 1 },
            { it.f }
        ))
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    fun shuffleBoard() = newGame(uiState.difficulty)
    fun resetGame()    = newGame(uiState.difficulty)

    fun formatTime(): String = timerManager.formatTime(uiState.elapsedSeconds)

    override fun onCleared() {
        super.onCleared()
        timerManager.stop()
    }
}
