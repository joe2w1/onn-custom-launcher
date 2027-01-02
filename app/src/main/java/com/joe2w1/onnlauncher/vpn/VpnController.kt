package com.joe2w1.onnlauncher.vpn

import kotlinx.coroutines.flow.StateFlow

/**
 * Integration point for a built-in / quick-access VPN client (future phase).
 *
 * To plug in a real client:
 *  1. Implement this interface (e.g. wrapping an Android `VpnService` or a third-party SDK),
 *     mapping its status to [VpnState].
 *  2. Return it from `AppContainer.vpnController` instead of [NoOpVpnController].
 *
 * The UI only depends on this interface, so no screen code needs to change.
 */
interface VpnController {
    /** Current status. Must never block; emit [VpnState.Unavailable] if no client is present. */
    val state: StateFlow<VpnState>

    /**
     * Connects when disconnected (or errored) and disconnects when connected/connecting.
     * Implementations handle any system consent prompt (`VpnService.prepare`) themselves.
     */
    suspend fun toggle()
}
