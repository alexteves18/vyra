package app.vyra.feature.auth

import app.vyra.core.data.model.AuthError
import app.vyra.core.data.model.AuthResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(epochSeconds: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-PT")).format(Date(epochSeconds * 1000))

/** Mensagens de erro claras para o utilizador. */
fun AuthResult.Failure.userMessage(): String = when (error) {
    AuthError.InvalidServerUrl ->
        "O endereço do servidor não é válido. Exemplo: http://servidor.com:8080"
    AuthError.ServerNotFound ->
        "Não foi possível encontrar o servidor. Verifica o endereço e a ligação à internet."
    AuthError.Timeout ->
        "O servidor demorou demasiado a responder. Tenta novamente."
    AuthError.Network ->
        "Falha de ligação. Verifica a tua internet e o endereço (incluindo a porta)."
    AuthError.Ssl ->
        "Não foi possível estabelecer uma ligação segura (certificado inválido). Tenta com http:// se o teu fornecedor o indicar."
    AuthError.Redirected ->
        "O servidor redireciona para outro endereço. Tenta usar https:// no endereço."
    AuthError.WrongCredentials ->
        "Utilizador ou palavra-passe incorretos."
    AuthError.ApiNotFound ->
        "Não foi encontrada a API neste endereço. Confirma o endereço e a porta."
    AuthError.ServerError ->
        "O servidor está com problemas neste momento. Tenta mais tarde."
    AuthError.UnexpectedResponse ->
        "O servidor respondeu de forma inesperada. Confirma que é um serviço compatível (Xtream Codes)."
    AuthError.AccountExpired ->
        expiresAtEpochSeconds?.let { "A subscrição expirou em ${formatDate(it)}." }
            ?: "A subscrição expirou."
    AuthError.AccountDisabled ->
        "A conta está desativada. Contacta o teu fornecedor."
}
