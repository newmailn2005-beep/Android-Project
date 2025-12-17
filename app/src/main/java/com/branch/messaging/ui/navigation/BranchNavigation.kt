package com.branch.messaging.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController

import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.branch.messaging.domain.model.AuthState
import com.branch.messaging.ui.screen.conversation.ConversationScreen
import com.branch.messaging.ui.screen.login.LoginScreen
import com.branch.messaging.ui.screen.threads.ThreadsScreen

@Composable
fun BranchNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.authState.collectAsState(initial = AuthState.Loading)
    
    androidx.navigation.compose.NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        builder = {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Threads.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Threads.route) {
            ThreadsScreen(
                onThreadClick = { threadId, userId ->
                    navController.navigate(Screen.Conversation.createRoute(threadId, userId))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Threads.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(
            route = Screen.Conversation.route,
            arguments = Screen.Conversation.arguments
        ) { backStackEntry ->
            val threadId = backStackEntry.arguments?.getInt("threadId") ?: 0
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            
            ConversationScreen(
                threadId = threadId,
                userId = userId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        }
    )
}