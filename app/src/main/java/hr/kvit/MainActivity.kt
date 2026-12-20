package hr.kvit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import hr.kvit.ui.navigation.KvitNavHost
import hr.kvit.ui.theme.KvitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KvitTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    KvitNavHost()
                }
            }
        }
    }
}
