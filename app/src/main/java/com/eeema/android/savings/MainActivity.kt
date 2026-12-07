package com.eeema.android.savings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
                when (state) {
                    StartupState.Loading -> Unit
                    StartupState.Authenticated -> SavingsNavHost(startRoute = Home)
                    StartupState.Unauthenticated -> SavingsNavHost(startRoute = SignIn)
                }
            }
        }
    }

    @Composable
    private fun SavingsNavHost(startRoute: NavKey) {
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
