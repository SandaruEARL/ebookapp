package com.earlixlabs.ebookapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.earlixlabs.ebookapp.EbooksApp
import com.earlixlabs.ebookapp.presentation.auth.AuthScreen
import com.earlixlabs.ebookapp.presentation.detail.BookDetailScreen
import com.earlixlabs.ebookapp.presentation.list.BookListScreen
import com.earlixlabs.ebookapp.presentation.reader.ReaderScreen

object Routes {
    const val AUTH = "auth"
    const val LIST = "books"
    const val DETAIL = "books/{id}"
    const val ARG_ID = "id"
    const val READ = "books/{id}/read"
    fun detail(id: Long) = "books/$id"
    fun read(id: Long) = "books/$id/read"
}

@Composable
fun AppNavGraph() {
    val app = LocalContext.current.applicationContext as EbooksApp
    val nav = rememberNavController()
    // First launch (not signed in, no guest choice yet) starts on the auth screen.
    val start = remember { if (app.container.shouldShowWelcome()) Routes.AUTH else Routes.LIST }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.AUTH) {
            AuthScreen(
                onDone = {
                    nav.navigate(Routes.LIST) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(Routes.LIST) {
            BookListScreen(
                onBookClick = { nav.navigate(Routes.detail(it)) },
                onSignIn = { nav.navigate(Routes.AUTH) { launchSingleTop = true } },
            )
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
