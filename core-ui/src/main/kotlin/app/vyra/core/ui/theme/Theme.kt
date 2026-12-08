package app.vyra.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

enum class FormFactor { Mobile, Tv }

val LocalVyraDimens = staticCompositionLocalOf { MobileDimens }
val LocalVyraColors = staticCompositionLocalOf { VyraExtraColors() }

/** Acesso aos tokens Vyra: VyraTheme.dimens e VyraTheme.colors. */
object VyraTheme {
    val dimens: VyraDimens
        @Composable @ReadOnlyComposable get() = LocalVyraDimens.current
    val colors: VyraExtraColors
        @Composable @ReadOnlyComposable get() = LocalVyraColors.current
}

/**
 * Tema único da Vyra. A app móvel usa FormFactor.Mobile e a app TV usa
 * FormFactor.Tv; a identidade (cores, fonte, formas) é a mesma.
 */
@Composable
fun VyraTheme(
    formFactor: FormFactor = FormFactor.Mobile,
    content: @Composable () -> Unit,
) {
    val isTv = formFactor == FormFactor.Tv
    CompositionLocalProvider(
        LocalVyraDimens provides (if (isTv) TvDimens else MobileDimens),
        LocalVyraColors provides VyraExtraColors(),
    ) {
        MaterialTheme(
            colorScheme = VyraDarkColorScheme,
            typography = vyraTypography(if (isTv) 1.15f else 1f),
            shapes = VyraShapes,
            content = content,
        )
    }
}
