package app.vyra.feature.live

import app.vyra.core.data.model.DataError

fun DataError.userMessage(): String = when (this) {
    DataError.ServerNotFound -> "Não foi possível encontrar o servidor. Verifica a ligação à internet."
    DataError.Timeout -> "O servidor demorou demasiado a responder. Tenta novamente."
    DataError.Network -> "Falha de ligação. Verifica a tua internet."
    DataError.Ssl -> "Não foi possível estabelecer uma ligação segura ao servidor."
    DataError.Redirected -> "O servidor redirecionou o pedido. Termina sessão e entra de novo com https://."
    DataError.Unauthorized -> "A sessão já não é válida. Termina sessão em Definições e entra de novo."
    DataError.NotFound -> "O servidor não encontrou a lista de canais."
    DataError.ServerError -> "O servidor está com problemas neste momento. Tenta mais tarde."
    DataError.UnexpectedResponse -> "O servidor enviou dados inesperados."
    DataError.NoSession -> "Não há sessão iniciada."
}

fun channelCountLabel(count: Int): String = if (count == 1) "1 canal" else "$count canais"
