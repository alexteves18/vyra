package app.vyra.mobile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.vyra.core.data.model.AccountInfo
import app.vyra.core.ui.components.PlaceholderScreen
import app.vyra.core.ui.navigation.VyraDestination
import app.vyra.core.ui.theme.VyraPalette
import app.vyra.feature.auth.AccountScreen

@Composable
fun VyraMobileApp(account: AccountInfo?, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                VyraDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VyraPalette.PrimarySoft,
                            selectedTextColor = VyraPalette.PrimarySoft,
                            indicatorColor = VyraPalette.Primary.copy(alpha = 0.2f),
                            unselectedIconColor = VyraPalette.TextSecondary,
                            unselectedTextColor = VyraPalette.TextSecondary,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = VyraDestination.Inicio.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(VyraDestination.Inicio.route) {
                PlaceholderScreen("Vyra", "Sessão iniciada. As categorias e os canais chegam na próxima etapa.")
            }
            composable(VyraDestination.Canais.route) {
                PlaceholderScreen("Canais", "Aqui vão aparecer as categorias e os canais.")
            }
            composable(VyraDestination.Pesquisa.route) {
                PlaceholderScreen("Pesquisa", "Pesquisa de canais por nome.")
            }
            composable(VyraDestination.Favoritos.route) {
                PlaceholderScreen("Favoritos", "Os teus canais favoritos.")
            }
            composable(VyraDestination.Definicoes.route) {
                AccountScreen(account = account, onLogout = onLogout)
            }
        }
    }
}
