package com.joe2w1.onnlauncher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.joe2w1.onnlauncher.LauncherApplication
import com.joe2w1.onnlauncher.config.DefaultFavorites
import com.joe2w1.onnlauncher.data.AppSource
import com.joe2w1.onnlauncher.data.LauncherConfig
import com.joe2w1.onnlauncher.data.LauncherPrefs
import com.joe2w1.onnlauncher.vpn.NoOpVpnController
import com.joe2w1.onnlauncher.vpn.VpnController
import com.joe2w1.onnlauncher.vpn.VpnState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    appSource: AppSource,
    private val prefs: LauncherPrefs,
    private val vpn: VpnController = NoOpVpnController,
    private val defaultFavorites: List<String> = DefaultFavorites.packages,
    private val placeholderLabels: Map<String, String> = DefaultFavorites.placeholderLabels,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(appSource.apps, prefs.config) { apps, config ->
            buildHomeState(apps, config.seedIfNeeded(defaultFavorites), placeholderLabels)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    val vpnState: StateFlow<VpnState> = vpn.state

    init {
        // Persist seeding once so a later unpin of a default favorite sticks.
        edit { it.seedIfNeeded(defaultFavorites) }
    }

    fun pin(pkg: String) = edit { it.pin(pkg) }
    fun unpin(pkg: String) = edit { it.unpin(pkg) }
    fun moveLeft(pkg: String) = edit { it.move(pkg, -1) }
    fun moveRight(pkg: String) = edit { it.move(pkg, +1) }
    fun hide(pkg: String) = edit { it.hide(pkg) }
    fun unhide(pkg: String) = edit { it.unhide(pkg) }

    fun toggleVpn() {
        viewModelScope.launch { vpn.toggle() }
    }

    private fun edit(transform: (LauncherConfig) -> LauncherConfig) {
        viewModelScope.launch { prefs.update { transform(it.seedIfNeeded(defaultFavorites)) } }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as LauncherApplication).container
                HomeViewModel(container.appSource, container.launcherPrefs, container.vpnController)
            }
        }
    }
}
