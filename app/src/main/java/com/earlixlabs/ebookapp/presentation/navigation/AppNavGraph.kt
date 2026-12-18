package com.earlixlabs.ebookapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.earlixlabs.ebookapp.presentation.detail.BookDetailScreen
import com.earlixlabs.ebookapp.presentation.list.BookListScreen

object Routes {
    const val LIST = "books"
    const val DETAIL = "books/{id}"
    const val ARG_ID = "id"
    fun detail(id: Long) = "books/$id"
}

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            BookListScreen(onBookClick = { nav.navigate(Routes.detail(it)) })
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) {
            BookDetailScreen(onBack = { nav.popBackStack() })
        }
    }
}
