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
import androidx.lifecycle.viewmodel.compose.viewModel
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.ui.components.PlaceholderScreen
import app.vyra.core.ui.components.VyraSymbol
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.navigation.VyraDestination
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme
import app.vyra.feature.auth.AccountScreen
import app.vyra.feature.live.ChannelsTvScreen
import app.vyra.feature.live.FavoritesScreen
import app.vyra.feature.live.LiveViewModel
import app.vyra.feature.live.SearchScreen

/**
 * Estrutura base da TV: menu à esquerda + conteúdo à direita.
 * O comando navega com as setas; OK seleciona. O foco inicial fica no menu.
 */
@Composable
fun VyraTvApp(account: AccountInfo?, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf(VyraDestination.Inicio) }
    val firstItemFocus = remember { FocusRequester() }

    // Partilhado entre todas as secções (carrega os canais uma só vez)
    val liveViewModel: LiveViewModel = viewModel()
    LaunchedEffect(Unit) { liveViewModel.ensureLoaded() }
    val logout: () -> Unit = {
        liveViewModel.reset()
        onLogout()
    }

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
            TvContent(selected, account, logout, liveViewModel)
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
private fun TvContent(
    destination: VyraDestination,
    account: AccountInfo?,
    onLogout: () -> Unit,
    liveViewModel: LiveViewModel,
) {
    when (destination) {
        VyraDestination.Inicio ->
            PlaceholderScreen("Vyra", "Sessão iniciada. Escolhe Canais para começar.")
        VyraDestination.Canais -> ChannelsTvScreen(liveViewModel)
        VyraDestination.Pesquisa -> SearchScreen(liveViewModel)
        VyraDestination.Favoritos -> FavoritesScreen(liveViewModel)
        VyraDestination.Definicoes -> AccountScreen(account = account, onLogout = onLogout)
    }
}
