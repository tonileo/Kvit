package hr.kvit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import hr.kvit.ui.navigation.KvitNavHost
import hr.kvit.ui.theme.KvitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KvitTheme {
                Surface {
                    KvitNavHost()
                }
            }
        }
    }
}
