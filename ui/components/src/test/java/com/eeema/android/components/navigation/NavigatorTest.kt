package com.eeema.android.components.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {

    private object Start : NavKey
    private object Next : NavKey

    @Test
    fun navigate_addsDestinationToStack() {
        val navigator = navigator()

        navigator.navigate(Next)

        assertEquals(listOf(Start, Next), navigator.backStack.toList())
        assertTrue(navigator.canGoBack)
    }

    @Test
    fun goBack_doesNotEmptyStack() {
        val navigator = navigator()

        navigator.goBack()

        assertEquals(listOf(Start), navigator.backStack.toList())
        assertFalse(navigator.canGoBack)
    }

    @Test
    fun replaceRoot_leavesSingleDestination() {
        val navigator = navigator()
        navigator.navigate(Next)

        navigator.replaceRoot(Next)

        assertEquals(listOf(Next), navigator.backStack.toList())
        assertFalse(navigator.canGoBack)
    }

    private fun navigator(): Navigator = Navigator(NavBackStack<NavKey>(Start))
}
