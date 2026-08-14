package com.hasancbngl.testclaude.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hasancbngl.testclaude.domain.NEW_TODO_ID
import com.hasancbngl.testclaude.ui.detail.TodoDetailScreen
import com.hasancbngl.testclaude.ui.list.TodoListScreen

@Composable
fun TodoNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = TodoRoutes.LIST) {

        composable(TodoRoutes.LIST) {
            TodoListScreen(
                onAddTodo = { navController.navigateOnce(TodoRoutes.detail()) },
                onTodoClick = { todoId -> navController.navigateOnce(TodoRoutes.detail(todoId)) },
            )
        }

        composable(
            route = TodoRoutes.DETAIL,
            arguments = listOf(
                navArgument(TodoRoutes.ARG_TODO_ID) {
                    type = NavType.LongType
                    defaultValue = NEW_TODO_ID
                },
            ),
        ) {
            TodoDetailScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

/**
 * Navigates only if the current destination is resumed, which swallows the duplicate navigation a
 * fast double tap would otherwise cause.
 */
private fun NavHostController.navigateOnce(route: String) {
    val isResumed = currentBackStackEntry
        ?.lifecycle
        ?.currentState
        ?.isAtLeast(Lifecycle.State.RESUMED) == true
    if (isResumed) navigate(route)
}
