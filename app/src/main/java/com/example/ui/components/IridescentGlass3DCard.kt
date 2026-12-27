package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 3D iridescent glassmorphism card featuring layered floating shadows,
 * extruded acrylic glass thickness edges, ambient cyan/violet/amber halos,
 * frosted translucent internal light blooms, specular inner bevels, and
 * tactile spring keycap press feedback.
 */
@Composable
fun IridescentGlass3DCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    variantIndex: Int = 0,
    fillHeight: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 850f
        ),
        label = "iridescent_glass_3d_press"
    )

    // Subtle per-card light-blue glass harmony so the grid blends naturally with Dtó's blue environment
    val palette = remember(variantIndex) {
        when (variantIndex % 4) {
            0 -> GlassIridescentPalette(
                coolGlow = Color(0xFF9BEFFF),
                midGlow = Color(0xFF63B8FF),
                warmGlow = Color(0xFFAAD8FF),
                accentRim = Color(0xFFD6F1FF)
            )
            1 -> GlassIridescentPalette(
                coolGlow = Color(0xFF88ECFF),
                midGlow = Color(0xFF5CAEFF),
                warmGlow = Color(0xFF99CCFF),
                accentRim = Color(0xFFCEEFFF)
            )
            2 -> GlassIridescentPalette(
                coolGlow = Color(0xFF84F7F0),
                midGlow = Color(0xFF5CB4FF),
                warmGlow = Color(0xFFB5DCFF),
                accentRim = Color(0xFFD8F3FF)
            )
            else -> GlassIridescentPalette(
                coolGlow = Color(0xFFA0E6FF),
                midGlow = Color(0xFF6FB9FF),
                warmGlow = Color(0xFFC2DCFF),
                accentRim = Color(0xFFE0F4FF)
            )
        }
    }

    Box(
        modifier = modifier
            .padding(end = 3.dp, bottom = 9.dp)
            .drawBehind {
                val r = cornerRadius.toPx()
                val w = size.width
                val h = size.height

                val depthFade = 1f - 0.58f * pressProgress
                val shadowOffsetY = (8.5f - 5.5f * pressProgress).dp.toPx()
                val shadowOffsetX = (2.5f - 1.5f * pressProgress).dp.toPx()
                val shadowPad = (3.5f - 2.2f * pressProgress).dp.toPx()

                // 1. Deep floating ambient drop shadow
                drawRoundRect(
                    color = Color(0xFF000310).copy(alpha = 0.48f - 0.16f * pressProgress),
                    topLeft = Offset(-shadowPad * 0.4f + shadowOffsetX, shadowOffsetY + 2.dp.toPx()),
                    size = Size(w + shadowPad, h + shadowPad * 0.35f),
                    cornerRadius = CornerRadius(r + shadowPad * 0.5f, r + shadowPad * 0.5f)
                )
                drawRoundRect(
                    color = Color(0xFF040B29).copy(alpha = 0.46f - 0.14f * pressProgress),
                    topLeft = Offset(0f, shadowOffsetY * 0.65f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r, r)
                )

                // 2. Soft iridescent outer neon halos radiating from opposite corners
                val coolGlowRadius = maxOf(w, h) * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.coolGlow.copy(alpha = 0.28f * depthFade),
                            palette.coolGlow.copy(alpha = 0.08f * depthFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.16f, h * 0.14f),
                        radius = coolGlowRadius
                    ),
                    radius = coolGlowRadius,
                    center = Offset(w * 0.16f, h * 0.14f)
                )

                val warmGlowRadius = maxOf(w, h) * 0.68f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.warmGlow.copy(alpha = 0.26f * depthFade),
                            palette.midGlow.copy(alpha = 0.10f * depthFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.90f, h * 0.80f),
                        radius = warmGlowRadius
                    ),
                    radius = warmGlowRadius,
                    center = Offset(w * 0.90f, h * 0.80f)
                )

                val violetGlowRadius = maxOf(w, h) * 0.58f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.midGlow.copy(alpha = 0.20f * depthFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.30f, h * 0.92f),
                        radius = violetGlowRadius
                    ),
                    radius = violetGlowRadius,
                    center = Offset(w * 0.30f, h * 0.92f)
                )

                // 3. 3D extruded glass slab thickness edge (bottom-right optical acrylic lip)
                val pressShiftX = (1.6f * pressProgress).dp.toPx()
                val pressShiftY = (3.8f * pressProgress).dp.toPx()
                val slabOffsetX = (2.4f - 1.4f * pressProgress).dp.toPx() + pressShiftX
                val slabOffsetY = (4.4f - 2.6f * pressProgress).dp.toPx() + pressShiftY

                // Outer translucent light-blue glass slab volume
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.coolGlow.copy(alpha = 0.48f * depthFade + 0.14f),
                            palette.midGlow.copy(alpha = 0.42f),
                            Color(0xFF1E5EC2).copy(alpha = 0.72f),
                            palette.warmGlow.copy(alpha = 0.56f * depthFade + 0.12f)
                        ),
                        start = Offset(0f, h * 0.6f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(slabOffsetX, slabOffsetY),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r, r)
                )
                // Crisp outer specular edge on the bottom/right slab lip
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.60f * depthFade),
                            palette.coolGlow.copy(alpha = 0.72f * depthFade),
                            palette.midGlow.copy(alpha = 0.58f * depthFade),
                            palette.accentRim.copy(alpha = 0.84f * depthFade)
                        ),
                        start = Offset(0f, h),
                        end = Offset(w, h * 0.25f)
                    ),
                    topLeft = Offset(slabOffsetX, slabOffsetY),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.15.dp.toPx())
                )

                // Mid bevel layer for smoother 3D optical thickness
                val midSlabX = slabOffsetX * 0.5f + pressShiftX * 0.5f
                val midSlabY = slabOffsetY * 0.5f + pressShiftY * 0.5f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f * depthFade),
                            palette.midGlow.copy(alpha = 0.26f),
                            palette.warmGlow.copy(alpha = 0.28f * depthFade)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(midSlabX, midSlabY),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }
    ) {
        val sizeMod = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
        val keycapMotionMod = sizeMod.graphicsLayer {
            translationX = (1.6f * pressProgress).dp.toPx()
            translationY = (3.8f * pressProgress).dp.toPx()
            val scale = 1f - 0.025f * pressProgress
            scaleX = scale
            scaleY = scale
        }

        val faceModifier = sizeMod
            .clip(shape)
            .drawWithContent {
                val w = size.width
                val h = size.height
                val r = cornerRadius.toPx()
                val sheenFade = 1f - 0.35f * pressProgress

                // Translucent light sky-blue glass core
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF72C6FF).copy(alpha = 0.40f),
                            Color(0xFF429FFF).copy(alpha = 0.36f),
                            Color(0xFF2875EB).copy(alpha = 0.42f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )

                // Internal corner light refraction blooms (like reference glass card)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.coolGlow.copy(alpha = 0.30f * sheenFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.12f, h * 0.08f),
                        radius = maxOf(w, h) * 0.68f
                    ),
                    radius = maxOf(w, h) * 0.68f,
                    center = Offset(w * 0.12f, h * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.midGlow.copy(alpha = 0.24f * sheenFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.55f, h * 0.42f),
                        radius = maxOf(w, h) * 0.62f
                    ),
                    radius = maxOf(w, h) * 0.62f,
                    center = Offset(w * 0.55f, h * 0.42f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.warmGlow.copy(alpha = 0.34f * sheenFade),
                            palette.warmGlow.copy(alpha = 0.08f * sheenFade),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.94f, h * 0.80f),
                        radius = maxOf(w, h) * 0.68f
                    ),
                    radius = maxOf(w, h) * 0.68f,
                    center = Offset(w * 0.94f, h * 0.80f)
                )

                // Top specular glass reflection sweep
                drawRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.22f * sheenFade),
                        0.32f to Color.White.copy(alpha = 0.06f * sheenFade),
                        0.68f to Color.Transparent,
                        1.0f to Color(0xFF0A1438).copy(alpha = 0.18f * pressProgress),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.85f, h)
                    )
                )

                // Subtle curved internal glass wave line for extra optical depth
                val wavePath = Path().apply {
                    moveTo(0f, h * 0.80f)
                    cubicTo(
                        w * 0.24f, h * 0.64f,
                        w * 0.42f, h * 0.94f,
                        w * 0.68f, h * 0.72f
                    )
                    cubicTo(
                        w * 0.82f, h * 0.60f,
                        w * 0.92f, h * 0.76f,
                        w, h * 0.68f
                    )
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.18f * sheenFade),
                            palette.coolGlow.copy(alpha = 0.22f * sheenFade),
                            palette.accentRim.copy(alpha = 0.24f * sheenFade)
                        )
                    ),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Foreground card content
                drawContent()

                // Inner soft luminous glow rim (mimics CSS inner glow)
                val innerInset = 1.8.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f * sheenFade),
                            Color.Transparent,
                            palette.midGlow.copy(alpha = 0.16f * sheenFade),
                            palette.accentRim.copy(alpha = 0.36f * sheenFade)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(w - innerInset * 2f, h - innerInset * 2f),
                    cornerRadius = CornerRadius((r - innerInset).coerceAtLeast(0f)),
                    style = Stroke(width = 2.6.dp.toPx())
                )

                // Crisp outer iridescent border stroke
                val outerStroke = 1.65.dp.toPx()
                val half = outerStroke / 2f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.96f),
                        0.18f to palette.coolGlow.copy(alpha = 0.92f),
                        0.48f to palette.midGlow.copy(alpha = 0.78f),
                        0.76f to palette.accentRim.copy(alpha = 0.94f),
                        1.0f to palette.warmGlow.copy(alpha = 0.96f),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(half, half),
                    size = Size(w - outerStroke, h - outerStroke),
                    cornerRadius = CornerRadius((r - half).coerceAtLeast(0f)),
                    style = Stroke(width = outerStroke)
                )

                // Top-left bright specular corner highlight arc
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f * sheenFade),
                            palette.coolGlow.copy(alpha = 0.45f * sheenFade),
                            Color.Transparent
                        ),
                        center = Offset(r * 0.45f, r * 0.35f),
                        radius = w * 0.45f
                    ),
                    topLeft = Offset(half, half),
                    size = Size(w - outerStroke, h - outerStroke),
                    cornerRadius = CornerRadius((r - half).coerceAtLeast(0f)),
                    style = Stroke(width = 1.9.dp.toPx())
                )

                // Bottom-right warm specular corner highlight arc
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f * sheenFade),
                            palette.warmGlow.copy(alpha = 0.65f * sheenFade),
                            Color.Transparent
                        ),
                        center = Offset(w - r * 0.4f, h - r * 0.4f),
                        radius = w * 0.48f
                    ),
                    topLeft = Offset(half, half),
                    size = Size(w - outerStroke, h - outerStroke),
                    cornerRadius = CornerRadius((r - half).coerceAtLeast(0f)),
                    style = Stroke(width = 1.9.dp.toPx())
                )
            }

        if (onClick != null) {
            Surface(
                onClick = onClick,
                interactionSource = interactionSource,
                shape = shape,
                color = Color.Transparent,
                contentColor = Color.White,
                modifier = keycapMotionMod
            ) {
                Box(modifier = faceModifier, content = content)
            }
        } else {
            Surface(
                shape = shape,
                color = Color.Transparent,
                contentColor = Color.White,
                modifier = keycapMotionMod
            ) {
                Box(modifier = faceModifier, content = content)
            }
        }
    }
}

/**
 * Raised 3D frosted glass rounded-square icon tile designed to sit inside
 * [IridescentGlass3DCard], echoing the floating glass icon square aesthetic.
 */
@Composable
fun IridescentGlassIconBadge(
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    cornerRadius: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val r = cornerRadius.toPx()
                // Subtle floating shadow under the inner glass icon cube
                drawRoundRect(
                    color = Color(0xFF040924).copy(alpha = 0.42f),
                    topLeft = Offset(1.dp.toPx(), 3.dp.toPx()),
                    size = this.size,
                    cornerRadius = CornerRadius(r, r)
                )
                // Soft inner halo
                drawRoundRect(
                    color = Color(0xFF7AE6FF).copy(alpha = 0.16f),
                    topLeft = Offset(-1.dp.toPx(), -1.dp.toPx()),
                    size = Size(this.size.width + 2.dp.toPx(), this.size.height + 2.dp.toPx()),
                    cornerRadius = CornerRadius(r + 1.dp.toPx(), r + 1.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = cornerRadius.toPx()
            val strokeW = 1.25.dp.toPx()
            val half = strokeW / 2f
            // Translucent frosted glass cube fill
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color(0xFF9ACBFF).copy(alpha = 0.16f),
                        Color(0xFF283A78).copy(alpha = 0.24f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                cornerRadius = CornerRadius(r, r)
            )
            // Specular highlight border
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color(0xFF9FE8FF).copy(alpha = 0.56f),
                        Color(0xFFD2A8FF).copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.68f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                topLeft = Offset(half, half),
                size = Size(this.size.width - strokeW, this.size.height - strokeW),
                cornerRadius = CornerRadius((r - half).coerceAtLeast(0f)),
                style = Stroke(width = strokeW)
            )
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

private data class GlassIridescentPalette(
    val coolGlow: Color,
    val midGlow: Color,
    val warmGlow: Color,
    val accentRim: Color
)
