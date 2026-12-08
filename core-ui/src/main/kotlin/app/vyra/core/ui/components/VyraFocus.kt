package app.vyra.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp
import app.vyra.core.ui.theme.VyraMotion
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme

/**
 * Efeito de foco Vyra: zoom suave + contorno violeta.
 * Na TV (focusScale 1.08, focusBorder 3dp) é visível; no telemóvel não tem efeito.
 * Deve vir ANTES de .clickable() na cadeia de modifiers.
 */
fun Modifier.vyraFocusEffect(shape: Shape = RoundedCornerShape(16.dp)): Modifier = composed {
    val dimens = VyraTheme.dimens
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) dimens.focusScale else 1f,
        animationSpec = tween(VyraMotion.Fast),
        label = "vyraFocusScale",
    )
    this
        .onFocusChanged { focused = it.isFocused }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (focused && dimens.focusBorder > 0.dp) {
                Modifier.border(dimens.focusBorder, VyraPalette.PrimarySoft, shape)
            } else {
                Modifier
            }
        )
}

/** Cartão focável (comando da TV): superfície escura com efeito de foco Vyra. */
@Composable
fun VyraFocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(VyraTheme.dimens.cardCorner)
    Box(
        modifier = modifier
            .vyraFocusEffect(shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        content = content,
    )
}
