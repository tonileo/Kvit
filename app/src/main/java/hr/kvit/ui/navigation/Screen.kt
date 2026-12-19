package hr.kvit.ui.navigation

sealed class Screen(val route: String) {
    data object GroupList : Screen("groups")
    data object NewGroup : Screen("groups/new")
    data object GroupDetail : Screen("groups/{groupId}") {
        const val ARG_GROUP_ID = "groupId"
        fun createRoute(groupId: Long) = "groups/$groupId"
    }
    data object AddExpense : Screen("groups/{groupId}/expenses/new") {
        const val ARG_GROUP_ID = "groupId"
        fun createRoute(groupId: Long) = "groups/$groupId/expenses/new"
    }
    data object EditGroup: Screen("groups/{groupId}/edit") {
        const val ARG_GROUP_ID = "groupId"
        fun createRoute(groupId: Long) = "groups/$groupId/edit"
    }
}
