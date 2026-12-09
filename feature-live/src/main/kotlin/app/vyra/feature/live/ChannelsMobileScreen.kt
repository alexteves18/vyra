package app.vyra.feature.live

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.vyra.core.ui.components.VyraMessageState

/** Telemóvel: lista de categorias; ao tocar, abre os canais dessa categoria. */
@Composable
fun ChannelsMobileScreen(viewModel: LiveViewModel, modifier: Modifier = Modifier) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val favorites by viewModel.favorites.collectAsState()
    val refreshing by viewModel.isRefreshing.collectAsState()
    val onChannelClick = rememberChannelClickHandler()

    BackHandler(enabled = selectedId != null) { selectedId = null }

    LiveStateHost(viewModel, modifier.fillMaxSize()) { ready ->
        val snapshot = ready.snapshot
        val entries = remember(snapshot, favorites) { buildCategoryEntries(snapshot, favorites) }
        val currentId = selectedId
        val currentEntry = entries.firstOrNull { it.id == currentId }

        Column(Modifier.fillMaxSize()) {
            LiveHeader(
                title = if (currentId == null) "Canais" else currentEntry?.name ?: "Canais",
                subtitle = if (currentEntry != null) channelCountLabel(currentEntry.count) else null,
                onBack = if (currentId != null) ({ selectedId = null }) else null,
                onRefresh = viewModel::refresh,
                refreshing = refreshing,
            )
            NoticeBanner(ready.notice)

            if (currentId == null) {
                CategoryList(
                    entries = entries,
                    selectedId = null,
                    onSelect = { selectedId = it },
                    modifier = Modifier.weight(1f),
                )
            } else {
                val channels = remember(snapshot, favorites, currentId) {
                    channelsForCategory(snapshot, favorites, currentId)
                }
                if (channels.isEmpty()) {
                    VyraMessageState(
                        title = if (currentId == LiveCategoryIds.Favorites) "Ainda não tens favoritos" else "Sem canais",
                        message = if (currentId == LiveCategoryIds.Favorites) {
                            "Toca no coração de um canal para o guardares aqui."
                        } else {
                            "Esta categoria não tem canais neste momento."
                        },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    ChannelList(
                        channels = channels,
                        favorites = favorites,
                        showCategory = currentId == LiveCategoryIds.Favorites || currentId == LiveCategoryIds.All,
                        categoryNameOf = snapshot::categoryName,
                        onChannelClick = onChannelClick,
                        onToggleFavorite = viewModel::toggleFavorite,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
