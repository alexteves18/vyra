package app.vyra.core.data.repository

import android.content.Context
import app.vyra.core.data.model.AuthError
import app.vyra.core.data.model.AuthResult
import app.vyra.core.data.model.Credentials
import app.vyra.core.data.security.SecureCredentialStore
import app.vyra.core.data.xtream.ServerUrl
import app.vyra.core.data.xtream.XtreamApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Junta a API e o armazenamento seguro. A interface só fala com esta classe. */
class AuthRepository(
    context: Context,
    private val api: XtreamApi = XtreamApi(),
    private val store: SecureCredentialStore = SecureCredentialStore(context),
) {

    private val appContext = context.applicationContext

    /** Autentica e, se correr bem, guarda as credenciais cifradas. */
    suspend fun login(serverInput: String, username: String, password: String): AuthResult {
        val serverUrl = ServerUrl.normalize(serverInput)
            ?: return AuthResult.Failure(AuthError.InvalidServerUrl)
        val credentials = Credentials(serverUrl, username.trim(), password)

        val result = api.authenticate(credentials)
        if (result is AuthResult.Success) {
            withContext(Dispatchers.IO) { store.save(credentials) }
        }
        return result
    }

    suspend fun savedCredentials(): Credentials? = withContext(Dispatchers.IO) { store.load() }

    /** Volta a validar credenciais já guardadas (arranque da app). */
    suspend fun verify(credentials: Credentials): AuthResult = api.authenticate(credentials)

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            store.clear()
            // Apaga também os dados de canais guardados em cache
            File(appContext.cacheDir, LIVE_CACHE_DIR).deleteRecursively()
        }
    }
}
