package com.pocketstudio.app.rhythm

import com.pocketstudio.model.PendingTakes
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** REP-GEL-2, rest of S-n9-2: a take waiting for its project keeps its whole name, as long as a pad's. */
class RepGel2TakeNameTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun kept(name: String): String = runBlocking {
        val vault = TakeVault({ FloatArray(48000) { 0.5f } })
        vault.opened(7L)
        vault.finish(TakeVault.Request(7L, tmp.root, track = 0, name = name, bpm = 120.0, song = false, start = 0, latencyFrames = 0, cutFrames = 0, waiting = false)).await()
        PendingTakes.read(tmp.root).single().name
    }

    @Test
    fun aTakesNameAsLongAsAPadsIsWhole() {
        val name = "Prise du dimanche avec la grosse batterie du garage"
        assertTrue(name.length in 41..com.pocketstudio.model.PadSample.MAX_NAME)
        assertEquals(name, kept(name))
    }

    @Test
    fun control_aShortNameIsLeftWhole() = assertEquals("Prise 21:04", kept("Prise 21:04"))
}
