package com.joe2w1.onnlauncher.ui.home

import com.joe2w1.onnlauncher.ui.requestFocusSafely
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.ui.theme.LauncherColors

/**
 * @property dismissOnClick false for actions you may repeat (e.g. "Move left"), keeping the dialog open.
 */
data class DialogAction(val label: String, val dismissOnClick: Boolean = true, val onClick: () -> Unit)

/** D-pad friendly vertical action menu. First action gets focus; Back dismisses. */
@Composable
fun ActionsDialog(
    title: String,
    actions: List<DialogAction>,
    onDismiss: () -> Unit,
    subtitle: String? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        val firstAction = remember { FocusRequester() }
        Surface(
            shape = RoundedCornerShape(16.dp),
            colors = SurfaceDefaults.colors(containerColor = LauncherColors.Surface),
        ) {
            Column(
                modifier = Modifier.width(380.dp).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall, color = LauncherColors.OnBackground)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LauncherColors.OnSurfaceMuted)
                }
                actions.forEachIndexed { index, action ->
                    Button(
                        onClick = {
                            if (action.dismissOnClick) onDismiss()
                            action.onClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (index == 0) Modifier.focusRequester(firstAction) else Modifier),
                    ) {
                        Text(action.label)
                    }
                }
            }
        }
        LaunchedEffect(Unit) { firstAction.requestFocusSafely() }
    }
}
