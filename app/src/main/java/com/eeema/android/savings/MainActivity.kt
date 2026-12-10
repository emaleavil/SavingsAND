package com.eeema.android.savings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.eeema.android.add.navigation.addAddSubclasses
import com.eeema.android.add.navigation.addEntries
import com.eeema.android.components.navigation.NavigationRoot
import com.eeema.android.home.api.Home
import com.eeema.android.home.navigation.addHomeSubclasses
import com.eeema.android.home.navigation.homeEntries
import com.eeema.android.login.api.SignIn
import com.eeema.android.login.navigation.addLoginSubclasses
import com.eeema.android.login.navigation.loginEntries
import com.eeema.android.savings.session.SessionScopesViewModel
import com.eeema.android.savings.startup.StartupState
import com.eeema.android.savings.startup.StartupViewModel
import com.eeema.android.settings.navigation.addSettingsSubclasses
import com.eeema.android.settings.navigation.settingsEntries
import com.eeema.android.theme.SavingsTheme
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val startupViewModel: StartupViewModel by viewModel()
    private val sessionScopes: SessionScopesViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setKeepOnScreenCondition {
            startupViewModel.state.value is StartupState.Loading
        }
        setContent {
            SavingsTheme {
                val state by startupViewModel.state.collectAsStateWithLifecycle()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    when (state) {
                        StartupState.Loading -> Unit
                        else -> SessionContent(state)
                    }
                }
            }
        }
    }

    @Composable
    private fun SessionContent(state: StartupState) {
        AnimatedContent(
            targetState = state,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val loggingOut = initialState == StartupState.Authenticated &&
                        targetState == StartupState.Unauthenticated

                val enter = slideInHorizontally(
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                    initialOffsetX = { fullWidth ->
                        if (loggingOut) -fullWidth else fullWidth
                    },
                ) + fadeIn(tween(durationMillis = 1000))

                enter togetherWith fadeOut(tween(durationMillis = 500))
            },
            label = "sessionTransition",
        ) { target ->
            val sessionOwner = sessionScopes.ownerFor(target)
            if (sessionOwner != null) {
                ClearSessionStoreOnDispose(
                    viewModelStoreOwner = sessionOwner,
                    sessionState = target,
                )
                SavingsNavHost(
                    startRoute = target.toStartRoute(),
                    viewModelStoreOwner = sessionOwner,
                )
            }
        }
    }

    @Composable
    private fun ClearSessionStoreOnDispose(
        viewModelStoreOwner: ViewModelStoreOwner,
        sessionState: StartupState,
    ) {
        DisposableEffect(viewModelStoreOwner) {
            onDispose {
                // The session is over once the app has moved on from it. Rotation keeps the same
                // state, so the store and its ViewModels survive a configuration change.
                if (startupViewModel.state.value != sessionState) {
                    viewModelStoreOwner.viewModelStore.clear()
                }
            }
        }
    }

    @Composable
    private fun SavingsNavHost(
        startRoute: NavKey,
        viewModelStoreOwner: ViewModelStoreOwner,
    ) {
        NavigationRoot(
            startRoute = startRoute,
            config = SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(baseClass = NavKey::class) {
                        addAddSubclasses()
                        addHomeSubclasses()
                        addLoginSubclasses()
                        addSettingsSubclasses()
                    }
                }
            },
            viewModelStoreOwner = viewModelStoreOwner,
            addEntries = { scope, navigator ->
                with(scope) {
                    addEntries(navigator)
                    homeEntries(navigator)
                    loginEntries(navigator)
                    settingsEntries(navigator)
                }
            },
            onExit = { finish() },
        )
    }
}

private fun StartupState.toStartRoute(): NavKey = when (this) {
    StartupState.Authenticated -> Home

    StartupState.Unauthenticated -> SignIn

    // Loading never composes a navigation graph; see SessionScopesViewModel.ownerFor.
    StartupState.Loading -> error("Loading has no navigation graph")
}
