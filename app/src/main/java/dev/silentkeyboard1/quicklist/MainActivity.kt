package dev.silentkeyboard1.quicklist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.silentkeyboard1.quicklist.ui.MainScreen
import dev.silentkeyboard1.quicklist.ui.theme.QuicklistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuicklistTheme {
                MainScreen()
            }
        }
    }
}
