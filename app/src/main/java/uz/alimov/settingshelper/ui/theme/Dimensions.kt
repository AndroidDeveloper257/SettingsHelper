package uz.alimov.settingshelper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class PaddingDimensions(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp
)

data class CornerRadiusDimensions(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp
)

object IconSizes {
    val small: Dp = 16.dp
    val medium: Dp = 20.dp
    val default: Dp = 24.dp
    val large: Dp = 48.dp
    val hero: Dp = 96.dp
    val splashLogo: Dp = 120.dp
}

object ElementSizes {
    val toastBottomPadding: Dp = 24.dp
    val elevationDefault: Dp = 8.dp
    const val buttonWidthFraction: Float = 0.8f
}

data class Dimensions(
    val padding: PaddingDimensions = PaddingDimensions(),
    val cornerRadius: CornerRadiusDimensions = CornerRadiusDimensions()
)

val LocalDimensions = staticCompositionLocalOf { Dimensions() }

val MaterialTheme.dimensions: Dimensions
    @Composable
    @ReadOnlyComposable
    get() = LocalDimensions.current
