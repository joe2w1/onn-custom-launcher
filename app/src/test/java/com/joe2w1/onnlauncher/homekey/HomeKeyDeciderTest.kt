package com.joe2w1.onnlauncher.homekey

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeKeyDeciderTest {
    private val decider = HomeKeyDecider(longPressMs = 500)

    @Test
    fun shortPressOpensLauncher() {
        assertEquals(HomeKeyAction.ScheduleLongPress(500), decider.onKeyDown(repeatCount = 0))
        assertEquals(HomeKeyAction.OpenLauncher, decider.onKeyUp(canceled = false))
    }

    @Test
    fun longPressOpensPanelOnceAndReleaseDoesNothing() {
        decider.onKeyDown(repeatCount = 0)
        assertEquals(HomeKeyAction.OpenSystemPanel, decider.onLongPressTimeout())
        assertEquals(HomeKeyAction.None, decider.onLongPressTimeout())
        assertEquals(HomeKeyAction.None, decider.onKeyUp(canceled = false))
    }

    @Test
    fun autoRepeatWhileHeldIsIgnored() {
        decider.onKeyDown(repeatCount = 0)
        assertEquals(HomeKeyAction.None, decider.onKeyDown(repeatCount = 1))
        assertEquals(HomeKeyAction.None, decider.onKeyDown(repeatCount = 2))
        assertEquals(HomeKeyAction.OpenLauncher, decider.onKeyUp(canceled = false))
    }

    @Test
    fun keyUpWithoutKeyDownDoesNothing() {
        assertEquals(HomeKeyAction.None, decider.onKeyUp(canceled = false))
        assertEquals(HomeKeyAction.None, decider.onLongPressTimeout())
    }

    @Test
    fun canceledPressDoesNothing() {
        decider.onKeyDown(repeatCount = 0)
        assertEquals(HomeKeyAction.None, decider.onKeyUp(canceled = true))
    }

    @Test
    fun staleTimeoutAfterReleaseDoesNothing() {
        decider.onKeyDown(repeatCount = 0)
        decider.onKeyUp(canceled = false)
        assertEquals(HomeKeyAction.None, decider.onLongPressTimeout())
    }

    @Test
    fun consecutivePressesAreIndependent() {
        decider.onKeyDown(repeatCount = 0)
        decider.onLongPressTimeout()
        decider.onKeyUp(canceled = false)
        decider.onKeyDown(repeatCount = 0)
        assertEquals(HomeKeyAction.OpenLauncher, decider.onKeyUp(canceled = false))
    }
}
