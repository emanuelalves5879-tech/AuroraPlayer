package com.aurora.player

import com.aurora.player.application.player.MediaEngine
import com.aurora.player.application.player.PlaybackSnapshot
import com.aurora.player.application.player.PlayerController
import com.aurora.player.application.player.RepeatMode
import com.aurora.player.application.player.UnavailableEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private class FakeEngine : MediaEngine by UnavailableEngine {
    val loaded = mutableListOf<String>()
    var state = PlaybackSnapshot(durationMs = 1_000)
    override fun load(uri: String) {
        loaded += uri
    }
    override fun snapshot() = state
}

class PlayerControllerTest {
    private val engine = FakeEngine()
    private val player = PlayerController(engine)

    private fun finishTrack() {
        engine.state = engine.state.copy(ended = false)
        player.tick()
        player.tick()
        engine.state = engine.state.copy(ended = true)
        player.tick()
    }

    @Test
    fun advancesWhenATrackEndsAndStopsAtTheEnd() {
        player.open(listOf("a", "b"))
        finishTrack()
        assertEquals("b", player.current)
        finishTrack()
        assertEquals(listOf("a", "b"), engine.loaded)
    }

    @Test
    fun repeatAllReturnsToTheFirstTrack() {
        player.open(listOf("a", "b"))
        player.cycleRepeat()
        assertEquals(RepeatMode.All, player.repeat)
        player.next()
        player.next()
        assertEquals("a", player.current)
    }

    @Test
    fun shuffleVisitsEveryTrackOnce() {
        player.open(listOf("a", "b", "c"))
        player.toggleShuffle()
        repeat(5) { player.next() }
        assertEquals(setOf("a", "b", "c"), engine.loaded.toSet())
        assertEquals(3, engine.loaded.size)
    }

    @Test
    fun reportsAFileThatDoesNotLoad() {
        player.open(listOf("quebrado.mp3"))
        engine.state = PlaybackSnapshot(idle = true)
        assertNull(player.error)
        repeat(12) { player.tick() }
        assertNotNull(player.error)
    }
}
