package com.joe2w1.onnlauncher.data

/**
 * An installed app that exposes a TV (LEANBACK_LAUNCHER) entry point.
 * Plain Kotlin on purpose (no Drawable/ComponentName) so logic stays JVM-testable;
 * icons and banners are loaded by the UI layer.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
)
