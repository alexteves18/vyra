package app.vyra.feature.auth

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.ui.components.VyraLoading

/**
 * Porta de entrada da app: mostra carregamento, login ou o conteúdo (depois do login).
 * Igual para telemóvel e TV.
 */
@Composable
fun AuthGate(
    viewModel: AuthViewModel = viewModel(),
    loggedIn: @Composable (account: AccountInfo?, onLogout: () -> Unit) -> Unit,
) {
    val session by viewModel.session.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (val state = session) {
            SessionState.Loading -> VyraLoading()
            SessionState.LoggedOut -> LoginScreen(viewModel)
            is SessionState.LoggedIn -> loggedIn(state.account, viewModel::logout)
        }
    }
}
