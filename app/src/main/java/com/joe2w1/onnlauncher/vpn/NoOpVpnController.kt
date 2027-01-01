package com.joe2w1.onnlauncher.vpn

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Placeholder used until a real VPN client is integrated: always [VpnState.Unavailable]. */
object NoOpVpnController : VpnController {
    private val _state = MutableStateFlow<VpnState>(VpnState.Unavailable)
    override val state: StateFlow<VpnState> = _state.asStateFlow()

    override suspend fun toggle() = Unit
}
