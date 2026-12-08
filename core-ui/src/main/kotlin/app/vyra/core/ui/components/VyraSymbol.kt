package app.vyra.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vyra.core.ui.theme.VyraPalette

/**
 * Símbolo da Vyra desenhado em código (mesma geometria do SVG).
 * Usar em splash, loading, cabeçalhos, etc.
 */
@Composable
fun VyraSymbol(modifier: Modifier = Modifier, size: Dp = 48.dp) {
    Canvas(modifier.size(size)) {
        // Área útil do SVG: viewBox 86 86 340 340
        val s = this.size.minDimension / 340f
        fun p(x: Float, y: Float) = Offset((x - 86f) * s, (y - 86f) * s)

        val v = Path().apply {
            moveTo(p(120f, 136f).x, p(120f, 136f).y)
            lineTo(p(256f, 376f).x, p(256f, 376f).y)
            lineTo(p(392f, 136f).x, p(392f, 136f).y)
        }
        drawPath(
            path = v,
            brush = Brush.linearGradient(
                colors = listOf(VyraPalette.Primary, VyraPalette.PrimarySoft),
                start = p(120f, 136f),
                end = p(392f, 376f),
            ),
            style = Stroke(width = 56f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val t = Path().apply {
            moveTo(p(234f, 180f).x, p(234f, 180f).y)
            lineTo(p(234f, 242f).x, p(234f, 242f).y)
            lineTo(p(284f, 211f).x, p(284f, 211f).y)
            close()
        }
        drawPath(path = t, color = VyraPalette.TextPrimary)
        drawPath(
            path = t,
            color = VyraPalette.TextPrimary,
            style = Stroke(width = 12f * s, join = StrokeJoin.Round),
        )
    }
}
