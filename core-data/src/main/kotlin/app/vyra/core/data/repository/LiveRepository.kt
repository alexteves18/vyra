package app.vyra.core.data.repository

import android.content.Context
import android.util.JsonWriter
import app.vyra.core.data.model.ApiResult
import app.vyra.core.data.model.Credentials
import app.vyra.core.data.model.DataError
import app.vyra.core.data.model.LiveSnapshot
import app.vyra.core.data.security.SecureCredentialStore
import app.vyra.core.data.xtream.XtreamApi
import app.vyra.core.data.xtream.XtreamParsers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.security.MessageDigest

/**
 * Obtém categorias e canais com o mínimo de pedidos:
 * memória, depois disco (válido durante 6 horas), e só então o servidor.
 * Se o servidor falhar por ligação, usa os dados guardados (marcados como antigos).
 */
class LiveRepository(
    context: Context,
    private val api: XtreamApi = XtreamApi(),
    private val store: SecureCredentialStore = SecureCredentialStore(context),
) {

    private val cacheRoot = File(context.applicationContext.cacheDir, LIVE_CACHE_DIR)

    @Volatile
    private var memory: LiveSnapshot? = null

    fun clearMemory() {
        memory = null
    }

    fun isStale(snapshot: LiveSnapshot): Boolean =
        System.currentTimeMillis() - snapshot.fetchedAtMillis > MAX_AGE_MS

    suspend fun load(force: Boolean): ApiResult<LiveSnapshot> = withContext(Dispatchers.Default) {
        val credentials = withContext(Dispatchers.IO) { store.load() }
            ?: return@withContext ApiResult.Failure(DataError.NoSession)
        val key = accountKey(credentials)
        val now = System.currentTimeMillis()

        if (!force) {
            val inMemory = memory
            if (inMemory != null && inMemory.accountKey == key && now - inMemory.fetchedAtMillis <= MAX_AGE_MS) {
                return@withContext ApiResult.Success(inMemory)
            }
            val fromDisk = withContext(Dispatchers.IO) { readDisk(key) }
            if (fromDisk != null && now - fromDisk.fetchedAtMillis <= MAX_AGE_MS) {
                memory = fromDisk
                return@withContext ApiResult.Success(fromDisk)
            }
        }

        val (categoriesResult, channelsResult) = coroutineScope {
            val categories = async { api.liveCategories(credentials) }
            val channels = async { api.liveStreams(credentials) }
            categories.await() to channels.await()
        }

        if (categoriesResult is ApiResult.Success && channelsResult is ApiResult.Success) {
            val snapshot = LiveSnapshot(key, now, categoriesResult.value, channelsResult.value)
            memory = snapshot
            withContext(Dispatchers.IO) { writeDisk(snapshot) }
            return@withContext ApiResult.Success(snapshot)
        }

        val error = when {
            categoriesResult is ApiResult.Failure -> categoriesResult.error
            channelsResult is ApiResult.Failure -> channelsResult.error
            else -> DataError.UnexpectedResponse
        }

        // Sem ligação: usa os dados guardados, se existirem
        if (error != DataError.Unauthorized) {
            val old = memory?.takeIf { it.accountKey == key } ?: withContext(Dispatchers.IO) { readDisk(key) }
            if (old != null) {
                memory = old
                return@withContext ApiResult.Success(old.asStale())
            }
        }
        ApiResult.Failure(error)
    }

    // ---------- cache em disco (sem dados sensíveis) ----------

    private fun readDisk(key: String): LiveSnapshot? {
        val dir = File(cacheRoot, key)
        val categoriesFile = File(dir, "categories.json")
        val channelsFile = File(dir, "channels.json")
        if (!categoriesFile.isFile || !channelsFile.isFile) return null
        return try {
            val categories = categoriesFile.inputStream().use { XtreamParsers.parseCategories(it) }
            val channels = channelsFile.inputStream().use { XtreamParsers.parseChannels(it) }
            LiveSnapshot(key, channelsFile.lastModified(), categories, channels)
        } catch (e: Exception) {
            dir.deleteRecursively()
            null
        }
    }

    private fun writeDisk(snapshot: LiveSnapshot) {
        try {
            val dir = File(cacheRoot, snapshot.accountKey)
            dir.mkdirs()

            val categoriesTmp = File(dir, "categories.json.tmp")
            JsonWriter(OutputStreamWriter(FileOutputStream(categoriesTmp), Charsets.UTF_8)).use { w ->
                w.beginArray()
                for (c in snapshot.categories) {
                    w.beginObject()
                    w.name("category_id").value(c.id)
                    w.name("category_name").value(c.name)
                    w.endObject()
                }
                w.endArray()
            }
            categoriesTmp.renameTo(File(dir, "categories.json"))

            val channelsTmp = File(dir, "channels.json.tmp")
            JsonWriter(OutputStreamWriter(FileOutputStream(channelsTmp), Charsets.UTF_8)).use { w ->
                w.beginArray()
                for (c in snapshot.channels) {
                    w.beginObject()
                    w.name("stream_id").value(c.id.toLong())
                    w.name("name").value(c.name)
                    if (c.iconUrl != null) w.name("stream_icon").value(c.iconUrl)
                    if (c.categoryId != null) w.name("category_id").value(c.categoryId)
                    if (c.epgId != null) w.name("epg_channel_id").value(c.epgId)
                    w.name("tv_archive").value(if (c.hasArchive) 1L else 0L)
                    w.endObject()
                }
                w.endArray()
            }
            channelsTmp.renameTo(File(dir, "channels.json"))
        } catch (e: Exception) {
            // A cache é opcional: se falhar, a app continua a funcionar
        }
    }

    private fun accountKey(credentials: Credentials): String {
        val raw = credentials.serverUrl.lowercase() + "|" + credentials.username
        val hash = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }.take(16)
    }

    private companion object {
        const val MAX_AGE_MS = 6L * 60 * 60 * 1000
    }
}
