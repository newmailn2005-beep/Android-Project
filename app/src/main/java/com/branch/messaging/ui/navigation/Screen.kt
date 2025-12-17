package com.branch.messaging.ui.navigation

import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(
    val route: String,
    val arguments: List<NamedNavArgument> = emptyList()
) {
    object Login : Screen("login")
    
    object Threads : Screen("threads")
    
    object Conversation : Screen(
        route = "conversation/{threadId}/{userId}",
        arguments = listOf(
            navArgument("threadId") { type = NavType.IntType },
            navArgument("userId") { type = NavType.StringType }
        )
    ) {
        fun createRoute(threadId: Int, userId: String) = "conversation/$threadId/$userId"
    }
}