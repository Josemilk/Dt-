package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DtoMidnightNavy
import com.example.ui.theme.LocalAdaptiveLayout
import com.example.ui.theme.TenderYellowGreen
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class LiquidNavItem(
    val label: String,
    val contentDescription: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0,
    val testTag: String
)

/**
 * Custom bottom navigation bar featuring a fluid concave liquid notch and floating
 * circular icon droplet that smoothly glides across tabs with elastic spring physics.
 */
@Composable
fun LiquidNavigationBar(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val adaptive = LocalAdaptiveLayout.current
    val density = LocalDensity.current

    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val animatedIndex by animateFloatAsState(
        targetValue = safeSelectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 340f
        ),
        label = "liquid_nav_index"
    )

    // Elastic droplet feedback proportional to how far the bubble is mid-travel
    val travelFactor = (abs(safeSelectedIndex - animatedIndex) / 0.85f).coerceIn(0f, 1f)

    val isNarrow = adaptive.screenWidthDp < 360.dp
    val bubbleDiameter = if (isNarrow) 44.dp else 48.dp
    val bubbleOverlap = 26.dp
    val barHeight = 58.dp
    val totalInteractiveHeight = bubbleOverlap + barHeight

    val navBarBottomPx = WindowInsets.navigationBars.getBottom(density)
    val navBarBottomDp = with(density) { navBarBottomPx.toDp() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(totalInteractiveHeight + navBarBottomDp)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }
        val bubbleOverlapPx = with(density) { bubbleOverlap.toPx() }
        val bubbleDiameterPx = with(density) { bubbleDiameter.toPx() }
        val tabWidthPx = totalWidthPx / items.size.toFloat()

        val notchCenterX = (animatedIndex + 0.5f) * tabWidthPx
        val notchWidthPx = minOf(bubbleDiameterPx * 2.02f, tabWidthPx * 1.48f)
        val halfNotchW = notchWidthPx / 2f
        val baseNotchDepthPx = bubbleDiameterPx * 0.62f
        val notchDepthPx = baseNotchDepthPx * (1f - 0.14f * travelFactor)

        val crestY = bubbleOverlapPx
        val bubbleLiftPx = with(density) { 4.dp.toPx() } * travelFactor
        val bubbleCenterY = crestY + (bubbleDiameterPx * 0.14f) - bubbleLiftPx

        // Liquid curved bar background + glowing meniscus crest stroke
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = notchCenterX.coerceIn(bubbleDiameterPx * 0.5f, w - bubbleDiameterPx * 0.5f)
            val leftX = (cx - halfNotchW).coerceAtLeast(0f)
            val rightX = (cx + halfNotchW).coerceAtMost(w)
            val valleyY = crestY + notchDepthPx

            val bodyPath = Path().apply {
                moveTo(0f, crestY)
                lineTo(leftX, crestY)
                cubicTo(
                    cx - halfNotchW * 0.60f, crestY,
                    cx - halfNotchW * 0.44f, valleyY,
                    cx, valleyY
                )
                cubicTo(
                    cx + halfNotchW * 0.44f, valleyY,
                    cx + halfNotchW * 0.60f, crestY,
                    rightX, crestY
                )
                lineTo(w, crestY)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            // Soft top ambient shadow behind the wave crest
            drawPath(
                path = bodyPath,
                color = Color(0xFF000412).copy(alpha = 0.40f)
            )

            // Frosted deep midnight-blue liquid body
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C2A68).copy(alpha = 0.94f),
                        DtoMidnightNavy.copy(alpha = 0.97f),
                        Color(0xFF030B22).copy(alpha = 0.99f)
                    ),
                    startY = crestY,
                    endY = h
                )
            )

            // Luminous top wave rim stroke highlighting the concave liquid notch
            val crestPath = Path().apply {
                moveTo(0f, crestY)
                lineTo(leftX, crestY)
                cubicTo(
                    cx - halfNotchW * 0.60f, crestY,
                    cx - halfNotchW * 0.44f, valleyY,
                    cx, valleyY
                )
                cubicTo(
                    cx + halfNotchW * 0.44f, valleyY,
                    cx + halfNotchW * 0.60f, crestY,
                    rightX, crestY
                )
                lineTo(w, crestY)
            }

            drawPath(
                path = crestPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF69C8FF).copy(alpha = 0.32f),
                        Color(0xFF9BE8FF).copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.95f),
                        Color(0xFF9BE8FF).copy(alpha = 0.85f),
                        Color(0xFF69C8FF).copy(alpha = 0.32f)
                    ),
                    startX = (cx - notchWidthPx).coerceAtLeast(0f),
                    endX = (cx + notchWidthPx).coerceAtMost(w)
                ),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Subtle electric-cyan radial aura right under the floating droplet
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7BE3FF).copy(alpha = 0.30f),
                        Color(0xFF3E8EFF).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(cx, bubbleCenterY + bubbleDiameterPx * 0.15f),
                    radius = bubbleDiameterPx * 0.92f
                ),
                radius = bubbleDiameterPx * 0.92f,
                center = Offset(cx, bubbleCenterY + bubbleDiameterPx * 0.15f)
            )
        }

        // Floating liquid circular bubble containing the selected icon
        val activeItem = items[safeSelectedIndex]
        val clampedBubbleCenterX = notchCenterX.coerceIn(
            bubbleDiameterPx * 0.5f,
            totalWidthPx - bubbleDiameterPx * 0.5f
        )
        val bubbleOffsetX = (clampedBubbleCenterX - bubbleDiameterPx / 2f).roundToInt()
        val bubbleOffsetY = (bubbleCenterY - bubbleDiameterPx / 2f).roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(bubbleOffsetX, bubbleOffsetY) }
                .size(bubbleDiameter)
                .graphicsLayer {
                    scaleX = 1f + 0.13f * travelFactor
                    scaleY = 1f - 0.09f * travelFactor
                }
                .shadow(elevation = 10.dp, shape = CircleShape, clip = false)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFEAF4FF)
                        )
                    ),
                    shape = CircleShape
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFF8CD8FF)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val iconScale = 1f - 0.18f * travelFactor
            if (activeItem.badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = Color(0xFFFF3B5C),
                            contentColor = Color.White
                        ) {
                            Text(
                                text = if (activeItem.badgeCount > 99) "99+" else "${activeItem.badgeCount}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = activeItem.selectedIcon,
                        contentDescription = activeItem.contentDescription,
                        tint = DtoMidnightNavy,
                        modifier = Modifier
                            .size(if (isNarrow) 22.dp else 24.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                }
            } else {
                Icon(
                    imageVector = activeItem.selectedIcon,
                    contentDescription = activeItem.contentDescription,
                    tint = DtoMidnightNavy,
                    modifier = Modifier
                        .size(if (isNarrow) 22.dp else 24.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        }

        // Interactive tab targets row (always respects system navigationBars inset & >= 48.dp touch target)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(barHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeSelectedIndex
                val iconAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 0f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "liquid_nav_icon_alpha_$index"
                )
                val iconOffsetY by animateFloatAsState(
                    targetValue = if (isSelected) -14f else 0f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                    label = "liquid_nav_icon_y_$index"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                            contentDescription = item.contentDescription
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onItemSelected(index) }
                        )
                        .testTag(item.testTag),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 7.dp, start = 2.dp, end = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer {
                                    translationY = iconOffsetY.dp.toPx()
                                }
                                .alpha(iconAlpha),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.badgeCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = Color(0xFFFF3B5C),
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = if (item.badgeCount > 99) "99+" else "${item.badgeCount}"
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.unselectedIcon,
                                        contentDescription = null,
                                        tint = Color(0xFFB3D0FF).copy(alpha = 0.85f),
                                        modifier = Modifier.size(if (isNarrow) 21.dp else 23.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.unselectedIcon,
                                    contentDescription = null,
                                    tint = Color(0xFFB3D0FF).copy(alpha = 0.85f),
                                    modifier = Modifier.size(if (isNarrow) 21.dp else 23.dp)
                                )
                            }
                        }

                        Text(
                            text = item.label,
                            color = if (isSelected) TenderYellowGreen else Color(0xFFC5DCFF).copy(alpha = 0.78f),
                            fontSize = adaptive.navBarLabelSp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
