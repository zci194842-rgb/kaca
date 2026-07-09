package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.ui.theme.GreySlate
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkSecondary

@Composable
fun AestheticPortrait(
    filter: SelfieFilter,
    skinSmooth: Int,
    eyeEnlarge: Int,
    faceThin: Int,
    fillLightMode: FillLightMode,
    fillLightBrightness: Float,
    modifier: Modifier = Modifier
) {
    // Animating slider inputs for extra buttery smooth rendering
    val animatedSkinSmooth by animateFloatAsState(skinSmooth.toFloat(), animationSpec = tween(150), label = "smooth")
    val animatedEyeEnlarge by animateFloatAsState(eyeEnlarge.toFloat(), animationSpec = tween(150), label = "eyes")
    val animatedFaceThin by animateFloatAsState(faceThin.toFloat(), animationSpec = tween(150), label = "face")

    // Compile filter matrix to Compose ColorMatrix
    val composeColorMatrix = ColorMatrix(filter.colorMatrix)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFF5F6))
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height / 2f

            // 1. Draw Korean Pink-Grey Backdrop Gradient
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF1F3), Color(0xFFFFD1DC), Color(0xFFD4D4D8)),
                    start = Offset(0f, 0f),
                    end = Offset(width, height)
                ),
                size = size
            )

            // 2. Draw Hair Back Layer
            drawCircle(
                color = GreySlate,
                radius = 280f,
                center = Offset(centerX, centerY - 180f)
            )
            drawRect(
                color = GreySlate,
                topLeft = Offset(centerX - 240f, centerY - 180f),
                size = Size(480f, 380f)
            )

            // 3. Draw Head Path (Affected by faceThin slider)
            // Increased faceThin narrows the chin coordinates at the bottom
            val chinNarrowFactor = animatedFaceThin * 1.8f
            val headWidth = 360f
            val headHeight = 480f

            val facePath = Path().apply {
                moveTo(centerX - headWidth / 2, centerY - headHeight / 2)
                cubicTo(
                    centerX - headWidth / 2, centerY - headHeight / 4,
                    centerX - headWidth / 2 + chinNarrowFactor, centerY + headHeight / 2,
                    centerX, centerY + headHeight / 2 + 20f
                )
                cubicTo(
                    centerX + headWidth / 2 - chinNarrowFactor, centerY + headHeight / 2,
                    centerX + headWidth / 2, centerY - headHeight / 4,
                    centerX + headWidth / 2, centerY - headHeight / 2
                )
                close()
            }

            drawPath(
                path = facePath,
                color = Color(0xFFFFF0EB) // Porcelain skin base
            )

            // 4. Draw Rosy Blush on Cheeks (Higher skinSmooth makes skin softer/blend nicely)
            // We simulate blush blending by adjusting brush alpha & radius
            val blushAlpha = (0.25f + (animatedSkinSmooth / 100f) * 0.15f).coerceIn(0.1f, 0.6f)
            val blushRadius = 90f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB3C1).copy(alpha = blushAlpha), Color.Transparent),
                    center = Offset(centerX - 120f, centerY + 80f),
                    radius = blushRadius
                ),
                radius = blushRadius,
                center = Offset(centerX - 120f, centerY + 80f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB3C1).copy(alpha = blushAlpha), Color.Transparent),
                    center = Offset(centerX + 120f, centerY + 80f),
                    radius = blushRadius
                ),
                radius = blushRadius,
                center = Offset(centerX + 120f, centerY + 80f)
            )

            // 5. Draw Eyes (Scaled by eyeEnlarge slider)
            val baseEyeRadius = 32f
            val eyeScale = 1f + (animatedEyeEnlarge / 100f) * 0.35f
            val finalEyeRadius = baseEyeRadius * eyeScale

            // Left eye
            drawCircle(
                color = Color(0xFF1E1E22),
                radius = finalEyeRadius,
                center = Offset(centerX - 100f, centerY)
            )
            // Left eye reflection (Glossy shine)
            drawCircle(
                color = Color.White,
                radius = finalEyeRadius * 0.3f,
                center = Offset(centerX - 106f, centerY - 6f)
            )

            // Right eye
            drawCircle(
                color = Color(0xFF1E1E22),
                radius = finalEyeRadius,
                center = Offset(centerX + 100f, centerY)
            )
            // Right eye reflection
            drawCircle(
                color = Color.White,
                radius = finalEyeRadius * 0.3f,
                center = Offset(centerX + 94f, centerY - 6f)
            )

            // 6. Draw Nose
            val nosePath = Path().apply {
                moveTo(centerX - 8f, centerY + 60f)
                quadraticTo(centerX, centerY + 75f, centerX + 8f, centerY + 60f)
            }
            drawPath(
                path = nosePath,
                color = Color(0xFFE5B5AA),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.5f)
            )

            // 7. Draw Soft Cherry Lips (Korean gradient lip style)
            val lipPath = Path().apply {
                moveTo(centerX - 50f, centerY + 160f)
                quadraticTo(centerX - 15f, centerY + 145f, centerX, centerY + 155f)
                quadraticTo(centerX + 15f, centerY + 145f, centerX + 50f, centerY + 160f)
                quadraticTo(centerX, centerY + 200f, centerX - 50f, centerY + 160f)
                close()
            }
            drawPath(
                path = lipPath,
                color = PinkPrimary
            )
            // Inner gradient lip bite
            val innerLipPath = Path().apply {
                moveTo(centerX - 35f, centerY + 160f)
                quadraticTo(centerX, centerY + 152f, centerX + 35f, centerY + 160f)
                quadraticTo(centerX, centerY + 180f, centerX - 35f, centerY + 160f)
                close()
            }
            drawPath(
                path = innerLipPath,
                color = PinkSecondary
            )

            // 8. Draw Front Hair Bangs (Korean Air Bangs style)
            val frontHairPath = Path().apply {
                moveTo(centerX - 240f, centerY - 240f)
                quadraticTo(centerX - 120f, centerY - 200f, centerX - 60f, centerY - 140f)
                quadraticTo(centerX, centerY - 210f, centerX + 60f, centerY - 140f)
                quadraticTo(centerX + 120f, centerY - 200f, centerX + 240f, centerY - 240f)
                quadraticTo(centerX, centerY - 320f, centerX - 240f, centerY - 240f)
                close()
            }
            drawPath(
                path = frontHairPath,
                color = GreySlate
            )
        }

        // 9. Overlay real-time selected Soft Light tint on screen
        if (fillLightMode != FillLightMode.OFF) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fillLightMode.color.copy(alpha = fillLightBrightness * 0.35f))
            )
        }

        // 10. Apply selected Color Filter matrix via a canvas overlay or wrapper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (filter != SelfieFilter.ORIGINAL) {
                    drawRect(
                        color = Color.White,
                        size = size,
                        colorFilter = ColorFilter.colorMatrix(composeColorMatrix),
                        blendMode = androidx.compose.ui.graphics.BlendMode.Color
                    )
                }
            }
        }
    }
}
