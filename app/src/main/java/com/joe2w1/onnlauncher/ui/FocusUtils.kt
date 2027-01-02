package com.joe2w1.onnlauncher.ui

import androidx.compose.ui.focus.FocusRequester

/** Requests focus, ignoring the case where the target isn't attached yet (e.g. not composed). */
fun FocusRequester.requestFocusSafely() {
    try {
        requestFocus()
    } catch (_: IllegalStateException) {
        // Target not in composition yet; focus falls back to the system default.
    }
}
