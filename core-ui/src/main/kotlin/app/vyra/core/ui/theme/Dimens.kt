package app.vyra.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Durações de animação (ms), iguais em toda a app. */
object VyraMotion {
    const val Fast = 150
    const val Normal = 250
}

/** Medidas que mudam entre telemóvel e TV. */
@Immutable
data class VyraDimens(
    val screenMargin: Dp,
    val gutter: Dp,
    val cardCorner: Dp,
    val buttonCorner: Dp,
    val posterWidth: Dp,
    val channelRowHeight: Dp,
    val minTouchTarget: Dp,
    val focusScale: Float,   // 1f = sem zoom (telemóvel)
    val focusBorder: Dp,     // 0.dp = sem contorno (telemóvel)
)

val MobileDimens = VyraDimens(
    screenMargin = 16.dp,
    gutter = 12.dp,
    cardCorner = 16.dp,
    buttonCorner = 12.dp,
    posterWidth = 120.dp,
    channelRowHeight = 64.dp,
    minTouchTarget = 48.dp,
    focusScale = 1f,
    focusBorder = 0.dp,
)

val TvDimens = VyraDimens(
    screenMargin = 48.dp,
    gutter = 24.dp,
    cardCorner = 16.dp,
    buttonCorner = 12.dp,
    posterWidth = 160.dp,
    channelRowHeight = 72.dp,
    minTouchTarget = 56.dp,
    focusScale = 1.08f,
    focusBorder = 3.dp,
)
