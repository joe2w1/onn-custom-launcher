package com.joe2w1.onnlauncher.config

/**
 * Favorites seeded on first launch. Users can unpin or reorder them afterwards;
 * seeding only happens once (see [com.joe2w1.onnlauncher.data.LauncherConfig.seeded]).
 */
object DefaultFavorites {
    /** EchoStreamTV (release builds; debug builds use the `.debug` suffix). */
    const val ECHOSTREAM_TV = "com.echostream.tv"

    /** Ordered list of package names pinned by default. */
    val packages: List<String> = listOf(ECHOSTREAM_TV)

    /** Display names used for a placeholder card when a default favorite isn't installed. */
    val placeholderLabels: Map<String, String> = mapOf(ECHOSTREAM_TV to "EchoStreamTV")
}
