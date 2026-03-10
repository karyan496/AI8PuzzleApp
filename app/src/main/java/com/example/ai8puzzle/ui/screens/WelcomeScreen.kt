package com.example.ai8puzzle.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai8puzzle.ui.theme.*
import com.example.ai8puzzle.viewmodel.Difficulty

@Composable
fun WelcomeScreen(onDifficultySelected: (Difficulty) -> Unit) {

    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }

    // Pulsing animation for the puzzle grid preview
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BackgroundDark, Color(0xFF0D1F3C), BackgroundDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            Spacer(modifier = Modifier.height(48.dp))

            // Animated mini puzzle grid preview
            MiniPuzzlePreview(scale = pulse)

            Spacer(modifier = Modifier.height(28.dp))

            // Title
            Text(
                text = "8-PUZZLE",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                letterSpacing = 6.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "AI Assisted  ·  A* Search",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = AccentCyan,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Choose difficulty label
            Text(
                text = "SELECT DIFFICULTY",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextHint,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Difficulty cards
            DifficultyCard(
                difficulty = Difficulty.EASY,
                title = "EASY",
                subtitle = "~10 moves to solve",
                description = "Perfect for beginners",
                isSelected = selectedDifficulty == Difficulty.EASY,
                accentColor = HintBest,
                onClick = { selectedDifficulty = Difficulty.EASY }
            )

            Spacer(modifier = Modifier.height(12.dp))

            DifficultyCard(
                difficulty = Difficulty.MEDIUM,
                title = "MEDIUM",
                subtitle = "~50 moves to solve",
                description = "A balanced challenge",
                isSelected = selectedDifficulty == Difficulty.MEDIUM,
                accentColor = WarningYellow,
                onClick = { selectedDifficulty = Difficulty.MEDIUM }
            )

            Spacer(modifier = Modifier.height(12.dp))

            DifficultyCard(
                difficulty = Difficulty.HARD,
                title = "HARD",
                subtitle = "~150 moves to solve",
                description = "For expert solvers",
                isSelected = selectedDifficulty == Difficulty.HARD,
                accentColor = ErrorRed,
                onClick = { selectedDifficulty = Difficulty.HARD }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Start button — only active when a difficulty is selected
            AnimatedVisibility(
                visible = selectedDifficulty != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                StartButton(onClick = {
                    selectedDifficulty?.let { onDifficultySelected(it) }
                })
            }

            // Placeholder so layout doesn't jump when button appears
            if (selectedDifficulty == null) {
                Spacer(modifier = Modifier.height(56.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // How to play hint
            Text(
                text = "Swipe tiles to move them · Use AI Assist for hints",
                fontSize = 11.sp,
                color = TextHint,
                textAlign = TextAlign.Center,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MiniPuzzlePreview(scale: Float) {
    val previewBoard = listOf(1, 2, 3, 4, 0, 6, 7, 5, 8)
    val tileSize = 52.dp
    val gap = 4.dp

    Box(
        modifier = Modifier.scale(scale)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            for (row in 0 until 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 0 until 3) {
                        val value = previewBoard[row * 3 + col]
                        val isBlank = value == 0
                        Box(
                            modifier = Modifier
                                .size(tileSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isBlank) TileBlank
                                    else BackgroundSurface
                                )
                                .border(
                                    1.dp,
                                    if (isBlank) BoardBorder
                                    else PrimaryBlueLight.copy(alpha = 0.4f),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isBlank) {
                                Text(
                                    text = value.toString(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DifficultyCard(
    difficulty: Difficulty,
    title: String,
    subtitle: String,
    description: String,
    isSelected: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (isSelected)
                    Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.15f),
                            BackgroundCard
                        )
                    )
                else Brush.horizontalGradient(
                    colors = listOf(BackgroundCard, BackgroundCard)
                )
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else BoardBorder,
                shape = cardShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) accentColor else TextPrimary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = if (isSelected) accentColor else TextHint,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✓ Selected",
                        fontSize = 10.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StartButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(PrimaryBlueLight, PrimaryBlue)
                )
            )
            .border(1.dp, PrimaryBlueLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "START GAME",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            letterSpacing = 3.sp
        )
    }
}


