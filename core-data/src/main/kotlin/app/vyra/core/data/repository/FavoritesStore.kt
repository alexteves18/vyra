package app.vyra.core.data.repository

import android.content.Context

/**
 * Favoritos por conta (guarda só os números dos canais; não há dados sensíveis).
 * Mantém a ordem em que foram adicionados.
 */
class FavoritesStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("vyra_favorites", Context.MODE_PRIVATE)

    fun load(accountKey: String): LinkedHashSet<Int> {
        val raw = prefs.getString("fav_$accountKey", "").orEmpty()
        return raw.split(',').mapNotNullTo(LinkedHashSet()) { it.trim().toIntOrNull() }
    }

    fun save(accountKey: String, ids: Collection<Int>) {
        prefs.edit().putString("fav_$accountKey", ids.joinToString(",")).apply()
    }
}
