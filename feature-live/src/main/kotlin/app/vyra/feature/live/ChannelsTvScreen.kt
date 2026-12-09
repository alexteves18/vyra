package app.vyra.feature.live

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vyra.core.ui.components.VyraMessageState

private val TvListPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

/** TV: categorias à esquerda, canais à direita. Mudar de categoria é só mover o foco. */
@Composable
fun ChannelsTvScreen(viewModel: LiveViewModel, modifier: Modifier = Modifier) {
    var selectedId by rememberSaveable { mutableStateOf(LiveCategoryIds.All) }
    val favorites by viewModel.favorites.collectAsState()
    val refreshing by viewModel.isRefreshing.collectAsState()
    val onChannelClick = rememberChannelClickHandler()

    LiveStateHost(viewModel, modifier.fillMaxSize()) { ready ->
        val snapshot = ready.snapshot
        val entries = remember(snapshot, favorites) { buildCategoryEntries(snapshot, favorites) }
        val currentEntry = entries.firstOrNull { it.id == selectedId } ?: entries.first()

        Column(Modifier.fillMaxSize()) {
            NoticeBanner(ready.notice)
            Row(Modifier.fillMaxSize()) {
                CategoryList(
                    entries = entries,
                    selectedId = currentEntry.id,
                    onSelect = { selectedId = it },
                    selectOnFocus = true,
                    contentPadding = TvListPadding,
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight(),
                )
                Column(Modifier.weight(1f)) {
                    LiveHeader(
                        title = currentEntry.name,
                        subtitle = channelCountLabel(currentEntry.count),
                        onRefresh = viewModel::refresh,
                        refreshing = refreshing,
                        horizontalPadding = 16.dp,
                    )
                    val channels = remember(snapshot, favorites, currentEntry.id) {
                        channelsForCategory(snapshot, favorites, currentEntry.id)
                    }
                    if (channels.isEmpty()) {
                        VyraMessageState(
                            title = if (currentEntry.id == LiveCategoryIds.Favorites) "Ainda não tens favoritos" else "Sem canais",
                            message = if (currentEntry.id == LiveCategoryIds.Favorites) {
                                "Escolhe um canal e seleciona o coração para o guardares aqui."
                            } else {
                                "Esta categoria não tem canais neste momento."
                            },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        key(currentEntry.id) {
                            ChannelList(
                                channels = channels,
                                favorites = favorites,
                                showCategory = currentEntry.id == LiveCategoryIds.Favorites ||
                                    currentEntry.id == LiveCategoryIds.All,
                                categoryNameOf = snapshot::categoryName,
                                onChannelClick = onChannelClick,
                                onToggleFavorite = viewModel::toggleFavorite,
                                contentPadding = TvListPadding,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
