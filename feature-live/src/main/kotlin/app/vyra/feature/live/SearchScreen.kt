package app.vyra.feature.live

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.vyra.core.data.model.LiveChannel
import app.vyra.core.ui.components.VyraMessageState
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.components.vyraTextFieldColors
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme

/** Pesquisa por nome em todos os canais (sem distinguir acentos nem maiúsculas). */
@Composable
fun SearchScreen(viewModel: LiveViewModel, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    val favorites by viewModel.favorites.collectAsState()
    val onChannelClick = rememberChannelClickHandler()
    val focusManager = LocalFocusManager.current

    LiveStateHost(viewModel, modifier.fillMaxSize()) { ready ->
        val snapshot = ready.snapshot
        val results = remember(snapshot, query) {
            if (query.isBlank()) emptyList<LiveChannel>() else snapshot.search(query)
        }

        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Pesquisar canais") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = VyraPalette.TextSecondary)
                },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.vyraFocusEffect(androidx.compose.foundation.shape.CircleShape),
                        ) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpar", tint = VyraPalette.TextSecondary)
                        }
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = MaterialTheme.shapes.medium,
                colors = vyraTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VyraTheme.dimens.screenMargin, vertical = 12.dp),
            )
            NoticeBanner(ready.notice)

            when {
                query.isBlank() -> VyraMessageState(
                    title = "Pesquisa",
                    message = "Escreve o nome de um canal para o encontrares em todas as categorias.",
                    modifier = Modifier.weight(1f),
                )
                results.isEmpty() -> VyraMessageState(
                    title = "Sem resultados",
                    message = "Nenhum canal encontrado para “${query.trim()}”.",
                    modifier = Modifier.weight(1f),
                )
                else -> ChannelList(
                    channels = results,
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
