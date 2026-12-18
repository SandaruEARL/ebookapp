package com.earlixlabs.ebookapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.earlixlabs.ebookapp.presentation.detail.BookDetailScreen
import com.earlixlabs.ebookapp.presentation.list.BookListScreen
import com.earlixlabs.ebookapp.presentation.reader.ReaderScreen

object Routes {
    const val LIST = "books"
    const val DETAIL = "books/{id}"
    const val ARG_ID = "id"
    const val READ = "books/{id}/read"
    fun detail(id: Long) = "books/$id"
    fun read(id: Long) = "books/$id/read"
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
            BookDetailScreen(
                onBack = { nav.popBackStack() },
                onRead = { nav.navigate(Routes.read(it)) },
            )
        }
        composable(
            route = Routes.READ,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
        ) {
            ReaderScreen(onBack = { nav.popBackStack() })
        }
    }
}
