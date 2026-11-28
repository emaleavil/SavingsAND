package com.eeema.android.components.navigation

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavEntryViewModelScopingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private data class Detail(val id: Int) : NavKey

    private data object Root : NavKey

    @Test
    fun viewModel_isClearedOnPop_andRecreatedOnReentry() {
        val created = mutableListOf<ScopedViewModel>()
        lateinit var backStack: SnapshotStateList<NavKey>

        composeTestRule.setContent {
            backStack = remember { mutableStateListOf<NavKey>(Root, Detail(1)) }

            NavDisplay(
                backStack = backStack,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                onBack = { backStack.removeLastOrNull() },
                entryProvider =
                    entryProvider {
                        entry<Root> { }
                        entry<Detail> {
                            val viewModel = viewModel<ScopedViewModel>()
                            DisposableEffect(viewModel) {
                                created.add(viewModel)
                                onDispose { }
                            }
                        }
                    },
            )
        }

        composeTestRule.runOnIdle {
            assertTrue(created.isNotEmpty())
            assertFalse(created.first().cleared)
            backStack.removeLastOrNull()
        }

        composeTestRule.runOnIdle {
            assertTrue(created.first().cleared)
            backStack.add(Detail(1))
        }

        composeTestRule.runOnIdle {
            assertNotSame(created.first(), created.last())
        }
    }
}

class ScopedViewModel : ViewModel() {
    var cleared: Boolean = false
        private set

    override fun onCleared() {
        cleared = true
        super.onCleared()
    }
}
