package app.vyra.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.ui.components.VyraFocusCard
import app.vyra.core.ui.components.VyraSymbol
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.navigation.VyraDestination
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme
import app.vyra.feature.auth.AccountScreen

/**
 * Estrutura base da TV: menu à esquerda + conteúdo à direita.
 * O comando navega com as setas; OK seleciona. O foco inicial fica no menu.
 */
@Composable
fun VyraTvApp(account: AccountInfo?, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf(VyraDestination.Inicio) }
    val firstItemFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { firstItemFocus.requestFocus() }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TvMenu(
            selected = selected,
            onSelect = { selected = it },
            firstItemFocus = firstItemFocus,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(
                    start = VyraTheme.dimens.gutter,
                    end = VyraTheme.dimens.screenMargin,
                    top = VyraTheme.dimens.screenMargin,
                    bottom = VyraTheme.dimens.screenMargin,
                ),
        ) {
            TvContent(selected, account, onLogout)
        }
    }
}

@Composable
private fun TvMenu(
    selected: VyraDestination,
    onSelect: (VyraDestination) -> Unit,
    firstItemFocus: FocusRequester,
) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = VyraTheme.dimens.screenMargin),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, bottom = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VyraSymbol(size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "vyra",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        VyraDestination.entries.forEachIndexed { index, destination ->
            TvMenuItem(
                destination = destination,
                selected = destination == selected,
                onSelect = { onSelect(destination) },
                modifier = if (index == 0) Modifier.focusRequester(firstItemFocus) else Modifier,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TvMenuItem(
    destination: VyraDestination,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(VyraTheme.dimens.buttonCorner)
    val contentColor = if (selected) VyraPalette.PrimarySoft else VyraPalette.TextSecondary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .vyraFocusEffect(shape)
            .clip(shape)
            .background(if (selected) VyraPalette.Primary.copy(alpha = 0.2f) else Color.Transparent)
            .onFocusChanged { if (it.isFocused) onSelect() }
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) MaterialTheme.colorScheme.onBackground else VyraPalette.TextSecondary,
        )
    }
}

@Composable
private fun TvContent(destination: VyraDestination, account: AccountInfo?, onLogout: () -> Unit) {
    if (destination == VyraDestination.Definicoes) {
        AccountScreen(account = account, onLogout = onLogout)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text(
            text = destination.label,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "Estrutura inicial. Usa as setas do comando para testar o foco.",
            style = MaterialTheme.typography.bodyLarge,
            color = VyraTheme.colors.textSecondary,
        )
        // Linha de cartões de teste: valida navegação por comando e foco
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(VyraTheme.dimens.gutter),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        ) {
            items((1..10).toList()) { number ->
                VyraFocusCard(
                    onClick = {},
                    modifier = Modifier.size(width = 200.dp, height = 120.dp),
                ) {
                    Text(
                        text = "Item $number",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .align(Alignment.Center),
                    )
                }
            }
        }
    }
}
