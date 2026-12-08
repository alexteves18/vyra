package app.vyra.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.vyra.core.ui.theme.FormFactor
import app.vyra.core.ui.theme.VyraTheme
import app.vyra.feature.auth.AuthGate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VyraTheme(formFactor = FormFactor.Tv) {
                AuthGate { account, onLogout ->
                    VyraTvApp(account = account, onLogout = onLogout)
                }
            }
        }
    }
}
