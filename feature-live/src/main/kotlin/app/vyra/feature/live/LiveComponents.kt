package app.vyra.feature.live

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vyra.core.data.model.LiveChannel
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme
import coil.compose.AsyncImage

private val ListSpacing = 8.dp

@Composable
private fun isTvLayout(): Boolean = VyraTheme.dimens.focusScale > 1f

/** Por agora, escolher um canal só mostra um aviso (a reprodução chega na etapa seguinte). */
@Composable
fun rememberChannelClickHandler(): (LiveChannel) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { channel: LiveChannel ->
            Toast.makeText(
                context,
                "${channel.name}: a reprodução chega na próxima etapa.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}

@Composable
fun ChannelLogo(
    name: String,
    iconUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    var loaded by remember(iconUrl) { mutableStateOf(false) }
    var failed by remember(iconUrl) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(VyraPalette.SurfaceElevated),
        contentAlignment = Alignment.Center,
    ) {
        if (!loaded) {
            val initial = name.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "•"
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = VyraPalette.PrimarySoft,
            )
        }
        if (iconUrl != null && !failed) {
            AsyncImage(
                model = iconUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                onSuccess = { loaded = true },
                onError = { failed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            )
        }
    }
}

@Composable
fun ChannelRow(
    channel: LiveChannel,
    subtitle: String?,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(VyraTheme.dimens.cardCorner)
    val logoSize = if (isTvLayout()) 64.dp else 56.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .vyraFocusEffect(shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChannelLogo(name = channel.name, iconUrl = channel.iconUrl, size = logoSize)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val info = listOfNotNull(subtitle, if (channel.hasArchive) "Replay" else null).joinToString(" · ")
            if (info.isNotEmpty()) {
                Text(
                    text = info,
                    style = MaterialTheme.typography.bodySmall,
                    color = VyraTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.vyraFocusEffect(CircleShape),
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                tint = if (isFavorite) VyraPalette.PrimarySoft else VyraPalette.TextSecondary,
            )
        }
    }
}

@Composable
fun ChannelList(
    channels: List<LiveChannel>,
    favorites: Set<Int>,
    showCategory: Boolean,
    categoryNameOf: (String?) -> String?,
    onChannelClick: (LiveChannel) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = VyraTheme.dimens.screenMargin,
        vertical = 8.dp,
    ),
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(ListSpacing),
    ) {
        items(items = channels, key = { it.id }) { channel ->
            ChannelRow(
                channel = channel,
                subtitle = if (showCategory) categoryNameOf(channel.categoryId) else null,
                isFavorite = channel.id in favorites,
                onClick = { onChannelClick(channel) },
                onToggleFavorite = { onToggleFavorite(channel.id) },
            )
        }
    }
}

@Composable
fun CategoryRow(
    entry: CategoryEntry,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectOnFocus: Boolean = false,
) {
    val shape = RoundedCornerShape(VyraTheme.dimens.buttonCorner)
    val tv = isTvLayout()
    val background = when {
        selected -> VyraPalette.Primary.copy(alpha = 0.2f)
        tv -> androidx.compose.ui.graphics.Color.Transparent
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .vyraFocusEffect(shape)
            .clip(shape)
            .background(background)
            .then(
                if (selectOnFocus) Modifier.onFocusChanged { if (it.isFocused) onClick() } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (entry.id == LiveCategoryIds.Favorites) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = VyraPalette.PrimarySoft,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = entry.name,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) MaterialTheme.colorScheme.onBackground else VyraPalette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = entry.count.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = VyraTheme.colors.textSecondary,
        )
    }
}

@Composable
fun CategoryList(
    entries: List<CategoryEntry>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectOnFocus: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = VyraTheme.dimens.screenMargin,
        vertical = 8.dp,
    ),
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(ListSpacing),
    ) {
        items(items = entries, key = { it.id }) { entry ->
            CategoryRow(
                entry = entry,
                selected = entry.id == selectedId,
                onClick = { onSelect(entry.id) },
                selectOnFocus = selectOnFocus,
            )
        }
    }
}

@Composable
fun LiveHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false,
    horizontalPadding: Dp = VyraTheme.dimens.screenMargin,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.vyraFocusEffect(CircleShape)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VyraTheme.colors.textSecondary,
                )
            }
        }
        if (onRefresh != null) {
            if (refreshing) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = VyraPalette.Primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else {
                IconButton(onClick = onRefresh, modifier = Modifier.vyraFocusEffect(CircleShape)) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Atualizar",
                        tint = VyraPalette.TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun NoticeBanner(text: String?, modifier: Modifier = Modifier) {
    if (text == null) return
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = VyraTheme.dimens.screenMargin, vertical = 4.dp)
            .background(VyraPalette.Primary.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}
