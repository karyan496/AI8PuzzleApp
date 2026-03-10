package com.example.ai8puzzle.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun PuzzleTile(
    value: Int,
    isBlank: Boolean,
    isMovable: Boolean,
    isBestHint: Boolean = false,
    isHinted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .then(
                if (isBlank) Modifier
                    .clip(tileShape)
                    .background(TileBlank)
                else Modifier
                    .shadow(
                        elevation = if (isBestHint) 12.dp else if (isMovable) 6.dp else 4.dp,
                        shape = tileShape,
                        ambientColor = if (isBestHint) HintBest else PrimaryBlue,
                        spotColor   = if (isBestHint) HintBest else PrimaryBlue
                    )
                    .clip(tileShape)
                    .background(
                        brush = when {
                            isBestHint -> Brush.verticalGradient(listOf(HintBest, Color(0xFF00A844)))
                            isHinted   -> Brush.verticalGradient(listOf(HintWorse, Color(0xFFE65100)))
                            isMovable  -> Brush.verticalGradient(listOf(PrimaryBlueLight, PrimaryBlue))
                            else       -> Brush.verticalGradient(listOf(BackgroundSurface, BackgroundCard))
                        }
                    )
                    .border(
                        width = if (isBestHint) 2.dp else 1.dp,
                        color = when {
                            isBestHint -> HintBest
                            isHinted   -> HintWorse
                            isMovable  -> PrimaryBlueLight.copy(alpha = 0.6f)
                            else       -> BoardBorder
                        },
                        shape = tileShape
                    )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!isBlank) {
            Text(
                text = value.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
