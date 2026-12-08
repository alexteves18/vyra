package app.vyra.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.vyra.core.ui.R

val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/** Escala tipográfica Vyra. `scale` ajusta tudo de uma vez (ex.: TV). */
fun vyraTypography(scale: Float = 1f): Typography {
    fun s(size: Int, weight: FontWeight, line: Int, spacing: Float = 0f) = TextStyle(
        fontFamily = InterFamily,
        fontWeight = weight,
        fontSize = (size * scale).sp,
        lineHeight = (line * scale).sp,
        letterSpacing = spacing.sp,
    )
    return Typography(
        displayLarge = s(48, FontWeight.SemiBold, 56, -0.5f),
        displayMedium = s(40, FontWeight.SemiBold, 48, -0.25f),
        displaySmall = s(32, FontWeight.SemiBold, 40),
        headlineLarge = s(28, FontWeight.SemiBold, 36),
        headlineMedium = s(24, FontWeight.SemiBold, 32),
        headlineSmall = s(20, FontWeight.SemiBold, 28),
        titleLarge = s(20, FontWeight.SemiBold, 28),
        titleMedium = s(16, FontWeight.Medium, 24, 0.1f),
        titleSmall = s(14, FontWeight.Medium, 20, 0.1f),
        bodyLarge = s(16, FontWeight.Normal, 24),
        bodyMedium = s(14, FontWeight.Normal, 20),
        bodySmall = s(12, FontWeight.Normal, 16),
        labelLarge = s(14, FontWeight.Medium, 20, 0.1f),
        labelMedium = s(12, FontWeight.Medium, 16, 0.5f),
        labelSmall = s(11, FontWeight.Medium, 16, 0.6f),
    )
}
