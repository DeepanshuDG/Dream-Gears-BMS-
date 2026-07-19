package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DreamGearsLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    showText: Boolean = true,
    lightBackground: Boolean = false
) {
    val context = LocalContext.current
    // Resolve the resource identifier dynamically at runtime to prevent compile-time failures when the logo image is absent
    val resId = context.resources.getIdentifier("dg_logo", "drawable", context.packageName)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (resId != 0) {
            // 1. If user logo image exists, render it beautifully as requested
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "Dream Gears Logo",
                    modifier = Modifier.size(size),
                    contentScale = ContentScale.Fit
                )
            }
        } else {
            // 2. Fallback: High-fidelity 3D Vector Canvas rendering the gorgeous futuristic "DG" logo
            Box(
                modifier = if (lightBackground) {
                    Modifier
                        .size(size)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFCFDFE), Color(0xFFEFEFF1)),
                                radius = size.value * 2f
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(16.dp)
                } else {
                    Modifier.size(size)
                },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size)) {
                    val w = size.toPx()
                    val h = size.toPx()

                    // Outer Letter D Paths
                    val dPath = Path().apply {
                        moveTo(w * 0.18f, h * 0.25f)
                        // Sweeping wing curve pointing up-left
                        cubicTo(w * 0.12f, h * 0.18f, w * 0.05f, h * 0.22f, w * 0.02f, h * 0.28f)
                        cubicTo(w * 0.05f, h * 0.32f, w * 0.12f, h * 0.30f, w * 0.18f, h * 0.32f)
                        lineTo(w * 0.18f, h * 0.75f)
                        quadraticBezierTo(w * 0.18f, h * 0.82f, w * 0.25f, h * 0.82f)
                        lineTo(w * 0.38f, h * 0.82f)
                        cubicTo(w * 0.48f, h * 0.82f, w * 0.48f, h * 0.25f, w * 0.35f, h * 0.25f)
                        close()
                    }

                    // Inner Cutout D Path
                    val dCutout = Path().apply {
                        moveTo(w * 0.26f, h * 0.38f)
                        lineTo(w * 0.33f, h * 0.38f)
                        cubicTo(w * 0.40f, h * 0.38f, w * 0.40f, h * 0.68f, w * 0.33f, h * 0.68f)
                        lineTo(w * 0.26f, h * 0.68f)
                        close()
                    }

                    val finalDPath = Path.combine(PathOperation.Difference, dPath, dCutout)

                    // Outer Letter G Path
                    val gPath = Path().apply {
                        moveTo(w * 0.82f, h * 0.25f)
                        // Sweeping wing curve pointing up-right
                        cubicTo(w * 0.88f, h * 0.18f, w * 0.95f, h * 0.22f, w * 0.98f, h * 0.28f)
                        cubicTo(w * 0.95f, h * 0.32f, w * 0.88f, h * 0.30f, w * 0.82f, h * 0.32f)
                        // Main curves
                        cubicTo(w * 0.60f, h * 0.32f, w * 0.52f, h * 0.42f, w * 0.52f, h * 0.55f)
                        cubicTo(w * 0.52f, h * 0.72f, w * 0.60f, h * 0.82f, w * 0.75f, h * 0.82f)
                        lineTo(w * 0.82f, h * 0.82f)
                        lineTo(w * 0.82f, h * 0.55f)
                        lineTo(w * 0.70f, h * 0.55f)
                        lineTo(w * 0.70f, h * 0.64f)
                        lineTo(w * 0.74f, h * 0.64f)
                        lineTo(w * 0.74f, h * 0.73f)
                        lineTo(w * 0.70f, h * 0.73f)
                        cubicTo(w * 0.62f, h * 0.73f, w * 0.60f, h * 0.65f, w * 0.60f, h * 0.55f)
                        cubicTo(w * 0.60f, h * 0.45f, w * 0.63f, h * 0.39f, w * 0.72f, h * 0.39f)
                        lineTo(w * 0.82f, h * 0.39f)
                        close()
                    }

                    // Gradients matching the sleek 3D logo identity
                    val blueGradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.5f, h)
                    )

                    val silverGradient = Brush.linearGradient(
                        colors = listOf(Color(0xFFF9FAFB), Color(0xFF9CA3AF)),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w, h)
                    )

                    // 1. Draw soft drop shadow for photorealistic 3D depth
                    val shadowColor = Color(0x24000000)
                    val shadowDx = w * 0.02f
                    val shadowDy = h * 0.025f

                    translate(left = shadowDx, top = shadowDy) {
                        drawPath(path = finalDPath, color = shadowColor)
                        drawPath(path = gPath, color = shadowColor)
                    }

                    // 2. Fill primary paths with sleek metallic gradients
                    drawPath(path = finalDPath, brush = blueGradient)
                    drawPath(path = gPath, brush = silverGradient)

                    // 3. Add specular highlight reflections for glass-beveled looks
                    drawPath(
                        path = finalDPath,
                        color = Color.White.copy(alpha = 0.35f),
                        style = Stroke(width = w * 0.012f)
                    )
                    drawPath(
                        path = gPath,
                        color = Color.White.copy(alpha = 0.8f),
                        style = Stroke(width = w * 0.012f)
                    )
                }
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "DREAM ",
                    color = if (lightBackground) Color(0xFF1E40AF) else Color(0xFF3B82F6),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "GEARS",
                    color = if (lightBackground) Color(0xFF374151) else Color(0xFFE5E7EB),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}
