package com.joe2w1.onnlauncher.ui.manage

import com.joe2w1.onnlauncher.ui.requestFocusSafely
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ListItem
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.data.AppInfo
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.ui.theme.Overscan

/** Lists hidden apps; selecting one shows it on the home screen again. Back returns home. */
@Composable
fun ManageAppsScreen(
    hiddenApps: List<AppInfo>,
    onUnhide: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val initialFocus = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LauncherColors.Background)
            .padding(horizontal = Overscan.Horizontal, vertical = Overscan.Vertical),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.manage_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = LauncherColors.OnBackground,
                )
                Text(
                    stringResource(R.string.manage_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LauncherColors.OnSurfaceMuted,
                )
            }
            Button(
                onClick = onBack,
                modifier = if (hiddenApps.isEmpty()) Modifier.focusRequester(initialFocus) else Modifier,
            ) { Text(stringResource(R.string.action_done)) }
        }

        if (hiddenApps.isEmpty()) {
            Text(
                stringResource(R.string.manage_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = LauncherColors.OnSurfaceMuted,
            )
        } else {
            LazyColumn(
                modifier = Modifier.width(560.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(hiddenApps, key = { _, app -> app.packageName }) { index, app ->
                    ListItem(
                        selected = false,
                        onClick = { onUnhide(app.packageName) },
                        headlineContent = { Text(app.label) },
                        supportingContent = { Text(app.packageName) },
                        trailingContent = { Text(stringResource(R.string.action_show)) },
                        modifier = if (index == 0) Modifier.focusRequester(initialFocus) else Modifier,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
    }

    LaunchedEffect(Unit) { initialFocus.requestFocusSafely() }
}
