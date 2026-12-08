package app.vyra.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.vyra.core.ui.components.VyraSymbol
import app.vyra.core.ui.components.vyraFocusEffect
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.core.ui.theme.VyraTheme

/** Ecrã de login, partilhado por telemóvel e TV (a diferença vem do VyraTheme). */
@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val form by viewModel.form.collectAsState()
    val dimens = VyraTheme.dimens
    val isTv = dimens.focusScale > 1f
    val focusManager = LocalFocusManager.current
    val serverFocus = remember { FocusRequester() }
    var showPassword by remember { mutableStateOf(false) }

    // Na TV, o foco começa logo no primeiro campo
    LaunchedEffect(Unit) {
        if (isTv) runCatching { serverFocus.requestFocus() }
    }

    val serverHint = if (form.server.isNotBlank() && !form.server.trim().startsWith("https://", ignoreCase = true)) {
        "Sem https:// a ligação não é cifrada."
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(dimens.screenMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VyraSymbol(size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Entrar",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Introduz os dados do teu serviço IPTV.",
                style = MaterialTheme.typography.bodyMedium,
                color = VyraTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))

            VyraTextField(
                value = form.server,
                onValueChange = viewModel::onServerChange,
                label = "Endereço do servidor",
                placeholder = "http://servidor.com:8080",
                error = form.serverError,
                hint = serverHint,
                enabled = !form.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.focusRequester(serverFocus),
            )
            Spacer(Modifier.height(12.dp))
            VyraTextField(
                value = form.username,
                onValueChange = viewModel::onUsernameChange,
                label = "Nome de utilizador",
                error = form.usernameError,
                enabled = !form.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(12.dp))
            VyraTextField(
                value = form.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Palavra-passe",
                error = form.passwordError,
                enabled = !form.isLoading,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    viewModel.login()
                }),
                trailing = {
                    TextButton(onClick = { showPassword = !showPassword }) {
                        Text(
                            text = if (showPassword) "Ocultar" else "Mostrar",
                            color = VyraPalette.PrimarySoft,
                        )
                    }
                },
            )

            form.formError?.let { message ->
                Spacer(Modifier.height(16.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(12.dp),
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = viewModel::login,
                enabled = !form.isLoading,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VyraPalette.Primary,
                    contentColor = Color.White,
                    disabledContainerColor = VyraPalette.Primary.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .vyraFocusEffect(MaterialTheme.shapes.medium),
            ) {
                if (form.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text("Entrar", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun VyraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    hint: String? = null,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    val supporting = error ?: hint
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        trailingIcon = trailing,
        isError = error != null,
        supportingText = supporting?.let { { Text(it) } },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = VyraPalette.TextPrimary,
            unfocusedTextColor = VyraPalette.TextPrimary,
            focusedBorderColor = VyraPalette.Primary,
            unfocusedBorderColor = VyraPalette.Outline,
            focusedLabelColor = VyraPalette.PrimarySoft,
            unfocusedLabelColor = VyraPalette.TextSecondary,
            cursorColor = VyraPalette.Primary,
            focusedPlaceholderColor = VyraPalette.TextSecondary,
            unfocusedPlaceholderColor = VyraPalette.TextSecondary,
        ),
    )
}
