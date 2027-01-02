package com.joe2w1.onnlauncher.homekey

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.joe2w1.onnlauncher.MainActivity

/**
 * Makes the remote's Home button open Onn Launcher on Google TV, where a third-party app
 * can't reliably become the system home screen (see README).
 *
 * Only [KeyEvent.KEYCODE_HOME] is acted on; every other key is passed through untouched,
 * and no key is logged or stored. The service can't read screen content
 * (`canRetrieveWindowContent="false"`).
 */
class HomeKeyService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val decider = HomeKeyDecider()
    private val longPressTimeout = Runnable { perform(decider.onLongPressTimeout()) }

    override fun onServiceConnected() {
        // Android connects the service shortly after boot, when stock Google TV is on screen:
        // take over then. Reconnects later (app update, process restart) must not yank the
        // user out of whatever they're watching.
        if (SystemClock.elapsedRealtime() < BOOT_TAKEOVER_WINDOW_MS) openLauncher()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
        val action = when (event.action) {
            KeyEvent.ACTION_DOWN -> decider.onKeyDown(event.repeatCount)
            KeyEvent.ACTION_UP -> {
                handler.removeCallbacks(longPressTimeout)
                decider.onKeyUp(canceled = event.flags and KeyEvent.FLAG_CANCELED != 0)
            }
            else -> HomeKeyAction.None
        }
        perform(action)
        return true
    }

    private fun perform(action: HomeKeyAction) {
        when (action) {
            HomeKeyAction.None -> Unit
            is HomeKeyAction.ScheduleLongPress -> {
                handler.removeCallbacks(longPressTimeout)
                handler.postDelayed(longPressTimeout, action.delayMs)
            }
            HomeKeyAction.OpenLauncher -> openLauncher()
            HomeKeyAction.OpenSystemPanel -> {
                if (!performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)) Log.w(TAG, "System panel action failed")
            }
        }
    }

    /** A CATEGORY_HOME intent, so MainActivity treats it like a Home press (scroll/focus reset). */
    private fun openLauncher() {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_HOME)
            .setClass(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: RuntimeException) {
            Log.w(TAG, "Couldn't open launcher", e)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(longPressTimeout)
        super.onDestroy()
    }

    private companion object {
        const val TAG = "HomeKeyService"
        const val BOOT_TAKEOVER_WINDOW_MS = 3 * 60 * 1000L
    }
}
