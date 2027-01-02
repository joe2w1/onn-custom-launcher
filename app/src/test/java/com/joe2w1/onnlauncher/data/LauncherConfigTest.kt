package com.joe2w1.onnlauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherConfigTest {
    private val echo = "com.echostream.tv"

    @Test fun `seeding adds defaults first and only once`() {
        val seeded = LauncherConfig(favorites = listOf("a")).seedIfNeeded(listOf(echo))
        assertEquals(listOf(echo, "a"), seeded.favorites)
        assertTrue(seeded.seeded)

        val unpinned = seeded.unpin(echo).seedIfNeeded(listOf(echo))
        assertEquals(listOf("a"), unpinned.favorites)
    }

    @Test fun `pin appends, is idempotent, and unhides`() {
        val c = LauncherConfig(favorites = listOf("a"), hidden = setOf("b")).pin("b").pin("b")
        assertEquals(listOf("a", "b"), c.favorites)
        assertFalse("b" in c.hidden)
    }

    @Test fun `move reorders and clamps at edges`() {
        val c = LauncherConfig(favorites = listOf("a", "b", "c"))
        assertEquals(listOf("b", "a", "c"), c.move("a", +1).favorites)
        assertEquals(listOf("c", "a", "b"), c.move("c", -5).favorites)
        assertEquals(c, c.move("a", -1))
        assertEquals(c, c.move("missing", 1))
    }

    @Test fun `hide removes from favorites and unhide restores visibility only`() {
        val hidden = LauncherConfig(favorites = listOf("a", "b")).hide("a")
        assertEquals(listOf("b"), hidden.favorites)
        assertEquals(setOf("a"), hidden.hidden)

        val restored = hidden.unhide("a")
        assertTrue(restored.hidden.isEmpty())
        assertEquals(listOf("b"), restored.favorites)
    }
}
