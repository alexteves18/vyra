package app.vyra.mobile

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.vyra.core.ui.theme.FormFactor
import app.vyra.core.ui.theme.VyraTheme
import app.vyra.feature.auth.AuthGate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barras do sistema transparentes, com ícones claros (fundo escuro)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            VyraTheme(formFactor = FormFactor.Mobile) {
                AuthGate { account, onLogout ->
                    VyraMobileApp(account = account, onLogout = onLogout)
                }
            }
        }
    }
}
