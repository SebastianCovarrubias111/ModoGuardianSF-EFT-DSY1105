package cl.duoc.modoguardian

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import cl.duoc.modoguardian.presentation.navigation.AppNavigation
import cl.duoc.modoguardian.presentation.ui.theme.ModoGuardianTheme
import cl.duoc.modoguardian.presentation.viewmodel.fabricaViewModels

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ModoGuardianApp).container
        val fabrica = fabricaViewModels(container)
        setContent {
            ModoGuardianTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(container, fabrica)
                }
            }
        }
    }
}
