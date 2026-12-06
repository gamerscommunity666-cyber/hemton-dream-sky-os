package ai.hemton.dreamsky.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ai.hemton.dreamsky.ui.theme.OrbCoreCyan
import ai.hemton.dreamsky.ui.theme.OrbDeepBlue
import ai.hemton.dreamsky.ui.theme.SkyInkPrimary
import ai.hemton.dreamsky.ui.theme.SkyInkSecondary
import ai.hemton.dreamsky.ui.theme.liquidGlass
import kotlin.math.roundToInt

@Composable
fun FloatingHemtonOrb(
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val orbSizeDp = 56.dp
        val orbSizePx = with(density) { orbSizeDp.toPx() }
        val edgeMarginPx = with(density) { 16.dp.toPx() }
        val topSafePx = with(density) { 48.dp.toPx() }
        val bottomSafePx = with(density) { 116.dp.toPx() }

        val maxX = (constraints.maxWidth.toFloat() - orbSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
        val maxY = (constraints.maxHeight.toFloat() - orbSizePx - bottomSafePx).coerceAtLeast(topSafePx)

        var initialized by rememberSaveable { mutableStateOf(false) }
        var offsetX by rememberSaveable { mutableFloatStateOf(0f) }
        var offsetY by rememberSaveable { mutableFloatStateOf(0f) }

        if (!initialized && constraints.maxWidth > 0 && constraints.maxHeight > 0) {
            offsetX = maxX
            offsetY = (maxY * 0.72f).coerceIn(topSafePx, maxY)
            initialized = true
        }

        val clampedX = offsetX.coerceIn(edgeMarginPx, maxX)
        val clampedY = offsetY.coerceIn(topSafePx, maxY)

        Box(
            modifier = Modifier
                .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                .size(orbSizeDp)
                .shadow(10.dp, CircleShape, ambientColor = Color(0x551877D2), spotColor = Color(0x661877D2))
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onSingleTap() }, onDoubleTap = { onDoubleTap() })
                }
                .pointerInput(maxX, maxY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX = (offsetX + dragAmount.x).coerceIn(edgeMarginPx, maxX)
                        offsetY = (offsetY + dragAmount.y).coerceIn(topSafePx, maxY)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xE6E8F8FF), OrbCoreCyan.copy(alpha = 0.78f), OrbDeepBlue.copy(alpha = 0.85f)),
                        center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                        radius = radius * 1.25f
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.75f), Color(0x557AD4FF), Color.Transparent),
                        center = Offset(center.x + radius * 0.15f, center.y + radius * 0.22f),
                        radius = radius * 0.72f
                    ),
                    radius = radius * 0.72f,
                    center = Offset(center.x + radius * 0.15f, center.y + radius * 0.22f)
                )
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.92f), Color.Transparent),
                        start = Offset(center.x - radius * 0.55f, center.y - radius * 0.55f),
                        end = Offset(center.x, center.y)
                    ),
                    radius = radius * 0.34f,
                    center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
                )
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.35f), Color(0xFF9EE0FF)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    ),
                    radius = radius - 1.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun HemtonVoiceSheet(
    onTriggerSystemVoice: () -> Unit,
    onOpenHemtonApp: () -> Unit,
    onOpenAppSearch: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) }
            .padding(horizontal = 20.dp, vertical = 32.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) { detectTapGestures { } }
                .liquidGlass(shape = RoundedCornerShape(30.dp), tintAlpha = 0.68f, elevation = 14.dp)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = OrbDeepBlue, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Hemton AI — Sky Link", style = MaterialTheme.typography.titleMedium, color = SkyInkPrimary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Hemton AI", tint = SkyInkSecondary)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Double-tap the floating orb anytime to launch Hemton AI directly, or use an action below.",
                style = MaterialTheme.typography.bodyMedium,
                color = SkyInkSecondary
            )
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onTriggerSystemVoice,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrbDeepBlue, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Voice Assistant")
                }
                OutlinedButton(onClick = onOpenHemtonApp, modifier = Modifier.weight(1f), shape = RoundedCornerShape(18.dp)) {
                    Text("Open AI App", color = SkyInkPrimary)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenAppSearch, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = SkyInkPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Search Installed Apps", color = SkyInkPrimary)
            }
        }
    }
}
