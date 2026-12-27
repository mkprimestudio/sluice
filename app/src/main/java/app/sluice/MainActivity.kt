package app.sluice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.sluice.ui.FamilyTheme
import app.sluice.ui.SluiceApp

/** Sluice's accent: a slate blue, one of the family's accents. */
val SluiceAccent = androidx.compose.ui.graphics.Color(0xFF3A5A78)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            FamilyTheme(accent = SluiceAccent) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SluiceApp(accent = SluiceAccent)
                }
            }
        }
    }
}
