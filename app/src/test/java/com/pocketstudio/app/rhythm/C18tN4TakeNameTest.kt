package com.pocketstudio.app.rhythm

import com.pocketstudio.model.PendingTakes
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** « Un nom long ne se coupe plus au milieu d'un caractère ou d'un emoji. » (a take waiting for its project) */
class C18tN4TakeNameTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun kept(name: String): String = runBlocking {
        val vault = TakeVault({ FloatArray(48000) { 0.5f } })
        vault.opened(7L)
        vault.finish(TakeVault.Request(7L, tmp.root, track = 0, name = name, bpm = 120.0, song = false, start = 0, latencyFrames = 0, cutFrames = 0, waiting = false)).await()
        PendingTakes.read(tmp.root).single().name
    }

    @Test
    fun aLongTakesNameIsNeverCutInAnEmoji() {
        val name = kept("x".repeat(39) + "🎤 couplet")
        assertFalse("half an emoji at the end of $name", name.last().isHighSurrogate())
        assertEquals("x".repeat(39), name)
    }

    @Test
    fun controlAShortNameIsLeftWhole() = assertEquals("Prise 🎤", kept("Prise 🎤"))
}
