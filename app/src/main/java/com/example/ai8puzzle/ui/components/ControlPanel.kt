package com.example.ai8puzzle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai8puzzle.ui.theme.*

@Composable
fun ControlPanel(
    isAiAssistActive: Boolean,
    onShuffle: () -> Unit,
    onAiAssist: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionButton(label = "Shuffle", onClick = onShuffle, modifier = Modifier.weight(1f))
        ActionButton(
            label = if (isAiAssistActive) "AI: ON" else "AI Assist",
            onClick = onAiAssist,
            modifier = Modifier.weight(1f),
            isPrimary = true,
            isActive = isAiAssistActive
        )
        ActionButton(label = "Reset", onClick = onReset, modifier = Modifier.weight(1f))
    }
}

@Composable
fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    isActive: Boolean = false
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .shadow(if (isPrimary) 8.dp else 4.dp, shape)
            .clip(shape)
            .background(
                brush = when {
                    isActive  -> Brush.horizontalGradient(listOf(HintBest, Color(0xFF00A844)))
                    isPrimary -> Brush.horizontalGradient(listOf(PrimaryBlueLight, PrimaryBlue))
                    else      -> Brush.verticalGradient(listOf(BackgroundSurface, BackgroundCard))
                }
            )
            .border(
                1.dp,
                when {
                    isActive  -> HintBest
                    isPrimary -> PrimaryBlueLight.copy(alpha = 0.5f)
                    else      -> BoardBorder
                },
                shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}
