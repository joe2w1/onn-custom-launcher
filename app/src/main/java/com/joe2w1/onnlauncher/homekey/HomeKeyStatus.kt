package com.joe2w1.onnlauncher.homekey

import android.content.Context
import android.provider.Settings

/** Whether the Home-button service is switched on in Android's accessibility settings. */
object HomeKeyStatus {
    fun isEnabled(context: Context): Boolean = isServiceListed(
        setting = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
        packageName = context.packageName,
        className = HomeKeyService::class.java.name,
    )

    /**
     * Parses `enabled_accessibility_services` (colon-separated flattened component names).
     * Accepts both `pkg/full.Class` and the short `pkg/.Class` forms.
     */
    fun isServiceListed(setting: String?, packageName: String, className: String): Boolean {
        if (setting.isNullOrBlank()) return false
        val shortName = if (className.startsWith("$packageName.")) className.removePrefix(packageName) else null
        return setting.split(':').any { entry ->
            val pkg = entry.substringBefore('/', missingDelimiterValue = "")
            val cls = entry.substringAfter('/', missingDelimiterValue = "")
            pkg.equals(packageName, ignoreCase = true) &&
                (cls.equals(className, ignoreCase = true) || (shortName != null && cls.equals(shortName, ignoreCase = true)))
        }
    }
}
