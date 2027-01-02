package com.aurora.player

import com.aurora.player.navigation.Destination
import com.aurora.player.navigation.Navigator
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {
    @Test
    fun startsAtHomeAndChangesPage() {
        val navigator = Navigator()
        assertEquals(Destination.Home, navigator.current)
        navigator.navigateTo(Destination.Music)
        assertEquals(Destination.Music, navigator.current)
    }

    @Test
    fun hasTheSpecificationPagesAndStreaming() {
        assertEquals(11, Destination.entries.size)
    }
}
