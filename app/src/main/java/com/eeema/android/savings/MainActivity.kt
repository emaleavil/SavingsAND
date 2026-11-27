package com.eeema.android.savings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.eeema.android.add.navigation.addAddSubclasses
import com.eeema.android.add.navigation.addEntries
import com.eeema.android.components.navigation.NavigationRoot
import com.eeema.android.home.navigation.addHomeSubclasses
import com.eeema.android.home.navigation.homeEntries
import com.eeema.android.login.api.SignIn
import com.eeema.android.login.navigation.addLoginSubclasses
import com.eeema.android.login.navigation.loginEntries
import com.eeema.android.settings.navigation.addSettingsSubclasses
import com.eeema.android.settings.navigation.settingsEntries
import com.eeema.android.theme.SavingsTheme
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SavingsTheme {
                NavigationRoot(
                    startRoute = SignIn,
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
    }
}
