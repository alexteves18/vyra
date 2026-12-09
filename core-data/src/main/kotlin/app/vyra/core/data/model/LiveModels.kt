package app.vyra.core.data.model

import java.text.Normalizer

data class LiveCategory(
    val id: String,
    val name: String,
)

data class LiveChannel(
    val id: Int,
    val name: String,
    val iconUrl: String?,
    val categoryId: String?,
    val epgId: String?,
    val hasArchive: Boolean,
) {
    /** Nome sem acentos e em minúsculas, para pesquisa rápida. */
    val searchKey: String = normalizeForSearch(name)
}

private val DIACRITICS = Regex("\\p{Mn}+")

fun normalizeForSearch(text: String): String =
    DIACRITICS.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "").lowercase().trim()

/**
 * Fotografia dos dados de televisão em direto de uma conta.
 * Tudo é calculado uma só vez ao criar (contagens, agrupamentos), para a interface ser rápida.
 */
class LiveSnapshot(
    val accountKey: String,
    val fetchedAtMillis: Long,
    rawCategories: List<LiveCategory>,
    rawChannels: List<LiveChannel>,
    val isStale: Boolean = false,
) {
    val channels: List<LiveChannel> = rawChannels.distinctBy { it.id }

    val categories: List<LiveCategory> = run {
        val base = rawCategories.distinctBy { it.id }
        val known = base.mapTo(HashSet()) { it.id }
        val missing = channels.mapNotNull { it.categoryId }
            .distinct()
            .filter { it !in known }
            .map { LiveCategory(it, "Categoria $it") }
        base + missing
    }

    val channelsById: Map<Int, LiveChannel> = channels.associateBy { it.id }
    val channelsByCategory: Map<String, List<LiveChannel>> = channels.groupBy { it.categoryId ?: "" }
    private val categoryNames: Map<String, String> = categories.associate { it.id to it.name }

    fun countFor(categoryId: String): Int = channelsByCategory[categoryId]?.size ?: 0

    fun categoryName(categoryId: String?): String? = categoryId?.let { categoryNames[it] }

    /** Pesquisa por nome (sem acentos; todas as palavras têm de existir). */
    fun search(query: String, limit: Int = 300): List<LiveChannel> {
        val tokens = normalizeForSearch(query).split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        val result = ArrayList<LiveChannel>()
        for (channel in channels) {
            if (tokens.all { channel.searchKey.contains(it) }) {
                result.add(channel)
                if (result.size >= limit) break
            }
        }
        return result
    }

    fun asStale(): LiveSnapshot = LiveSnapshot(accountKey, fetchedAtMillis, categories, channels, isStale = true)
}

enum class DataError {
    ServerNotFound,
    Timeout,
    Network,
    Ssl,
    Redirected,
    Unauthorized,
    NotFound,
    ServerError,
    UnexpectedResponse,
    NoSession,
}

sealed interface ApiResult<out T> {
    data class Success<out T>(val value: T) : ApiResult<T>
    data class Failure(val error: DataError) : ApiResult<Nothing>
}
