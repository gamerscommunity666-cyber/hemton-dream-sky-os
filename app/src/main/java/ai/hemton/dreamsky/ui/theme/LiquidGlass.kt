package ai.hemton.dreamsky.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(28.dp),
    tintAlpha: Float = 0.42f,
    elevation: Dp = 8.dp
): Modifier {
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = (tintAlpha + 0.24f).coerceAtMost(0.88f)),
            Color(0xFFEAF7FF).copy(alpha = tintAlpha),
            Color(0xFFD6EFFF).copy(alpha = (tintAlpha + 0.08f).coerceAtMost(0.85f))
        )
    )

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.35f),
            Color(0xFF9CD8FF).copy(alpha = 0.55f)
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 600f)
    )

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0x331B6CA8),
            spotColor = Color(0x331B6CA8)
        )
        .clip(shape)
        .background(brush = bodyBrush, shape = shape)
        .border(width = 1.15.dp, brush = rimBrush, shape = shape)
        .drawWithContent {
            drawContent()
            // Specular top-edge glass reflection
            val glossHeight = size.height * 0.32f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = glossHeight
                ),
                size = size.copy(height = glossHeight)
            )
        }
}

