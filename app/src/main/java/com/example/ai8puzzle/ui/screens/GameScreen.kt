package com.example.ai8puzzle.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai8puzzle.model.HintResult
import com.example.ai8puzzle.model.Move
import com.example.ai8puzzle.ui.components.ControlPanel
import com.example.ai8puzzle.ui.components.PuzzleGrid
import com.example.ai8puzzle.ui.theme.*
import com.example.ai8puzzle.viewmodel.Difficulty
import com.example.ai8puzzle.viewmodel.GameViewModel

@Composable
fun GameScreen(
    difficulty: Difficulty,
    onBackToMenu: () -> Unit,
    viewModel: GameViewModel = viewModel()
) {
    val state = viewModel.uiState

    // Start game with selected difficulty on first composition
    LaunchedEffect(difficulty) {
        viewModel.newGame(difficulty)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with back button and title
            TopBar(
                difficulty = state.difficulty,
                onBack = onBackToMenu
            )

            // Stats
            StatsRow(
                moveCount = state.moveCount,
                timeFormatted = viewModel.formatTime()
            )

            // Puzzle grid — swipe to move
            PuzzleGrid(
                state = state.puzzleState,
                isAiAssistActive = state.isAiAssistActive,
                hints = state.hints,
                bestHintMove = state.bestHintMove,
                onSwipe = { move -> viewModel.onSwipe(move) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            // "Thinking..." indicator while A* runs
            if (state.isAiAssistActive && state.isAiThinking) {
                Text(
                    text = "🤖 AI thinking...",
                    fontSize = 13.sp,
                    color = AccentCyan,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // AI Hints panel — stays visible while AI mode is ON and plan is ready
            AnimatedVisibility(
                visible = state.isAiAssistActive && state.hints.isNotEmpty() && !state.isAiThinking,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                HintsPanel(
                    hints = state.hints,
                    onMoveSelected = { move -> viewModel.applyHintMove(move) }
                )
            }

            // Controls — no difficulty selector here anymore
            ControlPanel(
                isAiAssistActive = state.isAiAssistActive,
                onShuffle = { viewModel.shuffleBoard() },
                onAiAssist = { viewModel.toggleAiAssist() },
                onReset = { viewModel.resetGame() }
            )
        }

        // Solved overlay
        AnimatedVisibility(
            visible = state.isGameSolved,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            SolvedOverlay(
                moveCount = state.moveCount,
                timeFormatted = viewModel.formatTime(),
                onNewGame = { viewModel.newGame(state.difficulty) },
                onMenu = onBackToMenu
            )
        }
    }
}

@Composable
fun TopBar(difficulty: Difficulty, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BackgroundCard)
                .border(1.dp, BoardBorder, RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "←", fontSize = 18.sp, color = TextPrimary)
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "8-PUZZLE",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                letterSpacing = 3.sp
            )
            Text(
                text = difficulty.name + "  ·  A* Search",
                fontSize = 11.sp,
                color = AccentCyan,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Spacer to balance the back button
        Spacer(modifier = Modifier.size(36.dp))
    }
}

@Composable
fun StatsRow(moveCount: Int, timeFormatted: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(label = "MOVES", value = moveCount.toString(), modifier = Modifier.weight(1f))
        StatCard(label = "TIME", value = timeFormatted, modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BackgroundCard)
            .border(1.dp, BoardBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextHint, letterSpacing = 1.5.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
    }
}

@Composable
fun HintsPanel(hints: List<HintResult>, onMoveSelected: (Move) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BackgroundCard)
            .border(1.dp, PrimaryBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "⭐", fontSize = 14.sp)
            Text(text = "AI ASSIST", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan, letterSpacing = 2.sp)
            Text(text = "f(n) = g(n) + h(n)", fontSize = 10.sp, color = TextHint)
        }
        hints.forEachIndexed { index, hint ->
            HintRow(hint = hint, isBest = index == 0, onSelected = { onMoveSelected(hint.move) })
        }
    }
}

@Composable
fun HintRow(hint: HintResult, isBest: Boolean, onSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isBest) HintBestGlow else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, if (isBest) HintBest else BoardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (isBest) Text(text = "★", fontSize = 13.sp, color = HintBest)
            Text(
                text = hint.move.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isBest) HintBest else TextPrimary
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FValueChip(label = "g", value = hint.g)
            FValueChip(label = "h", value = hint.h)
            FValueChip(label = "f", value = hint.f, highlight = isBest)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isBest) HintBest else BackgroundSurface)
                    .border(1.dp, if (isBest) HintBest else BoardBorder, RoundedCornerShape(6.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelected() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "GO", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (isBest) BackgroundDark else TextSecondary)
            }
        }
    }
}

@Composable
fun FValueChip(label: String, value: Int, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 9.sp, color = TextHint)
        Text(text = value.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = if (highlight) HintBest else TextPrimary)
    }
}

@Composable
fun SolvedOverlay(
    moveCount: Int,
    timeFormatted: String,
    onNewGame: () -> Unit,
    onMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.93f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(BackgroundCard)
                .border(2.dp, HintBest, RoundedCornerShape(24.dp))
                .padding(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "🎉", fontSize = 48.sp)
            Text(text = "PUZZLE SOLVED!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
                color = HintBest, letterSpacing = 2.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "MOVES", fontSize = 10.sp, color = TextHint, letterSpacing = 1.sp)
                    Text(text = moveCount.toString(), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "TIME", fontSize = 10.sp, color = TextHint, letterSpacing = 1.sp)
                    Text(text = timeFormatted, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(PrimaryBlueLight, PrimaryBlue)))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onNewGame() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "PLAY AGAIN", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary, letterSpacing = 2.sp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BackgroundSurface)
                    .border(1.dp, BoardBorder, RoundedCornerShape(14.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onMenu() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "MAIN MENU", fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    color = TextSecondary, letterSpacing = 2.sp)
            }
        }
    }
}
