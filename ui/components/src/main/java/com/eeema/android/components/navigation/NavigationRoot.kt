package com.eeema.android.components.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration

@Composable
fun NavigationRoot(
    startRoute: NavKey,
    config: SavedStateConfiguration,
    addEntries: (EntryProviderScope<NavKey>, Navigator) -> Unit,
    onExit: () -> Unit = {},
) {
    val navigator = rememberNavigator(startRoute, config)

    NavDisplay(
        backStack = navigator.backStack,
        modifier = Modifier.fillMaxSize(),
        onBack = {
            if (navigator.canGoBack) {
                navigator.goBack()
            } else {
                onExit()
            }
        },
        entryProvider = entryProvider {
            addEntries(this, navigator)
        },
    )
}
