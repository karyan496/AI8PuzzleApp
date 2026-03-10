package com.example.ai8puzzle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ai8puzzle.engine.PuzzleEngine
import com.example.ai8puzzle.engine.PuzzleState
import com.example.ai8puzzle.model.HintResult
import com.example.ai8puzzle.model.Move
import com.example.ai8puzzle.ui.theme.*
import kotlin.math.abs

@Composable
fun PuzzleGrid(
    state: PuzzleState,
    isAiAssistActive: Boolean,
    hints: List<HintResult>,
    bestHintMove: Move?,
    onSwipe: (Move) -> Unit,
    modifier: Modifier = Modifier
) {
    val hintMoves = hints.map { it.move }.toSet()

    // Track pixel size of the grid so we can map a touch position → cell index
    var gridSize by remember { mutableStateOf(IntSize.Zero) }

    // rememberUpdatedState ensures the lambda inside pointerInput(Unit) always
    // sees the latest state + callback without needing to restart the gesture detector
    val stateRef   = rememberUpdatedState(state)
    val onSwipeRef = rememberUpdatedState(onSwipe)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BoardBackground)
            .border(2.dp, BoardBorder, RoundedCornerShape(16.dp))
            .padding(8.dp)
            .onSizeChanged { gridSize = it }
            // One pointerInput on the whole grid — never stale, never misses a tile
            .pointerInput(Unit) {
                var dragStart    = Offset.Zero
                var dragConsumed = false

                detectDragGestures(
                    onDragStart = { offset ->
                        dragStart    = offset
                        dragConsumed = false
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        if (!dragConsumed && gridSize != IntSize.Zero) {
                            val totalX = change.position.x - dragStart.x
                            val totalY = change.position.y - dragStart.y

                            if (abs(totalX) > 12f || abs(totalY) > 12f) {
                                dragConsumed = true

                                // Map drag-start pixel → grid cell
                                val cellW = gridSize.width  / 3f
                                val cellH = gridSize.height / 3f
                                val col   = (dragStart.x / cellW).toInt().coerceIn(0, 2)
                                val row   = (dragStart.y / cellH).toInt().coerceIn(0, 2)
                                val tileIndex = row * 3 + col

                                val cur      = stateRef.value
                                val tileValue = cur.board[tileIndex]
                                val isBlank  = tileValue == 0

                                // Dominant axis → swipe direction
                                val swipeDir = if (abs(totalX) > abs(totalY)) {
                                    if (totalX > 0) Move.RIGHT else Move.LEFT
                                } else {
                                    if (totalY > 0) Move.DOWN else Move.UP
                                }

                                if (isBlank) {
                                    // Swiping the blank cell: direction is blank-centric already
                                    val valid = PuzzleEngine.getValidMoves(cur)
                                    if (swipeDir in valid) onSwipeRef.value(swipeDir)
                                } else {
                                    // Swiping a numbered tile: user swipes the tile toward the blank.
                                    // The engine is blank-centric, so invert the swipe to get
                                    // the engine move (where the blank goes).
                                    val blankMove = when (swipeDir) {
                                        Move.UP    -> Move.DOWN
                                        Move.DOWN  -> Move.UP
                                        Move.LEFT  -> Move.RIGHT
                                        Move.RIGHT -> Move.LEFT
                                    }
                                    val tileMove = PuzzleEngine.isTileAdjacentToBlank(cur, tileIndex)
                                    if (tileMove != null && tileMove == blankMove) {
                                        onSwipeRef.value(tileMove)
                                    }
                                }
                            }
                        }
                    },
                    onDragEnd    = { dragConsumed = false },
                    onDragCancel = { dragConsumed = false }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    for (col in 0 until 3) {
                        val index     = row * 3 + col
                        val value     = state.board[index]
                        val isBlank   = value == 0
                        val tileMove  = if (!isBlank) PuzzleEngine.isTileAdjacentToBlank(state, index) else null
                        val isMovable = tileMove != null
                        val isBestHint = isAiAssistActive && tileMove == bestHintMove
                        val isHinted   = isAiAssistActive && tileMove != null &&
                                         tileMove in hintMoves && tileMove != bestHintMove

                        PuzzleTile(
                            value      = value,
                            isBlank    = isBlank,
                            isMovable  = isMovable,
                            isBestHint = isBestHint,
                            isHinted   = isHinted,
                            modifier   = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
