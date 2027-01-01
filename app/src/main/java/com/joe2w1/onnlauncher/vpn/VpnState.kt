package com.joe2w1.onnlauncher.vpn

/** VPN status as shown in the top bar. */
sealed interface VpnState {
    /** No VPN client is integrated yet (current phase). The chip shows a "coming soon" note. */
    data object Unavailable : VpnState

    data object Disconnected : VpnState

    data object Connecting : VpnState

    /** @property location optional server/region label for the chip, e.g. "US-East". */
    data class Connected(val location: String? = null) : VpnState

    data class Error(val message: String) : VpnState
}
