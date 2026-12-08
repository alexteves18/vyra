package app.vyra.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.vyra.core.ui.theme.FormFactor
import app.vyra.core.ui.theme.VyraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VyraTheme(formFactor = FormFactor.Tv) {
                VyraTvApp()
            }
        }
    }
}
