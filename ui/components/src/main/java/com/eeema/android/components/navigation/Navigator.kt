package com.eeema.android.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration

/**
 * Owns the navigation state so that composables only express navigation
 * intentions instead of mutating the back stack themselves.
 */
class Navigator internal constructor(
    val backStack: NavBackStack<NavKey>,
) {
    val canGoBack: Boolean
        get() = backStack.size > 1

    fun navigate(to: NavKey) {
        backStack.add(to)
    }

    fun goBack() {
        if (canGoBack) {
            backStack.removeLastOrNull()
        }
    }

    fun replaceRoot(with: NavKey) {
        backStack.clear()
        backStack.add(with)
    }
}

@Composable
fun rememberNavigator(
    startRoute: NavKey,
    config: SavedStateConfiguration,
): Navigator {
    val backStack = rememberNavBackStack(
        configuration = config,
        elements = arrayOf(startRoute),
    )
    return remember(backStack) { Navigator(backStack) }
}
