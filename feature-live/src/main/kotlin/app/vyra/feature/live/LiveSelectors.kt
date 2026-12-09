package app.vyra.feature.live

import app.vyra.core.data.model.LiveChannel
import app.vyra.core.data.model.LiveSnapshot

object LiveCategoryIds {
    const val Favorites = "__favorites"
    const val All = "__all"
}

data class CategoryEntry(val id: String, val name: String, val count: Int)

/** Favoritos e "Todos" primeiro; depois as categorias do servidor (só as que têm canais). */
fun buildCategoryEntries(snapshot: LiveSnapshot, favorites: Set<Int>): List<CategoryEntry> {
    val favoritesCount = favorites.count { it in snapshot.channelsById }
    return buildList {
        add(CategoryEntry(LiveCategoryIds.Favorites, "Favoritos", favoritesCount))
        add(CategoryEntry(LiveCategoryIds.All, "Todos os canais", snapshot.channels.size))
        for (category in snapshot.categories) {
            val count = snapshot.countFor(category.id)
            if (count > 0) add(CategoryEntry(category.id, category.name, count))
        }
    }
}

fun channelsForCategory(snapshot: LiveSnapshot, favorites: Set<Int>, categoryId: String): List<LiveChannel> =
    when (categoryId) {
        LiveCategoryIds.Favorites -> favorites.mapNotNull { snapshot.channelsById[it] }
        LiveCategoryIds.All -> snapshot.channels
        else -> snapshot.channelsByCategory[categoryId].orEmpty()
    }
