package com.joe2w1.onnlauncher.ui.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.joe2w1.onnlauncher.R

/** Intents the launcher fires. Every call fails soft with a toast instead of crashing the home screen. */
object SystemActions {

    fun launchApp(context: Context, packageName: String) {
        val pm = context.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
            ?: pm.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            toast(context, context.getString(R.string.error_cannot_open))
            return
        }
        start(context, intent)
    }

    fun openAppInfo(context: Context, packageName: String) =
        start(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

    fun openWifiSettings(context: Context) =
        start(context, Intent(Settings.ACTION_WIFI_SETTINGS), fallback = Intent(Settings.ACTION_SETTINGS))

    fun openSystemSettings(context: Context) = start(context, Intent(Settings.ACTION_SETTINGS))

    fun openAccessibilitySettings(context: Context) =
        start(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), fallback = Intent(Settings.ACTION_SETTINGS))

    fun toast(context: Context, message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    private fun start(context: Context, intent: Intent, fallback: Intent? = null) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            if (fallback != null) start(context, fallback) else toast(context, context.getString(R.string.error_cannot_open))
        } catch (_: SecurityException) {
            toast(context, context.getString(R.string.error_cannot_open))
        }
    }
}
