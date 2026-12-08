package app.vyra.core.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** Secções principais da Vyra, partilhadas entre telemóvel e TV. */
enum class VyraDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Inicio("inicio", "Início", Icons.Filled.Home),
    Canais("canais", "Canais", Icons.AutoMirrored.Filled.List),
    Pesquisa("pesquisa", "Pesquisa", Icons.Filled.Search),
    Favoritos("favoritos", "Favoritos", Icons.Filled.Favorite),
    Definicoes("definicoes", "Definições", Icons.Filled.Settings),
}
