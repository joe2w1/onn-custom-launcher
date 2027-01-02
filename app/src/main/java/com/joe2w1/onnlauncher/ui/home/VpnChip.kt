package com.joe2w1.onnlauncher.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.ui.theme.LauncherIcons
import com.joe2w1.onnlauncher.vpn.VpnState

private val ChipShape = RoundedCornerShape(50)

/** Focusable top-bar chip showing [state]; OK toggles the VPN (or explains it's coming soon). */
@Composable
fun VpnChip(state: VpnState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (label, tint) = when (state) {
        VpnState.Unavailable -> stringResource(R.string.vpn_unavailable) to LauncherColors.OnSurfaceMuted
        VpnState.Disconnected -> stringResource(R.string.vpn_off) to LauncherColors.VpnOff
        VpnState.Connecting -> stringResource(R.string.vpn_connecting) to LauncherColors.Accent
        is VpnState.Connected -> (state.location?.let { stringResource(R.string.vpn_on_location, it) }
            ?: stringResource(R.string.vpn_on)) to LauncherColors.VpnOn
        is VpnState.Error -> stringResource(R.string.vpn_error) to LauncherColors.VpnOff
    }
    val description = stringResource(R.string.cd_vpn_status, label)

    Surface(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        shape = ClickableSurfaceDefaults.shape(ChipShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = LauncherColors.SurfaceVariant,
            contentColor = LauncherColors.OnBackground,
            focusedContainerColor = LauncherColors.SurfaceVariant,
            focusedContentColor = LauncherColors.OnBackground,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(2.dp, LauncherColors.Accent), shape = ChipShape),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(LauncherIcons.Shield, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.Unspecified)
        }
    }
}
