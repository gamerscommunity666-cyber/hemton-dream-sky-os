package ai.hemton.dreamsky.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import ai.hemton.dreamsky.ui.theme.CyanMist
import ai.hemton.dreamsky.ui.theme.SkyHorizon
import ai.hemton.dreamsky.ui.theme.SkyMid
import ai.hemton.dreamsky.ui.theme.SkyZenith

@Composable
fun DreamSkyCanvas(
    pageOffsetFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Luminous Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    SkyZenith,
                    SkyMid,
                    SkyHorizon,
                    CyanMist
                ),
                startY = 0f,
                endY = h
            )
        )

        // 2. Soft Sunlit Atmospheric Glow in upper right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f),
                    Color(0x66E0F5FF),
                    Color.Transparent
                ),
                center = Offset(w * 0.82f, h * 0.14f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.82f, h * 0.14f)
        )

        val parallaxFar = -pageOffsetFraction * w * 0.08f
        val parallaxMid = -pageOffsetFraction * w * 0.16f
        val parallaxNear = -pageOffsetFraction * w * 0.25f

        // 3. Distant Wispy Cloud Bank
        drawCloudCluster(
            centerX = w * 0.22f + parallaxFar,
            centerY = h * 0.24f,
            scale = w * 0.28f,
            alpha = 0.45f
        )
        drawCloudCluster(
            centerX = w * 0.85f + parallaxFar,
            centerY = h * 0.33f,
            scale = w * 0.32f,
            alpha = 0.40f
        )

        // 4. Mid-ground Volumetric Cumulus Clouds
        drawCloudCluster(
            centerX = w * 0.72f + parallaxMid,
            centerY = h * 0.54f,
            scale = w * 0.42f,
            alpha = 0.72f
        )
        drawCloudCluster(
            centerX = w * 0.18f + parallaxMid,
            centerY = h * 0.66f,
            scale = w * 0.38f,
            alpha = 0.68f
        )

        // 5. Foreground Dreamy Cloud Horizon Bank
        drawCloudCluster(
            centerX = w * 0.50f + parallaxNear,
            centerY = h * 0.88f,
            scale = w * 0.56f,
            alpha = 0.90f
        )
        drawCloudCluster(
            centerX = w * 0.10f + parallaxNear,
            centerY = h * 0.93f,
            scale = w * 0.46f,
            alpha = 0.85f
        )
        drawCloudCluster(
            centerX = w * 0.94f + parallaxNear,
            centerY = h * 0.91f,
            scale = w * 0.48f,
            alpha = 0.85f
        )
    }
}

private fun DrawScope.drawCloudCluster(
    centerX: Float,
    centerY: Float,
    scale: Float,
    alpha: Float
) {
    // Underside soft sky shadow for 3D volumetric realism
    drawSoftPuff(
        center = Offset(centerX, centerY + scale * 0.16f),
        radius = scale * 0.68f,
        coreColor = Color(0xFFB5DCF7).copy(alpha = alpha * 0.65f)
    )

    // Overlapping sunlit cumulus puffs
    val puffs = listOf(
        Triple(-0.42f, 0.06f, 0.44f),
        Triple(-0.18f, -0.14f, 0.54f),
        Triple(0.14f, -0.18f, 0.58f),
        Triple(0.44f, 0.04f, 0.46f),
        Triple(0.02f, 0.08f, 0.52f)
    )

    for ((dx, dy, rMult) in puffs) {
        val puffCenter = Offset(centerX + scale * dx, centerY + scale * dy)
        val puffRadius = scale * rMult
        drawSoftPuff(
            center = puffCenter,
            radius = puffRadius,
            coreColor = Color.White.copy(alpha = alpha)
        )
    }
}

private fun DrawScope.drawSoftPuff(
    center: Offset,
    radius: Float,
    coreColor: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                coreColor,
                coreColor.copy(alpha = coreColor.alpha * 0.65f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}Spacer(modifier = Modifier.size(6.dp))
Text("Voice Assistant")
}
OutlinedButton(
onClick = onOpenHemtonApp,
modifier = Modifier.weight(1f),
shape = RoundedCornerShape(18.dp)
) {
Text("Open AI App", color = SkyInkPrimary)
}
}
Spacer(modifier = Modifier.height(8.dp))
OutlinedButton(
onClick = onOpenAppSearch,
modifier = Modifier.fillMaxWidth(),
shape = RoundedCornerShape(18.dp)
) {
Icon(
imageVector = Icons.Rounded.Search,
contentDescription = null,
tint = SkyInkPrimary,
modifier = Modifier.size(18.dp)
)
Spacer(modifier = Modifier.size(6.dp))
Text("Search Installed Apps", color = SkyInkPrimary)
}
}
}
}

