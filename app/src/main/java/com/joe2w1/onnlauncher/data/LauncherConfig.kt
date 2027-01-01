package com.joe2w1.onnlauncher.data

/**
 * User-editable launcher configuration. All operations are pure and return a new config.
 *
 * @property favorites ordered package names pinned to the Favorites row
 * @property hidden package names hidden from the home screen
 * @property seeded whether default favorites have already been applied (so unpinning sticks)
 */
data class LauncherConfig(
    val favorites: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val seeded: Boolean = false,
) {
    /** Applies [defaults] once; later calls are no-ops so a user's unpin is respected. */
    fun seedIfNeeded(defaults: List<String>): LauncherConfig =
        if (seeded) this
        else copy(favorites = (defaults + favorites).distinct(), seeded = true)

    fun pin(pkg: String): LauncherConfig =
        copy(favorites = if (pkg in favorites) favorites else favorites + pkg, hidden = hidden - pkg)

    fun unpin(pkg: String): LauncherConfig = copy(favorites = favorites - pkg)

    /** Moves a favorite by [delta] positions (negative = left), clamped to the row bounds. */
    fun move(pkg: String, delta: Int): LauncherConfig {
        val from = favorites.indexOf(pkg)
        if (from < 0 || delta == 0) return this
        val to = (from + delta).coerceIn(0, favorites.lastIndex)
        if (to == from) return this
        val list = favorites.toMutableList().apply { add(to, removeAt(from)) }
        return copy(favorites = list)
    }

    /** Hiding also unpins, so a hidden app never appears anywhere on the home screen. */
    fun hide(pkg: String): LauncherConfig = copy(favorites = favorites - pkg, hidden = hidden + pkg)

    fun unhide(pkg: String): LauncherConfig = copy(hidden = hidden - pkg)
}
