package app.vyra.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Paleta oficial da Vyra. Única fonte de verdade para cores. */
object VyraPalette {
    val Background = Color(0xFF0B0F1A)
    val Surface = Color(0xFF141A2B)
    val SurfaceElevated = Color(0xFF1C2438)
    val Primary = Color(0xFF7C5CFF)
    val PrimarySoft = Color(0xFFA895FF)
    val TextPrimary = Color(0xFFF5F7FF)
    val TextSecondary = Color(0xFF8B93A7)
    val Error = Color(0xFFFF5C7A)
    val Live = Color(0xFFFF4D6A)
    val Outline = Color(0xFF2A3350)
}

/** Cores extra que não existem no Material (acesso via VyraTheme.colors). */
@Immutable
data class VyraExtraColors(
    val primarySoft: Color = VyraPalette.PrimarySoft,
    val surfaceElevated: Color = VyraPalette.SurfaceElevated,
    val textSecondary: Color = VyraPalette.TextSecondary,
    val live: Color = VyraPalette.Live,
    val focusGlow: Color = VyraPalette.Primary.copy(alpha = 0.35f),
)

val VyraDarkColorScheme = darkColorScheme(
    primary = VyraPalette.Primary,
    onPrimary = Color.White,
    primaryContainer = VyraPalette.SurfaceElevated,
    onPrimaryContainer = VyraPalette.TextPrimary,
    secondary = VyraPalette.PrimarySoft,
    onSecondary = VyraPalette.Background,
    secondaryContainer = VyraPalette.SurfaceElevated,
    onSecondaryContainer = VyraPalette.TextPrimary,
    tertiary = VyraPalette.PrimarySoft,
    onTertiary = VyraPalette.Background,
    background = VyraPalette.Background,
    onBackground = VyraPalette.TextPrimary,
    surface = VyraPalette.Background,
    onSurface = VyraPalette.TextPrimary,
    surfaceVariant = VyraPalette.Surface,
    onSurfaceVariant = VyraPalette.TextSecondary,
    surfaceDim = VyraPalette.Background,
    surfaceBright = VyraPalette.SurfaceElevated,
    surfaceContainerLowest = VyraPalette.Background,
    surfaceContainerLow = VyraPalette.Surface,
    surfaceContainer = VyraPalette.Surface,
    surfaceContainerHigh = VyraPalette.SurfaceElevated,
    surfaceContainerHighest = VyraPalette.SurfaceElevated,
    error = VyraPalette.Error,
    onError = Color.White,
    outline = VyraPalette.Outline,
    outlineVariant = VyraPalette.Outline,
)
