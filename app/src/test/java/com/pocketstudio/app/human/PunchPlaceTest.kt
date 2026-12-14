package com.pocketstudio.app.human

import com.pocketstudio.engine.NativeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * L01, REV-154 (docs/REVIEW.md): `placePunch` was left untested (the microphone's path through `TakeVault` was missing
 * under Robolectric). The bench's microphone ([BenchMic], [BenchEngine.micFinish]) now gives it: a punch-in on a take
 * replaces its bar in a new sound file, one take later, and keeps the take as it was first in the take picker.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class PunchPlaceTest : HumanTester("l01-punch") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun waitFor(what: String, seconds: Int = 60, state: () -> String = { "" }, done: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1000L
        while (!done()) {
            assertTrue("$what never came (${state()})", System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    @Test
    fun aPunchInReplacesItsBarInANewFileAndKeepsTheTakeAsItWas() {
        begin(SeatOptions(simple = false, amenee = AMENEE_SONG))
        amenee(AMENEE_SONG, File.createTempFile("banc", ".txt").apply { deleteOnExit() })
        val vm = rhythm()!!
        vm.addAudioTrack()
        val id = project()!!.audioTracks.last().id
        NativeEngine.sink = benchEngine
        // A first take of two bars, far longer than the punch take.
        vm.recordAudio(id)
        waitFor("the take recording") { (vm.audioRecording.value?.seconds ?: 0f) > 4f }
        vm.stopAudioRecording()
        waitFor("the take on the track") { !vm.takeSaving.value && project()!!.audioTracks.first { it.id == id }.clip != null }
        val first = project()!!.audioTracks.first { it.id == id }.clip!!
        // « Refaire » its first bar: the punch take starts, then ends by itself a beat after that bar.
        vm.recordPunch(id, 1, 1)
        assertNotNull("the punch recording started", vm.audioRecording.value)
        waitFor("the punch placed", state = { "saving ${vm.takeSaving.value}" }) {
            !vm.takeSaving.value && project()!!.audioTracks.first { it.id == id }.clip?.file != first.file
        }
        val track = project()!!.audioTracks.first { it.id == id }
        val now = assertNotNullAnd("a clip after the punch", track.clip)
        assertEquals("two takes recorded by the bench's microphone", 2, benchEngine.micTakes)
        assertNotEquals("the bar spliced into a new sound file", first.file, now.file)
        assertEquals("the take as it was, first in the take picker", first, track.previous)
        assertEquals("the passage sung again is a take of its own", first.take + 1, now.take)
        // Spliced from the take, not the punch's own take placed as a plain one: same place, same length.
        assertEquals("the clip keeps its place", first.start, now.start)
        assertEquals("the clip keeps its length", first.seconds, now.seconds, 0.05)
    }

    private fun <T : Any> assertNotNullAnd(what: String, v: T?): T { assertNotNull(what, v); return v!! }
}
