package com.auroraplayer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import java.nio.file.Paths

class MediaItemTest {
    @Test
    fun mediaItemKeepsItsPathAndType() {
        val path = Paths.get("sample.mp3")
        val item = MediaItem(path, "sample", MediaType.AUDIO)

        assertEquals(path, item.path)
        assertEquals(MediaType.AUDIO, item.type)
        assertEquals("sample", item.title)
    }
}
