package app.vyra.core.ui.components

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import app.vyra.core.ui.theme.VyraPalette

/** Cores Vyra para campos de texto. */
@Composable
fun vyraTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = VyraPalette.TextPrimary,
    unfocusedTextColor = VyraPalette.TextPrimary,
    focusedBorderColor = VyraPalette.Primary,
    unfocusedBorderColor = VyraPalette.Outline,
    focusedLabelColor = VyraPalette.PrimarySoft,
    unfocusedLabelColor = VyraPalette.TextSecondary,
    cursorColor = VyraPalette.Primary,
    focusedPlaceholderColor = VyraPalette.TextSecondary,
    unfocusedPlaceholderColor = VyraPalette.TextSecondary,
)
