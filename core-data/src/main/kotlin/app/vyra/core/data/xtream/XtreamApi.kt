package app.vyra.core.data.xtream

import android.util.MalformedJsonException
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.data.model.ApiResult
import app.vyra.core.data.model.AuthError
import app.vyra.core.data.model.AuthResult
import app.vyra.core.data.model.Credentials
import app.vyra.core.data.model.DataError
import app.vyra.core.data.model.LiveCategory
import app.vyra.core.data.model.LiveChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Comunicação com a API Xtream Codes (player_api.php).
 * Nesta etapa: apenas autenticação. Nunca regista credenciais em logs.
 */
class XtreamApi {

    suspend fun authenticate(credentials: Credentials): AuthResult = withContext(Dispatchers.IO) {
        try {
            val query = "username=${encode(credentials.username)}&password=${encode(credentials.password)}"
            val url = URL("${credentials.serverUrl}/player_api.php?$query")
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "Vyra/0.2")

                val code = connection.responseCode
                when {
                    code == 401 || code == 403 -> AuthResult.Failure(AuthError.WrongCredentials)
                    code == 404 -> AuthResult.Failure(AuthError.ApiNotFound)
                    code in 301..308 -> AuthResult.Failure(AuthError.Redirected)
                    code in 500..599 -> AuthResult.Failure(AuthError.ServerError)
                    code != 200 -> AuthResult.Failure(AuthError.UnexpectedResponse)
                    else -> parseLogin(readBody(connection.inputStream), credentials.username)
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: UnknownHostException) {
            AuthResult.Failure(AuthError.ServerNotFound)
        } catch (e: SocketTimeoutException) {
            AuthResult.Failure(AuthError.Timeout)
        } catch (e: SSLException) {
            AuthResult.Failure(AuthError.Ssl)
        } catch (e: MalformedURLException) {
            AuthResult.Failure(AuthError.InvalidServerUrl)
        } catch (e: JSONException) {
            AuthResult.Failure(AuthError.UnexpectedResponse)
        } catch (e: IOException) {
            AuthResult.Failure(AuthError.Network)
        }
    }

    suspend fun liveCategories(credentials: Credentials): ApiResult<List<LiveCategory>> =
        fetch(credentials, "get_live_categories", XtreamParsers::parseCategories)

    suspend fun liveStreams(credentials: Credentials): ApiResult<List<LiveChannel>> =
        fetch(credentials, "get_live_streams", XtreamParsers::parseChannels)

    private suspend fun <T> fetch(
        credentials: Credentials,
        action: String,
        parse: (InputStream) -> T,
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            val query = "username=${encode(credentials.username)}&password=${encode(credentials.password)}&action=$action"
            val url = URL("${credentials.serverUrl}/player_api.php?$query")
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = LIST_READ_TIMEOUT_MS
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "Vyra/0.3")

                val code = connection.responseCode
                when {
                    code == 401 || code == 403 -> ApiResult.Failure(DataError.Unauthorized)
                    code == 404 -> ApiResult.Failure(DataError.NotFound)
                    code in 301..308 -> ApiResult.Failure(DataError.Redirected)
                    code in 500..599 -> ApiResult.Failure(DataError.ServerError)
                    code != 200 -> ApiResult.Failure(DataError.UnexpectedResponse)
                    else -> ApiResult.Success(parse(connection.inputStream))
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: UnknownHostException) {
            ApiResult.Failure(DataError.ServerNotFound)
        } catch (e: SocketTimeoutException) {
            ApiResult.Failure(DataError.Timeout)
        } catch (e: SSLException) {
            ApiResult.Failure(DataError.Ssl)
        } catch (e: MalformedURLException) {
            ApiResult.Failure(DataError.UnexpectedResponse)
        } catch (e: MalformedJsonException) {
            ApiResult.Failure(DataError.UnexpectedResponse)
        } catch (e: UnexpectedResponseException) {
            ApiResult.Failure(DataError.UnexpectedResponse)
        } catch (e: IllegalStateException) {
            ApiResult.Failure(DataError.UnexpectedResponse)
        } catch (e: IOException) {
            ApiResult.Failure(DataError.Network)
        }
    }

    private fun parseLogin(body: String, fallbackUsername: String): AuthResult {
        val root = JSONObject(body)
        val user = root.optJSONObject("user_info")
            ?: return AuthResult.Failure(AuthError.UnexpectedResponse)

        if (user.optInt("auth", 0) != 1) {
            return AuthResult.Failure(AuthError.WrongCredentials)
        }

        val status = user.optString("status", "").trim()
        val expires = user.optString("exp_date", "").toLongOrNull()

        return when {
            status.equals("Expired", ignoreCase = true) ->
                AuthResult.Failure(AuthError.AccountExpired, expires)

            status.isEmpty() || status.equals("Active", ignoreCase = true) ->
                AuthResult.Success(
                    AccountInfo(
                        username = user.optString("username", fallbackUsername),
                        status = if (status.isEmpty()) "Active" else status,
                        expiresAtEpochSeconds = expires,
                        isTrial = user.optString("is_trial", "0") == "1",
                        activeConnections = user.optString("active_cons", "").toIntOrNull(),
                        maxConnections = user.optString("max_connections", "").toIntOrNull(),
                    )
                )

            else -> AuthResult.Failure(AuthError.AccountDisabled)
        }
    }

    private fun readBody(stream: InputStream): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        stream.use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_BODY_BYTES) throw JSONException("Resposta demasiado grande")
                out.write(buffer, 0, read)
            }
        }
        return out.toString("UTF-8")
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 15_000
        const val LIST_READ_TIMEOUT_MS = 60_000
        const val MAX_BODY_BYTES = 1_000_000
    }
}
