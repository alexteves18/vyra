package app.vyra.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.data.model.AuthResult
import app.vyra.core.data.repository.AuthRepository
import app.vyra.core.data.xtream.ServerUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState

    /** account == null: sessão guardada, mas sem ligação para a verificar agora. */
    data class LoggedIn(val account: AccountInfo?) : SessionState
}

data class LoginFormState(
    val server: String = "",
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val serverError: String? = null,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application)

    private val _session = MutableStateFlow<SessionState>(SessionState.Loading)
    val session: StateFlow<SessionState> = _session.asStateFlow()

    private val _form = MutableStateFlow(LoginFormState())
    val form: StateFlow<LoginFormState> = _form.asStateFlow()

    init {
        restoreSession()
    }

    fun onServerChange(value: String) = _form.update { it.copy(server = value, serverError = null, formError = null) }
    fun onUsernameChange(value: String) = _form.update { it.copy(username = value, usernameError = null, formError = null) }
    fun onPasswordChange(value: String) = _form.update { it.copy(password = value, passwordError = null, formError = null) }

    fun login() {
        val current = _form.value
        if (current.isLoading) return

        val serverError = when {
            current.server.isBlank() -> "Indica o endereço do servidor."
            ServerUrl.normalize(current.server) == null ->
                "Endereço inválido. Exemplo: http://servidor.com:8080"
            else -> null
        }
        val usernameError = if (current.username.isBlank()) "Indica o nome de utilizador." else null
        val passwordError = if (current.password.isEmpty()) "Indica a palavra-passe." else null

        if (serverError != null || usernameError != null || passwordError != null) {
            _form.update {
                it.copy(
                    serverError = serverError,
                    usernameError = usernameError,
                    passwordError = passwordError,
                    formError = null,
                )
            }
            return
        }

        _form.update {
            it.copy(isLoading = true, serverError = null, usernameError = null, passwordError = null, formError = null)
        }

        viewModelScope.launch {
            when (val result = repository.login(current.server, current.username, current.password)) {
                is AuthResult.Success -> {
                    // Limpa a palavra-passe da memória do formulário
                    _form.value = LoginFormState(server = current.server, username = current.username)
                    _session.value = SessionState.LoggedIn(result.account)
                }
                is AuthResult.Failure -> {
                    _form.update { it.copy(isLoading = false, formError = result.userMessage()) }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _session.value = SessionState.LoggedOut
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val saved = repository.savedCredentials()
            if (saved == null) {
                _session.value = SessionState.LoggedOut
                return@launch
            }
            when (val result = repository.verify(saved)) {
                is AuthResult.Success -> _session.value = SessionState.LoggedIn(result.account)
                is AuthResult.Failure -> {
                    if (result.error.isConnectivity) {
                        // Sem ligação: mantém a sessão, tenta de novo mais tarde
                        _session.value = SessionState.LoggedIn(null)
                    } else {
                        repository.logout()
                        _form.update {
                            it.copy(server = saved.serverUrl, username = saved.username, formError = result.userMessage())
                        }
                        _session.value = SessionState.LoggedOut
                    }
                }
            }
        }
    }
}
