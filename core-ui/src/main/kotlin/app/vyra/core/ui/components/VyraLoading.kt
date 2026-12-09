package app.vyra.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vyra.core.ui.theme.VyraPalette

/**
 * Ecrã de carregamento: símbolo Vyra + indicador.
 * withSystemBars = false quando já está dentro de um Scaffold (que trata das margens).
 */
@Composable
fun VyraLoading(
    modifier: Modifier = Modifier,
    withSystemBars: Boolean = true,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (withSystemBars) Modifier.systemBarsPadding() else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        VyraSymbol(size = 72.dp)
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator(
            color = VyraPalette.Primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp),
        )
    }
}
