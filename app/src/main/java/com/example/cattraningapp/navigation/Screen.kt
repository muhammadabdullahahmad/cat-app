package com.example.cattraningapp.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Tutorials : Screen("tutorials")
    object TutorialDetail : Screen("tutorial/{trickId}") {
        fun createRoute(trickId: String) = "tutorial/$trickId"
    }
    object Clicker : Screen("clicker")
    object Progress : Screen("progress")
    object AddCat : Screen("add_cat")
    object EditCat : Screen("edit_cat/{catId}") {
        fun createRoute(catId: Long) = "edit_cat/$catId"
    }
    object CatDetail : Screen("cat/{catId}") {
        fun createRoute(catId: Long) = "cat/$catId"
    }
}
