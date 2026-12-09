package app.vyra.feature.live

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import app.vyra.core.ui.components.VyraLoading
import app.vyra.core.ui.components.VyraMessageState

/** Trata dos três estados: a carregar, erro (com "Tentar novamente") e pronto. */
@Composable
fun LiveStateHost(
    viewModel: LiveViewModel,
    modifier: Modifier = Modifier,
    content: @Composable (LiveState.Ready) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    when (val current = state) {
        LiveState.Loading -> VyraLoading(modifier = modifier, withSystemBars = false)
        is LiveState.Error -> VyraMessageState(
            title = "Não foi possível carregar",
            message = current.message,
            modifier = modifier,
            actionLabel = "Tentar novamente",
            onAction = viewModel::retry,
        )
        is LiveState.Ready -> content(current)
    }
}
