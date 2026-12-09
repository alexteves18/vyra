package app.vyra.feature.live

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import app.vyra.core.ui.components.VyraMessageState

/** Lista de favoritos. Igual no telemóvel e na TV. */
@Composable
fun FavoritesScreen(viewModel: LiveViewModel, modifier: Modifier = Modifier) {
    val favorites by viewModel.favorites.collectAsState()
    val onChannelClick = rememberChannelClickHandler()

    LiveStateHost(viewModel, modifier.fillMaxSize()) { ready ->
        val snapshot = ready.snapshot
        val channels = remember(snapshot, favorites) {
            channelsForCategory(snapshot, favorites, LiveCategoryIds.Favorites)
        }
        Column(Modifier.fillMaxSize()) {
            LiveHeader(
                title = "Favoritos",
                subtitle = if (channels.isEmpty()) null else channelCountLabel(channels.size),
            )
            NoticeBanner(ready.notice)
            if (channels.isEmpty()) {
                VyraMessageState(
                    title = "Ainda não tens favoritos",
                    message = "Em Canais ou na Pesquisa, seleciona o coração de um canal para o guardares aqui.",
                    modifier = Modifier.weight(1f),
                )
            } else {
                ChannelList(
                    channels = channels,
                    favorites = favorites,
                    showCategory = true,
                    categoryNameOf = snapshot::categoryName,
                    onChannelClick = onChannelClick,
                    onToggleFavorite = viewModel::toggleFavorite,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
