package app.vyra.core.data.model

/** Dados de acesso ao serviço. A palavra-passe nunca aparece em logs (toString mascarado). */
data class Credentials(
    val serverUrl: String,
    val username: String,
    val password: String,
) {
    override fun toString(): String = "Credentials(serverUrl=$serverUrl, username=$username, password=***)"
}

/** Informação da conta devolvida pelo servidor. */
data class AccountInfo(
    val username: String,
    val status: String,
    val expiresAtEpochSeconds: Long?,
    val isTrial: Boolean,
    val activeConnections: Int?,
    val maxConnections: Int?,
)

enum class AuthError {
    InvalidServerUrl,
    ServerNotFound,
    Timeout,
    Network,
    Ssl,
    Redirected,
    WrongCredentials,
    ApiNotFound,
    ServerError,
    UnexpectedResponse,
    AccountExpired,
    AccountDisabled;

    /** Erros de ligação: não significam que as credenciais estejam erradas. */
    val isConnectivity: Boolean
        get() = this == ServerNotFound || this == Timeout || this == Network || this == ServerError
}

sealed interface AuthResult {
    data class Success(val account: AccountInfo) : AuthResult
    data class Failure(
        val error: AuthError,
        val expiresAtEpochSeconds: Long? = null,
    ) : AuthResult
}
