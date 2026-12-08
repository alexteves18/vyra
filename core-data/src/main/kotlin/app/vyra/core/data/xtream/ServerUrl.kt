package app.vyra.core.data.xtream

import java.net.URI
import java.net.URISyntaxException

/** Normaliza o endereço escrito pelo utilizador para a base da API Xtream. */
object ServerUrl {

    private val knownSuffixes = listOf("/player_api.php", "/get.php", "/panel_api.php", "/c")

    /** Devolve "scheme://host[:porta][/caminho]" ou null se o endereço for inválido. */
    fun normalize(raw: String): String? {
        var text = raw.trim()
        if (text.isEmpty()) return null
        if (!text.contains("://")) text = "http://$text"

        val uri = try {
            URI(text)
        } catch (e: URISyntaxException) {
            return null
        }

        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return null
        val host = uri.host ?: return null
        val port = if (uri.port != -1) ":${uri.port}" else ""

        var path = uri.path.orEmpty().trimEnd('/')
        for (suffix in knownSuffixes) {
            if (path.endsWith(suffix, ignoreCase = true)) {
                path = path.dropLast(suffix.length)
            }
        }
        return "$scheme://$host$port$path"
    }
}
