package hr.kvit.ui.navigation

sealed class Screen(val route: String) {
    data object GroupList : Screen("groups")
    data object NewGroup : Screen("groups/new")
}
