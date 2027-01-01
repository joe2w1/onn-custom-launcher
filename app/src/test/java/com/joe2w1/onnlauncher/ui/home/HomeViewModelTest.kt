package com.joe2w1.onnlauncher.ui.home

import com.joe2w1.onnlauncher.config.DefaultFavorites
import com.joe2w1.onnlauncher.data.AppInfo
import com.joe2w1.onnlauncher.data.AppSource
import com.joe2w1.onnlauncher.data.LauncherConfig
import com.joe2w1.onnlauncher.data.LauncherPrefs
import com.joe2w1.onnlauncher.vpn.VpnController
import com.joe2w1.onnlauncher.vpn.VpnState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val echo = DefaultFavorites.ECHOSTREAM_TV
    private val dispatcher = UnconfinedTestDispatcher()

    private class FakeApps(initial: List<AppInfo>) : AppSource {
        val state = MutableStateFlow(initial)
        override val apps: Flow<List<AppInfo>> = state
    }

    private class FakePrefs(initial: LauncherConfig = LauncherConfig()) : LauncherPrefs {
        val state = MutableStateFlow(initial)
        override val config: Flow<LauncherConfig> = state
        override suspend fun update(transform: (LauncherConfig) -> LauncherConfig) = state.update(transform)
    }

    private fun app(pkg: String, label: String = pkg) = AppInfo(pkg, "$pkg.Main", label)

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `EchoStreamTV is seeded as first favorite and persisted`() = runTest(dispatcher) {
        val prefs = FakePrefs()
        val vm = HomeViewModel(FakeApps(listOf(app("b", "Bravo"), app(echo, "EchoStreamTV"))), prefs)
        backgroundScope.launch { vm.uiState.collect {} }

        val state = vm.uiState.value
        assertEquals(listOf(echo), state.favorites.map { it.packageName })
        assertTrue(state.favorites.first() is FavoriteItem.Installed)
        assertEquals(listOf("b"), state.allApps.map { it.packageName })
        assertEquals(listOf(echo), prefs.state.value.favorites)
        assertTrue(prefs.state.value.seeded)
    }

    @Test fun `missing EchoStreamTV shows a placeholder`() = runTest(dispatcher) {
        val vm = HomeViewModel(FakeApps(listOf(app("b"))), FakePrefs())
        backgroundScope.launch { vm.uiState.collect {} }

        val fav = vm.uiState.value.favorites.single()
        assertEquals(FavoriteItem.Missing(echo, "EchoStreamTV"), fav)
    }

    @Test fun `unpinned default stays unpinned`() = runTest(dispatcher) {
        val prefs = FakePrefs()
        val vm = HomeViewModel(FakeApps(listOf(app(echo))), prefs)
        backgroundScope.launch { vm.uiState.collect {} }

        vm.unpin(echo)
        assertTrue(vm.uiState.value.favorites.isEmpty())
        assertEquals(listOf(echo), vm.uiState.value.allApps.map { it.packageName })
    }

    @Test fun `pin, reorder, hide and unhide flow through to ui state`() = runTest(dispatcher) {
        val apps = FakeApps(listOf(app(echo), app("a", "Alpha"), app("c", "Charlie")))
        val vm = HomeViewModel(apps, FakePrefs())
        backgroundScope.launch { vm.uiState.collect {} }

        vm.pin("c")
        vm.moveLeft("c")
        assertEquals(listOf("c", echo), vm.uiState.value.favorites.map { it.packageName })

        vm.hide("a")
        assertTrue(vm.uiState.value.allApps.isEmpty())
        assertEquals(listOf("a"), vm.uiState.value.hiddenApps.map { it.packageName })

        vm.unhide("a")
        assertEquals(listOf("a"), vm.uiState.value.allApps.map { it.packageName })
    }

    @Test fun `all apps sorted case-insensitively and update on install`() = runTest(dispatcher) {
        val apps = FakeApps(listOf(app("z", "zeta"), app("b", "Beta")))
        val vm = HomeViewModel(apps, FakePrefs(LauncherConfig(seeded = true)))
        backgroundScope.launch { vm.uiState.collect {} }

        apps.state.value = apps.state.value + app("a", "alpha")
        assertEquals(listOf("alpha", "Beta", "zeta"), vm.uiState.value.allApps.map { it.label })
    }

    private class FakeVpn : VpnController {
        override val state = MutableStateFlow<VpnState>(VpnState.Disconnected)
        var toggles = 0
        override suspend fun toggle() {
            toggles++
            state.value = if (state.value is VpnState.Connected) VpnState.Disconnected else VpnState.Connected("US-East")
        }
    }

    @Test fun `vpn state defaults to unavailable with the no-op controller`() = runTest(dispatcher) {
        val vm = HomeViewModel(FakeApps(emptyList()), FakePrefs())
        assertEquals(VpnState.Unavailable, vm.vpnState.value)
    }

    @Test fun `vpn toggle is delegated to the controller and state flows through`() = runTest(dispatcher) {
        val vpn = FakeVpn()
        val vm = HomeViewModel(FakeApps(emptyList()), FakePrefs(), vpn)
        val states: StateFlow<VpnState> = vm.vpnState

        vm.toggleVpn()
        assertEquals(1, vpn.toggles)
        assertEquals(VpnState.Connected("US-East"), states.value)

        vm.toggleVpn()
        assertEquals(VpnState.Disconnected, states.value)
    }
}
