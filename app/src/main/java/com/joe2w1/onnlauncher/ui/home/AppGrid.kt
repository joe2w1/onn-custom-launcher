package com.joe2w1.onnlauncher.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.data.AppInfo
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.ui.theme.Overscan

private const val GRID_COLUMNS = 5

/** Single vertical scroller: Favorites header + row, then the "All apps" grid. */
@Composable
fun AppGrid(
    state: HomeUiState,
    gridState: LazyGridState,
    favoritesRowState: LazyListState,
    favoriteFocus: (packageName: String) -> FocusRequester,
    firstAppFocus: FocusRequester,
    onOpenFavorite: (FavoriteItem) -> Unit,
    onFavoriteActions: (FavoriteItem) -> Unit,
    onOpenApp: (AppInfo) -> Unit,
    onAppActions: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        modifier = modifier,
        state = gridState,
        contentPadding = PaddingValues(
            start = Overscan.Horizontal,
            end = Overscan.Horizontal,
            top = 8.dp,
            bottom = Overscan.Vertical,
        ),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "favorites-header", span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(stringResource(R.string.section_favorites))
        }
        item(key = "favorites-row", span = { GridItemSpan(maxLineSpan) }) {
            FavoritesRow(
                favorites = state.favorites,
                rowState = favoritesRowState,
                focusRequesterFor = favoriteFocus,
                onOpen = onOpenFavorite,
                onShowActions = onFavoriteActions,
            )
        }
        item(key = "all-header", span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(stringResource(R.string.section_all_apps), Modifier.padding(top = 8.dp))
        }
        itemsIndexed(state.allApps, key = { _, app -> app.packageName }) { index, app ->
            AppCard(
                modifier = if (index == 0) Modifier.focusRequester(firstAppFocus) else Modifier,
                label = app.label,
                artwork = rememberAppArtwork(app.packageName, app.activityName),
                onClick = { onOpenApp(app) },
                onShowActions = { onAppActions(app) },
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = LauncherColors.OnSurfaceMuted,
    )
}
