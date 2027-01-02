package com.joe2w1.onnlauncher.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.ui.theme.LauncherColors

private val CardShape = RoundedCornerShape(10.dp)

/**
 * A 16:9 app tile. Focus = 1.08x scale, 3dp cyan border, soft glow (~150ms), and the app name
 * fades in underneath. Long-press OK or the remote's Menu key opens [onShowActions].
 */
@Composable
fun AppCard(
    label: String,
    artwork: AppArtwork?,
    onClick: () -> Unit,
    onShowActions: () -> Unit,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    val labelAlpha by animateFloatAsState(if (focused) 1f else 0f, tween(150), label = "labelAlpha")

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            onClick = onClick,
            onLongClick = onShowActions,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .onFocusChanged { focused = it.hasFocus || it.isFocused }
                .onPreviewKeyEvent { event ->
                    if (event.key != Key.Menu) return@onPreviewKeyEvent false
                    if (event.type == KeyEventType.KeyUp) onShowActions()
                    true
                },
            shape = CardDefaults.shape(CardShape),
            colors = CardDefaults.colors(
                containerColor = LauncherColors.SurfaceVariant,
                focusedContainerColor = LauncherColors.SurfaceVariant,
            ),
            scale = CardDefaults.scale(focusedScale = 1.08f),
            border = CardDefaults.border(
                focusedBorder = Border(BorderStroke(3.dp, LauncherColors.Accent), shape = CardShape),
            ),
            glow = CardDefaults.glow(focusedGlow = Glow(LauncherColors.Accent.copy(alpha = 0.45f), 14.dp)),
        ) {
            CardArtwork(label, artwork, dimmed)
        }
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth().alpha(labelAlpha),
            style = MaterialTheme.typography.labelLarge,
            color = LauncherColors.OnBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CardArtwork(label: String, artwork: AppArtwork?, dimmed: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            artwork?.isBanner == true -> Image(
                bitmap = artwork.image,
                contentDescription = label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            artwork != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(artwork.image, contentDescription = label, modifier = Modifier.size(48.dp))
                Text(
                    text = label,
                    modifier = Modifier.padding(top = 6.dp, start = 8.dp, end = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = LauncherColors.OnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            else -> Text(
                text = label,
                modifier = Modifier.padding(8.dp),
                style = MaterialTheme.typography.titleMedium,
                color = LauncherColors.OnBackground,
                textAlign = TextAlign.Center,
            )
        }
        if (dimmed) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Text(
                    text = stringResource(R.string.not_installed),
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = LauncherColors.OnSurfaceMuted,
                )
            }
        }
    }
}
