package app.vyra.core.data.xtream

import android.util.JsonReader
import android.util.JsonToken
import app.vyra.core.data.model.LiveCategory
import app.vyra.core.data.model.LiveChannel
import java.io.InputStream
import java.io.InputStreamReader

internal class UnexpectedResponseException(message: String) : Exception(message)

/**
 * Leitura em streaming (pouca memória, mesmo com dezenas de milhares de canais).
 * Tolerante: ignora campos desconhecidos e aceita números ou texto.
 */
internal object XtreamParsers {

    fun parseCategories(input: InputStream): List<LiveCategory> {
        val result = ArrayList<LiveCategory>()
        JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            reader.isLenient = true
            reader.expectArray()
            while (reader.hasNext()) {
                if (reader.peek() != JsonToken.BEGIN_OBJECT) {
                    reader.skipValue()
                    continue
                }
                var id: String? = null
                var name: String? = null
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "category_id" -> id = reader.readText()
                        "category_name" -> name = reader.readText()
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                if (!id.isNullOrBlank() && !name.isNullOrBlank()) {
                    result.add(LiveCategory(id.trim(), name.trim()))
                }
            }
            reader.endArray()
        }
        return result
    }

    fun parseChannels(input: InputStream): List<LiveChannel> {
        val result = ArrayList<LiveChannel>()
        JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            reader.isLenient = true
            reader.expectArray()
            while (reader.hasNext()) {
                if (reader.peek() != JsonToken.BEGIN_OBJECT) {
                    reader.skipValue()
                    continue
                }
                var id: Int? = null
                var name: String? = null
                var icon: String? = null
                var category: String? = null
                var epg: String? = null
                var archive = false
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "stream_id" -> id = reader.readText()?.trim()?.toIntOrNull()
                        "name" -> name = reader.readText()
                        "stream_icon" -> icon = reader.readText()
                        "category_id" -> category = reader.readText()
                        "epg_channel_id" -> epg = reader.readText()
                        "tv_archive" -> archive = (reader.readText()?.trim()?.toIntOrNull() ?: 0) > 0
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                val channelId = id
                if (channelId != null && !name.isNullOrBlank()) {
                    result.add(
                        LiveChannel(
                            id = channelId,
                            name = name.trim(),
                            iconUrl = icon?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) },
                            categoryId = category?.trim()?.takeIf { it.isNotEmpty() },
                            epgId = epg?.trim()?.takeIf { it.isNotEmpty() },
                            hasArchive = archive,
                        )
                    )
                }
            }
            reader.endArray()
        }
        return result
    }

    private fun JsonReader.expectArray() {
        if (peek() != JsonToken.BEGIN_ARRAY) throw UnexpectedResponseException("Esperava uma lista")
        beginArray()
    }

    /** Lê texto, número ou booleano como String; null para null/estruturas. */
    private fun JsonReader.readText(): String? = when (peek()) {
        JsonToken.STRING, JsonToken.NUMBER -> nextString()
        JsonToken.BOOLEAN -> nextBoolean().toString()
        JsonToken.NULL -> {
            nextNull()
            null
        }
        else -> {
            skipValue()
            null
        }
    }
}
