package com.joe2w1.onnlauncher

import android.content.Context
import com.joe2w1.onnlauncher.data.AppRepository
import com.joe2w1.onnlauncher.data.AppSource
import com.joe2w1.onnlauncher.data.DataStoreLauncherPrefs
import com.joe2w1.onnlauncher.data.LauncherPrefs
import com.joe2w1.onnlauncher.vpn.NoOpVpnController
import com.joe2w1.onnlauncher.vpn.VpnController

/** Minimal manual dependency container (no DI framework). One instance per process. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val appSource: AppSource by lazy { AppRepository(appContext) }
    val launcherPrefs: LauncherPrefs by lazy { DataStoreLauncherPrefs(appContext) }

    /** Swap in a real implementation here to enable the VPN chip (see [VpnController]). */
    val vpnController: VpnController by lazy { NoOpVpnController }
}
