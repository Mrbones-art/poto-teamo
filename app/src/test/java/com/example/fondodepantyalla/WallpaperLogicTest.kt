package com.example.fondodepantyalla

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Simple unit test to verify the logic of wallpaper targets and sample data.
 */
class WallpaperLogicTest {

    @Test
    fun `test sample wallpapers data is not empty`() {
        assert(sampleWallpapers.isNotEmpty())
        // Updated to 12 (8 originals + 4 new themed ones)
        assertEquals(12, sampleWallpapers.size)
    }

    @Test
    fun `test wallpaper targets enum values`() {
        val targets = WallpaperTarget.entries
        assertEquals(3, targets.size)
        assert(targets.contains(WallpaperTarget.HOME))
        assert(targets.contains(WallpaperTarget.LOCK))
        assert(targets.contains(WallpaperTarget.BOTH))
    }

    @Test
    fun `test finding wallpaper by id`() {
        val wallpaper = sampleWallpapers.find { it.id == "1" }
        assert(wallpaper != null)
        assertEquals("Mountain Peak", wallpaper?.title)
    }
}
