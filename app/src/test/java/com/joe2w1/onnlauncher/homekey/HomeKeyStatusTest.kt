package com.joe2w1.onnlauncher.homekey

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeKeyStatusTest {
    private val pkg = "com.joe2w1.onnlauncher"
    private val cls = "com.joe2w1.onnlauncher.homekey.HomeKeyService"

    private fun listed(setting: String?) = HomeKeyStatus.isServiceListed(setting, pkg, cls)

    @Test
    fun emptyOrMissingSettingIsOff() {
        assertFalse(listed(null))
        assertFalse(listed(""))
    }

    @Test
    fun fullAndShortComponentFormsAreRecognized() {
        assertTrue(listed("$pkg/$cls"))
        assertTrue(listed("$pkg/.homekey.HomeKeyService"))
    }

    @Test
    fun foundAmongOtherServices() {
        assertTrue(listed("com.other.app/com.other.app.Svc:$pkg/$cls:com.third/.Svc"))
    }

    @Test
    fun otherServicesOrLookalikesAreOff() {
        assertFalse(listed("com.other.app/com.other.app.Svc"))
        assertFalse(listed("$pkg/com.joe2w1.onnlauncher.homekey.OtherService"))
        assertFalse(listed("com.joe2w1.onnlauncherx/$cls"))
        assertFalse(listed(pkg))
    }
}
