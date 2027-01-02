package com.joe2w1.onnlauncher.ui.home

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.joe2w1.onnlauncher.R
import com.joe2w1.onnlauncher.data.AppInfo
import com.joe2w1.onnlauncher.homekey.HomeKeyStatus
import com.joe2w1.onnlauncher.ui.manage.ManageAppsScreen
import com.joe2w1.onnlauncher.ui.requestFocusSafely
import com.joe2w1.onnlauncher.ui.theme.LauncherColors
import com.joe2w1.onnlauncher.vpn.VpnState

/** What the long-press / Menu dialog is acting on. */
private data class ActionTarget(
    val packageName: String,
    val label: String,
    val installed: Boolean,
    val pinned: Boolean,
)

/**
 * Where focus should land after something removes the focused card (pin/unpin/hide),
 * on first load, or when Home is pressed while the launcher is already showing.
 */
private sealed interface PendingFocus {
    /** First favorite, or the first app if there are no favorites. */
    data object Home : PendingFocus

    /** A specific favorite (e.g. one that was just pinned). Waits until it appears in state. */
    data class Favorite(val packageName: String) : PendingFocus
}

/**
 * @param homePressCount increments each time Home is pressed while the launcher is in front;
 *   resets the screen to its initial state.
 */
@Composable
fun HomeScreen(viewModel: HomeViewModel, homePressCount: Int = 0) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val vpnState by viewModel.vpnState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var actionTarget by remember { mutableStateOf<ActionTarget?>(null) }
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showVpnInfo by remember { mutableStateOf(false) }
    var showHomeButtonInfo by remember { mutableStateOf(false) }
    var showManageApps by rememberSaveable { mutableStateOf(false) }
    var pendingFocus by remember { mutableStateOf<PendingFocus?>(null) }

    val gridState = rememberLazyGridState()
    val favoritesRowState = rememberLazyListState()
    val favoriteRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val favoriteRequester = { pkg: String -> favoriteRequesters.getOrPut(pkg) { FocusRequester() } }
    val firstAppFocus = remember { FocusRequester() }

    // The home screen has nowhere to go "back" to.
    BackHandler(enabled = !showManageApps) {}

    LaunchedEffect(state.loading) {
        if (!state.loading) pendingFocus = PendingFocus.Home
    }
    LaunchedEffect(homePressCount) {
        if (homePressCount > 0) {
            actionTarget = null
            showSettingsMenu = false
            showVpnInfo = false
            showHomeButtonInfo = false
            showManageApps = false
            pendingFocus = PendingFocus.Home
        }
    }
    LaunchedEffect(pendingFocus, state.favorites, state.allApps, showManageApps) {
        val target = pendingFocus ?: return@LaunchedEffect
        if (showManageApps || state.loading) return@LaunchedEffect
        val requester = when (target) {
            PendingFocus.Home -> {
                gridState.scrollToItem(0)
                if (state.favorites.isNotEmpty()) {
                    favoritesRowState.scrollToItem(0)
                    favoriteRequester(state.favorites.first().packageName)
                } else {
                    firstAppFocus
                }
            }
            is PendingFocus.Favorite -> {
                val index = state.favorites.indexOfFirst { it.packageName == target.packageName }
                if (index < 0) return@LaunchedEffect // not in state yet; effect re-runs when it is
                gridState.scrollToItem(0)
                favoritesRowState.scrollToItem(index)
                favoriteRequester(target.packageName)
            }
        }
        withFrameNanos { } // let the scrolled-to item compose before focusing it
        requester.requestFocusSafely()
        pendingFocus = null
    }

    if (showManageApps) {
        ManageAppsScreen(
            hiddenApps = state.hiddenApps,
            onUnhide = viewModel::unhide,
            onBack = {
                showManageApps = false
                pendingFocus = PendingFocus.Home
            },
        )
        return
    }

    Column(Modifier.fillMaxSize().background(LauncherColors.Background)) {
        TopBar(
            onWifiClick = { SystemActions.openWifiSettings(context) },
            onSettingsClick = { showSettingsMenu = true },
            statusActions = {
                VpnChip(
                    state = vpnState,
                    onClick = {
                        if (vpnState == VpnState.Unavailable) showVpnInfo = true else viewModel.toggleVpn()
                    },
                )
            },
        )
        AppGrid(
            state = state,
            gridState = gridState,
            favoritesRowState = favoritesRowState,
            favoriteFocus = favoriteRequester,
            firstAppFocus = firstAppFocus,
            onOpenFavorite = { fav ->
                when (fav) {
                    is FavoriteItem.Installed -> SystemActions.launchApp(context, fav.packageName)
                    is FavoriteItem.Missing ->
                        SystemActions.toast(context, context.getString(R.string.favorite_not_installed, fav.label))
                }
            },
            onFavoriteActions = { fav ->
                actionTarget = when (fav) {
                    is FavoriteItem.Installed -> ActionTarget(fav.packageName, fav.app.label, installed = true, pinned = true)
                    is FavoriteItem.Missing -> ActionTarget(fav.packageName, fav.label, installed = false, pinned = true)
                }
            },
            onOpenApp = { app: AppInfo -> SystemActions.launchApp(context, app.packageName) },
            onAppActions = { app: AppInfo ->
                actionTarget = ActionTarget(app.packageName, app.label, installed = true, pinned = false)
            },
            modifier = Modifier.weight(1f),
        )
    }

    actionTarget?.let { target ->
        ActionsDialog(
            title = target.label,
            actions = appActions(context, target, viewModel) { pendingFocus = it },
            onDismiss = { actionTarget = null },
        )
    }

    if (showVpnInfo) {
        ActionsDialog(
            title = context.getString(R.string.vpn_coming_soon_title),
            subtitle = context.getString(R.string.vpn_coming_soon_body),
            actions = listOf(DialogAction(context.getString(R.string.action_ok)) {}),
            onDismiss = { showVpnInfo = false },
        )
    }

    if (showSettingsMenu) {
        // Re-read each time the menu opens; the user may have just changed it in Android settings.
        val homeButtonOn = remember { HomeKeyStatus.isEnabled(context) }
        ActionsDialog(
            title = context.getString(R.string.settings_menu_title),
            actions = listOf(
                DialogAction(context.getString(R.string.action_manage_hidden)) { showManageApps = true },
                DialogAction(
                    context.getString(if (homeButtonOn) R.string.action_home_button_on else R.string.action_home_button_off),
                ) { showHomeButtonInfo = true },
                DialogAction(context.getString(R.string.action_system_settings)) {
                    SystemActions.openSystemSettings(context)
                },
            ),
            onDismiss = { showSettingsMenu = false },
        )
    }

    if (showHomeButtonInfo) {
        val homeButtonOn = remember { HomeKeyStatus.isEnabled(context) }
        ActionsDialog(
            title = context.getString(R.string.home_button_title),
            subtitle = context.getString(if (homeButtonOn) R.string.home_button_on_body else R.string.home_button_off_body),
            actions = listOf(
                DialogAction(context.getString(R.string.action_open_accessibility)) {
                    SystemActions.openAccessibilitySettings(context)
                },
                DialogAction(context.getString(R.string.action_ok)) {},
            ),
            onDismiss = { showHomeButtonInfo = false },
        )
    }
}

private fun appActions(
    context: Context,
    target: ActionTarget,
    vm: HomeViewModel,
    moveFocus: (PendingFocus) -> Unit,
): List<DialogAction> {
    val pkg = target.packageName
    fun s(id: Int) = context.getString(id)
    val unpin = DialogAction(s(R.string.action_unpin)) {
        vm.unpin(pkg)
        moveFocus(PendingFocus.Home)
    }
    if (!target.installed) return listOf(unpin)

    return buildList {
        add(DialogAction(s(R.string.action_open)) { SystemActions.launchApp(context, pkg) })
        if (target.pinned) {
            add(DialogAction(s(R.string.action_move_left), dismissOnClick = false) { vm.moveLeft(pkg) })
            add(DialogAction(s(R.string.action_move_right), dismissOnClick = false) { vm.moveRight(pkg) })
            add(unpin)
        } else {
            add(
                DialogAction(s(R.string.action_pin)) {
                    vm.pin(pkg)
                    moveFocus(PendingFocus.Favorite(pkg))
                },
            )
        }
        add(
            DialogAction(s(R.string.action_hide)) {
                vm.hide(pkg)
                moveFocus(PendingFocus.Home)
            },
        )
        add(DialogAction(s(R.string.action_app_info)) { SystemActions.openAppInfo(context, pkg) })
    }
}
