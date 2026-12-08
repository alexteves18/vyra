package app.vyra.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme

/** Dados da conta + terminar sessão. Usado em Definições (telemóvel e TV). */
@Composable
fun AccountScreen(
    account: AccountInfo?,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(VyraTheme.dimens.screenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Text(
                text = "Conta",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.large)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                if (account == null) {
                    Text(
                        text = "Sem ligação: não foi possível verificar a conta agora.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VyraTheme.colors.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    InfoRow("Utilizador", account.username)
                    InfoRow("Estado", translateStatus(account.status))
                    InfoRow(
                        "Válida até",
                        account.expiresAtEpochSeconds?.let { formatDate(it) } ?: "Sem limite",
                    )
                    if (account.maxConnections != null) {
                        InfoRow(
                            "Ligações",
                            "${account.activeConnections ?: 0} de ${account.maxConnections}",
                        )
                    }
                    if (account.isTrial) InfoRow("Tipo", "Teste")
                }
            }

            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onLogout,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, VyraPalette.Outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VyraPalette.TextPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .vyraFocusEffect(MaterialTheme.shapes.medium),
            ) {
                Text("Terminar sessão", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = VyraTheme.colors.textSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

private fun translateStatus(status: String): String = when {
    status.equals("Active", ignoreCase = true) -> "Ativa"
    status.equals("Expired", ignoreCase = true) -> "Expirada"
    else -> status
}
