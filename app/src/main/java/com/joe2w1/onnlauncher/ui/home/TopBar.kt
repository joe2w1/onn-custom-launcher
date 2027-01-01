package com.joe2w1.onnlauncher.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.ui.theme.LauncherIcons
import com.joe2w1.onnlauncher.ui.theme.Overscan
import kotlinx.coroutines.delay
import java.util.Date
import java.util.Locale

/**
 * Minimal status bar: clock/date (not focusable) on the left; [statusActions] (VPN chip hook)
 * followed by Wi-Fi and Settings buttons on the right.
 */
@Composable
fun TopBar(
    onWifiClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    statusActions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Overscan.Horizontal, end = Overscan.Horizontal, top = Overscan.Vertical, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Clock()
        Spacer(Modifier.weight(1f))
        statusActions()
        TopBarIcon(LauncherIcons.Wifi, stringResource(R.string.cd_wifi_settings), onWifiClick)
        TopBarIcon(LauncherIcons.Settings, stringResource(R.string.cd_settings), onSettingsClick)
    }
}

@Composable
private fun TopBarIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun Clock() {
    val context = LocalContext.current
    // Tick on each minute boundary.
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(60_000 - value % 60_000)
        }
    }
    val timeFormat = remember { DateFormat.getTimeFormat(context) } // honors 12/24h setting
    val datePattern = remember { DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEMMMd") }

    Column {
        Text(
            text = timeFormat.format(Date(now)),
            style = MaterialTheme.typography.headlineSmall,
            color = LauncherColors.OnBackground,
        )
        Text(
            text = DateFormat.format(datePattern, now).toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = LauncherColors.OnSurfaceMuted,
        )
    }
}
