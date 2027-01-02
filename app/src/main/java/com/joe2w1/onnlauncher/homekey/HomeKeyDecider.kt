package com.joe2w1.onnlauncher.homekey

/** What [HomeKeyService] should do in response to a Home-key event. */
sealed interface HomeKeyAction {
    data object None : HomeKeyAction

    /** Start the long-press timer; call [HomeKeyDecider.onLongPressTimeout] after [delayMs]. */
    data class ScheduleLongPress(val delayMs: Long) : HomeKeyAction

    /** Short press: bring Onn Launcher to the front. */
    data object OpenLauncher : HomeKeyAction

    /** Long press: open the system panel, matching stock Google TV's Home-hold behavior. */
    data object OpenSystemPanel : HomeKeyAction
}

/**
 * Pure state machine for the Home key, kept free of Android types so it can be unit-tested.
 *
 * A press is only acted on if its initial key-down was seen, so a key-up that arrives
 * after the service connects mid-press (or a cancelled press) does nothing.
 */
class HomeKeyDecider(private val longPressMs: Long = DEFAULT_LONG_PRESS_MS) {
    private var pressed = false
    private var longPressFired = false

    fun onKeyDown(repeatCount: Int): HomeKeyAction {
        if (repeatCount > 0) return HomeKeyAction.None // auto-repeat while held
        pressed = true
        longPressFired = false
        return HomeKeyAction.ScheduleLongPress(longPressMs)
    }

    fun onLongPressTimeout(): HomeKeyAction {
        if (!pressed || longPressFired) return HomeKeyAction.None
        longPressFired = true
        return HomeKeyAction.OpenSystemPanel
    }

    fun onKeyUp(canceled: Boolean): HomeKeyAction {
        val wasShortPress = pressed && !longPressFired && !canceled
        pressed = false
        longPressFired = false
        return if (wasShortPress) HomeKeyAction.OpenLauncher else HomeKeyAction.None
    }

    companion object {
        const val DEFAULT_LONG_PRESS_MS = 500L
    }
}
