package com.example.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AdaptiveWindowTier {
    COMPACT_NARROW,   // < 360.dp (small phones or Display Zoom large)
    COMPACT_STANDARD, // 360.dp .. 429.dp (reference emulator ~411.dp & standard phones)
    COMPACT_LARGE,    // 430.dp .. 599.dp (large phones / phablets)
    MEDIUM,           // 600.dp .. 839.dp (foldables, landscape phones, small tablets)
    EXPANDED          // >= 840.dp (tablets / desktop)
}

@Immutable
data class AdaptiveLayoutInfo(
    val tier: AdaptiveWindowTier = AdaptiveWindowTier.COMPACT_STANDARD,
    val screenWidthDp: Dp = 412.dp,
    val screenHeightDp: Dp = 915.dp,
    val isCompactHeight: Boolean = false,
    val isLandscape: Boolean = false,
    val scaleFactor: Float = 1f,
    val screenPadding: Dp = 16.dp,
    val formHorizontalPadding: Dp = 20.dp,
    val cardPadding: Dp = 14.dp,
    val gridSpacing: Dp = 12.dp,
    val categoryGridColumns: Int = 2,
    val categoryCardMinHeight: Dp = 142.dp,
    val categoryIconBadgeSize: Dp = 46.dp,
    val categoryIconBadgeCorner: Dp = 14.dp,
    val categoryCardCorner: Dp = 24.dp,
    val productCardMinWidth: Dp = 156.dp,
    val productImageHeight: Dp = 130.dp,
    val navBarLabelSp: TextUnit = 11.sp,
    val maxContentWidth: Dp = Dp.Unspecified,
    val maxFormWidth: Dp = 600.dp
)

val LocalAdaptiveLayout = staticCompositionLocalOf { AdaptiveLayoutInfo() }

/**
 * Automatically detects the physical window dimensions and system font scale,
 * computes proportional responsive metrics relative to the 412dp reference layout,
 * and gently normalizes font scaling so UI structure never breaks or clips across
 * small phones, Display Zoom settings, large system fonts, foldables, or tablets.
 *
 * Physical 48dp minimum touch targets are preserved because density remains native.
 */
@Composable
fun ProvideAdaptiveDisplay(
    content: @Composable () -> Unit
) {
    val baseDensity = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthDp = maxWidth
        val heightDp = maxHeight
        val rawWidth = widthDp.value
        val rawHeight = heightDp.value

        val info = remember(rawWidth, rawHeight) {
            val tier = when {
                rawWidth < 360f -> AdaptiveWindowTier.COMPACT_NARROW
                rawWidth < 430f -> AdaptiveWindowTier.COMPACT_STANDARD
                rawWidth < 600f -> AdaptiveWindowTier.COMPACT_LARGE
                rawWidth < 840f -> AdaptiveWindowTier.MEDIUM
                else -> AdaptiveWindowTier.EXPANDED
            }

            val isCompactHeight = rawHeight < 640f
            val isLandscape = rawWidth > rawHeight
            val scaleFactor = (rawWidth / 412f).coerceIn(0.84f, 1.08f)

            when (tier) {
                AdaptiveWindowTier.COMPACT_NARROW -> AdaptiveLayoutInfo(
                    tier = tier,
                    screenWidthDp = widthDp,
                    screenHeightDp = heightDp,
                    isCompactHeight = isCompactHeight,
                    isLandscape = isLandscape,
                    scaleFactor = scaleFactor,
                    screenPadding = 12.dp,
                    formHorizontalPadding = 14.dp,
                    cardPadding = 11.dp,
                    gridSpacing = 9.dp,
                    categoryGridColumns = 2,
                    categoryCardMinHeight = 126.dp,
                    categoryIconBadgeSize = 40.dp,
                    categoryIconBadgeCorner = 12.dp,
                    categoryCardCorner = 20.dp,
                    productCardMinWidth = 132.dp,
                    productImageHeight = 112.dp,
                    navBarLabelSp = 9.5.sp,
                    maxContentWidth = Dp.Unspecified,
                    maxFormWidth = 600.dp
                )

                AdaptiveWindowTier.COMPACT_STANDARD -> AdaptiveLayoutInfo(
                    tier = tier,
                    screenWidthDp = widthDp,
                    screenHeightDp = heightDp,
                    isCompactHeight = isCompactHeight,
                    isLandscape = isLandscape,
                    scaleFactor = scaleFactor,
                    screenPadding = 16.dp,
                    formHorizontalPadding = 20.dp,
                    cardPadding = 14.dp,
                    gridSpacing = 12.dp,
                    categoryGridColumns = 2,
                    categoryCardMinHeight = 142.dp,
                    categoryIconBadgeSize = 46.dp,
                    categoryIconBadgeCorner = 14.dp,
                    categoryCardCorner = 24.dp,
                    productCardMinWidth = 152.dp,
                    productImageHeight = 130.dp,
                    navBarLabelSp = if (rawWidth < 390f) 10.sp else 11.sp,
                    maxContentWidth = Dp.Unspecified,
                    maxFormWidth = 600.dp
                )

                AdaptiveWindowTier.COMPACT_LARGE -> AdaptiveLayoutInfo(
                    tier = tier,
                    screenWidthDp = widthDp,
                    screenHeightDp = heightDp,
                    isCompactHeight = isCompactHeight,
                    isLandscape = isLandscape,
                    scaleFactor = scaleFactor,
                    screenPadding = 18.dp,
                    formHorizontalPadding = 22.dp,
                    cardPadding = 15.dp,
                    gridSpacing = 12.dp,
                    categoryGridColumns = 2,
                    categoryCardMinHeight = 148.dp,
                    categoryIconBadgeSize = 48.dp,
                    categoryIconBadgeCorner = 15.dp,
                    categoryCardCorner = 24.dp,
                    productCardMinWidth = 164.dp,
                    productImageHeight = 138.dp,
                    navBarLabelSp = 11.5.sp,
                    maxContentWidth = Dp.Unspecified,
                    maxFormWidth = 620.dp
                )

                AdaptiveWindowTier.MEDIUM -> AdaptiveLayoutInfo(
                    tier = tier,
                    screenWidthDp = widthDp,
                    screenHeightDp = heightDp,
                    isCompactHeight = isCompactHeight,
                    isLandscape = isLandscape,
                    scaleFactor = 1f,
                    screenPadding = 22.dp,
                    formHorizontalPadding = 24.dp,
                    cardPadding = 16.dp,
                    gridSpacing = 14.dp,
                    categoryGridColumns = 3,
                    categoryCardMinHeight = 152.dp,
                    categoryIconBadgeSize = 48.dp,
                    categoryIconBadgeCorner = 15.dp,
                    categoryCardCorner = 24.dp,
                    productCardMinWidth = 172.dp,
                    productImageHeight = 144.dp,
                    navBarLabelSp = 12.sp,
                    maxContentWidth = 760.dp,
                    maxFormWidth = 620.dp
                )

                AdaptiveWindowTier.EXPANDED -> AdaptiveLayoutInfo(
                    tier = tier,
                    screenWidthDp = widthDp,
                    screenHeightDp = heightDp,
                    isCompactHeight = isCompactHeight,
                    isLandscape = isLandscape,
                    scaleFactor = 1f,
                    screenPadding = 28.dp,
                    formHorizontalPadding = 28.dp,
                    cardPadding = 16.dp,
                    gridSpacing = 16.dp,
                    categoryGridColumns = 4,
                    categoryCardMinHeight = 156.dp,
                    categoryIconBadgeSize = 50.dp,
                    categoryIconBadgeCorner = 16.dp,
                    categoryCardCorner = 24.dp,
                    productCardMinWidth = 180.dp,
                    productImageHeight = 150.dp,
                    navBarLabelSp = 12.sp,
                    maxContentWidth = 980.dp,
                    maxFormWidth = 640.dp
                )
            }
        }

        // Normalize fontScale ONLY based on width and safe bounds so opening the keyboard
        // never causes text jitter while protecting layouts from extreme Display Zoom / font settings.
        val adaptiveDensity = remember(baseDensity.density, baseDensity.fontScale, rawWidth) {
            val widthFontFactor = when {
                rawWidth < 340f -> 0.85f
                rawWidth < 365f -> 0.90f
                rawWidth < 390f -> 0.95f
                else -> 1.0f
            }
            val normalizedFontScale = (baseDensity.fontScale * widthFontFactor)
                .coerceIn(0.84f, 1.15f)
            Density(
                density = baseDensity.density,
                fontScale = normalizedFontScale
            )
        }

        CompositionLocalProvider(
            LocalDensity provides adaptiveDensity,
            LocalAdaptiveLayout provides info
        ) {
            content()
        }
    }
}
