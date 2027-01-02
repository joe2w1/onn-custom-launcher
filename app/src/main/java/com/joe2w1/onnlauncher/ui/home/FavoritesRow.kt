package com.joe2w1.onnlauncher.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.ui.theme.Overscan

private val FavoriteWidth = 196.dp

/**
 * Horizontal row of larger favorite cards. Remembers the last focused card when focus
 * comes back from the grid or top bar. Each card registers [focusRequesterFor] its package so
 * the home screen can move focus to a specific favorite (initial focus, just-pinned app).
 */
@Composable
fun FavoritesRow(
    favorites: List<FavoriteItem>,
    rowState: LazyListState,
    focusRequesterFor: (packageName: String) -> FocusRequester,
    onOpen: (FavoriteItem) -> Unit,
    onShowActions: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (favorites.isEmpty()) {
        Text(
            text = stringResource(R.string.favorites_empty_hint),
            modifier = modifier.padding(vertical = 24.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = LauncherColors.OnSurfaceMuted,
        )
        return
    }
    LazyRow(
        // Extend edge-to-edge so the focused card's scale/glow isn't clipped by the grid's side padding.
        modifier = modifier.bleedHorizontally(Overscan.Horizontal).focusRestorer(),
        state = rowState,
        contentPadding = PaddingValues(horizontal = Overscan.Horizontal, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        items(favorites, key = { it.packageName }) { item ->
            val cardModifier = Modifier.width(FavoriteWidth).focusRequester(focusRequesterFor(item.packageName))
            when (item) {
                is FavoriteItem.Installed -> AppCard(
                    label = item.app.label,
                    artwork = rememberAppArtwork(item.app.packageName, item.app.activityName),
                    onClick = { onOpen(item) },
                    onShowActions = { onShowActions(item) },
                    modifier = cardModifier,
                )
                is FavoriteItem.Missing -> AppCard(
                    label = item.label,
                    artwork = null,
                    onClick = { onOpen(item) },
                    onShowActions = { onShowActions(item) },
                    modifier = cardModifier,
                    dimmed = true,
                )
            }
        }
    }
}

/** Measures [amount] wider on each side than the parent allows and re-centers. */
private fun Modifier.bleedHorizontally(amount: Dp) = layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}
