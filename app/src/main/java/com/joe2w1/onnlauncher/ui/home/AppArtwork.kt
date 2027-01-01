package com.joe2w1.onnlauncher.ui.home

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A TV banner (16:9, preferred) or, failing that, the app icon. */
data class AppArtwork(val image: ImageBitmap, val isBanner: Boolean)

private val artworkCache = LruCache<String, AppArtwork>(96)

/** Loads banner/icon off the main thread, cached per activity so scrolling doesn't reload. */
@Composable
fun rememberAppArtwork(packageName: String, activityName: String?): AppArtwork? {
    val pm = LocalContext.current.packageManager
    val key = "$packageName/$activityName"
    return produceState(artworkCache.get(key), key) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                loadArtwork(pm, packageName, activityName)?.also { artworkCache.put(key, it) }
            }
        }
    }.value
}

private fun loadArtwork(pm: PackageManager, pkg: String, activity: String?): AppArtwork? {
    val component = activity?.let { ComponentName(pkg, it) }
    val banner = runCatching { component?.let(pm::getActivityBanner) ?: pm.getApplicationBanner(pkg) }.getOrNull()
    banner?.safeBitmap(BANNER_W, BANNER_H)?.let { return AppArtwork(it.asImageBitmap(), isBanner = true) }

    val icon = runCatching { component?.let(pm::getActivityIcon) ?: pm.getApplicationIcon(pkg) }.getOrNull()
    return icon?.safeBitmap(ICON_PX, ICON_PX)?.let { AppArtwork(it.asImageBitmap(), isBanner = false) }
}

/** Renders at intrinsic size when known (capped), otherwise at the fallback size. */
private fun Drawable.safeBitmap(fallbackW: Int, fallbackH: Int): Bitmap? = runCatching {
    val w = intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(fallbackW * 2) ?: fallbackW
    val h = intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(fallbackH * 2) ?: fallbackH
    toBitmap(w, h)
}.getOrNull()

private const val BANNER_W = 320
private const val BANNER_H = 180
private const val ICON_PX = 192
