package com.joe2w1.onnlauncher.ui.home

import com.joe2w1.onnlauncher.data.AppInfo
import com.joe2w1.onnlauncher.data.LauncherConfig

/** A card in the Favorites row. */
sealed interface FavoriteItem {
    val packageName: String

    data class Installed(val app: AppInfo) : FavoriteItem {
        override val packageName get() = app.packageName
    }

    /** A default favorite (e.g. EchoStreamTV) that isn't installed; rendered as a dimmed placeholder. */
    data class Missing(override val packageName: String, val label: String) : FavoriteItem
}

data class HomeUiState(
    val loading: Boolean = true,
    val favorites: List<FavoriteItem> = emptyList(),
    val allApps: List<AppInfo> = emptyList(),
    val hiddenApps: List<AppInfo> = emptyList(),
)

/**
 * Pure projection of installed apps + config into what the home screen shows.
 * - Favorites keep config order. Missing packages show a placeholder only if they have a
 *   placeholder label (default favorites); otherwise they're skipped but kept in config,
 *   so they reappear if reinstalled.
 * - "All apps" excludes favorites and hidden apps, sorted by label.
 */
fun buildHomeState(
    apps: List<AppInfo>,
    config: LauncherConfig,
    placeholderLabels: Map<String, String>,
): HomeUiState {
    val byPackage = apps.associateBy { it.packageName }
    val favorites = config.favorites.mapNotNull { pkg ->
        byPackage[pkg]?.let { FavoriteItem.Installed(it) }
            ?: placeholderLabels[pkg]?.let { FavoriteItem.Missing(pkg, it) }
    }
    val pinned = config.favorites.toSet()
    val byLabel = compareBy<AppInfo, String>(String.CASE_INSENSITIVE_ORDER) { it.label }
    return HomeUiState(
        loading = false,
        favorites = favorites,
        allApps = apps.filter { it.packageName !in pinned && it.packageName !in config.hidden }.sortedWith(byLabel),
        hiddenApps = apps.filter { it.packageName in config.hidden }.sortedWith(byLabel),
    )
}
