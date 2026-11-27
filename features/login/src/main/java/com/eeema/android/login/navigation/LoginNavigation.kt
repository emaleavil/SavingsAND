package com.eeema.android.login.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import com.eeema.android.components.navigation.Navigator
import com.eeema.android.home.api.Home
import com.eeema.android.login.LoginScreen
import com.eeema.android.login.LoginType
import com.eeema.android.login.api.SignIn
import com.eeema.android.login.api.SignUp
import kotlinx.serialization.modules.PolymorphicModuleBuilder

/**
 * Single place where a successful sign-in/sign-up is translated into a back stack policy.
 * If Firebase auth introduces a pending destination, the redirect logic belongs here.
 */
internal fun Navigator.onAuthenticated() {
    replaceRoot(Home)
}

fun EntryProviderScope<NavKey>.loginEntries(navigator: Navigator) {
    entry<SignIn> {
        LoginScreen(
            type = LoginType.SignIn,
            onSignUp = { navigator.navigate(SignUp) },
            onBack = navigator::goBack,
            onAuthenticated = { navigator.onAuthenticated() },
        )
    }
    entry<SignUp>(
        metadata = metadata {
            put(NavDisplay.TransitionKey) {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(1000),
                ) togetherWith ExitTransition.KeepUntilTransitionsFinished
            }
            put(NavDisplay.PopTransitionKey) {
                EnterTransition.None togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(1000),
                    )
            }
            put(NavDisplay.PredictivePopTransitionKey) {
                EnterTransition.None togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(1000),
                    )
            }
        },
    ) {
        LoginScreen(
            type = LoginType.SignUp,
            onSignUp = {},
            onBack = navigator::goBack,
            onAuthenticated = { navigator.onAuthenticated() },
        )
    }
}

fun PolymorphicModuleBuilder<NavKey>.addLoginSubclasses() = with(this) {
    subclass(SignIn::class, SignIn.serializer())
    subclass(SignUp::class, SignUp.serializer())
}
