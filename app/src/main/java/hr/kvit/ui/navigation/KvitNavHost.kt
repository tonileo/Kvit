package hr.kvit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hr.kvit.ui.expenseform.ExpenseFormRoute
import hr.kvit.ui.groupdetail.GroupDetailRoute
import hr.kvit.ui.grouplist.GroupListRoute
import hr.kvit.ui.newgroup.NewGroupRoute

@Composable
fun KvitNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.GroupList.route,
        modifier = modifier
    ) {
        composable(Screen.GroupList.route) {
            GroupListRoute(
                onNewGroup = { navController.navigate(Screen.NewGroup.route) },
                onGroupClick = { navController.navigate(Screen.GroupDetail.createRoute(it)) },
                onEditGroup = { navController.navigate(Screen.EditGroup.createRoute(it)) },
            )
        }
        composable(
            route = Screen.GroupDetail.route,
            arguments = listOf(navArgument(Screen.GroupDetail.ARG_GROUP_ID) { type = NavType.LongType }),
        ) { entry ->
            val groupId = checkNotNull(entry.arguments).getLong(Screen.GroupDetail.ARG_GROUP_ID)
            GroupDetailRoute(
                onBack = { navController.popBackStack() },
                onAddExpense = { navController.navigate(Screen.AddExpense.createRoute(it)) },
                onEditExpense = { navController.navigate(Screen.EditExpense.createRoute(groupId, it)) },
            )
        }
        composable(
            route = Screen.EditExpense.route,
            arguments = listOf(
                navArgument(Screen.EditExpense.ARG_GROUP_ID) { type = NavType.LongType },
                navArgument(Screen.EditExpense.ARG_EXPENSE_ID) { type = NavType.LongType },
            ),
        ) {
            ExpenseFormRoute(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.AddExpense.route,
            arguments = listOf(navArgument(Screen.AddExpense.ARG_GROUP_ID) { type = NavType.LongType }),
        ) {
            ExpenseFormRoute(onBack = { navController.popBackStack() })
        }
        composable(Screen.NewGroup.route) {
            NewGroupRoute(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.EditGroup.route,
            arguments = listOf(navArgument(Screen.EditGroup.ARG_GROUP_ID) { type = NavType.LongType }),
        ) {
            NewGroupRoute(onBack = { navController.popBackStack() })
        }
    }
}
