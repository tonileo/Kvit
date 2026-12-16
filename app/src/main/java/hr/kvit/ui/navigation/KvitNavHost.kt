package hr.kvit.ui.navigation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun KvitNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.GroupList.route,
        modifier = modifier
    ) {
        composable(Screen.GroupList.route) {
            Button(onClick = { navController.navigate(Screen.NewGroup.route) }) {
                Text("Popis grupa")
            }
        }
        composable(Screen.NewGroup.route) {
            Button(onClick = { navController.popBackStack() }) {
                Text("Nova grupa")
            }
        }
    }
}
