package io.soheilrezvani.marktplatz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.soheilrezvani.marktplatz.designsystem.core.theme.MarktplatzTheme
import io.soheilrezvani.marktplatz.navigation.MarktplatzNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarktplatzTheme {
                MarktplatzNavHost()
            }
        }
    }
}
