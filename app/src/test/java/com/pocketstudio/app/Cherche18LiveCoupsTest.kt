package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.PadBounce
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone live: « Coup » pads in a take, as they were heard. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveCoupsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val hit = LiveClip("h.wav", "Klaxon", beats = 1, oneShot = true)

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun take(tapsWhileWaiting: List<Int>, tapsInTheTake: List<Int>): List<LivePadTake.Span> {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { p -> p.copy(live = p.live.withAt(0, hit)) }
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        vm.takeClockForTest = 1
        vm.togglePerformance()
        assertTrue("waiting for its bar: ${vm.take.value}", vm.take.value is TakeUi.Armed)
        tapsWhileWaiting.forEach { vm.takeClockForTest = it; vm.toggleLive(0) }
        vm.takeClockForTest = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        tapsInTheTake.forEach { vm.takeClockForTest = it; vm.toggleLive(0) }
        vm.takeClockForTest = 40
        vm.togglePerformance()
        return vm.padSpansForTest.orEmpty()
    }

    /** Hits heard on beats 3 and 4 before the take begins: they are not in it. */
    @Test
    fun hitsPlayedBeforeTheTakeBeginsAreNotInIt() {
        val spans = take(listOf(2, 6), emptyList())
        assertEquals("heard at steps 4 and 8, the take begins at 16: $spans", emptyList<Double>(), spans.map { it.from })
    }

    /** The witness: a hit tapped once the take runs is written on its beat. */
    @Test
    fun aHitPlayedInTheTakeIsInIt() {
        assertEquals(listOf(20.0), take(emptyList(), listOf(18)).map { it.from })
    }

    /** A sound of 3 beats at 120, 1000 frames a second (a beat = 500), tapped at the given steps. */
    private fun render(vararg at: Double): FloatArray {
        val clips = listOf(hit)
        val spans = LivePadTake.spans(clips, emptySet(), at.map { LivePadTake.Tap(0, it) }, 0, 16, 4)
        return PadBounce.render(spans, clips, mapOf(0 to Pcm(FloatArray(1500) { 0.5f }, 1, 1000)), 0, 16, 120.0, 1000)!!.data
    }

    /** A long hit tapped again while it rings starts over, as the engine plays it: it is not added to itself. */
    @Test
    fun aLongHitTappedAgainStartsOverInTheTake() {
        val out = render(0.0, 3.0)
        assertEquals("the second hit, heard alone", 0.5f, out[750], 1e-4f)
    }

    /** The witness: tapped once it has ended, each hit is heard at its own level. */
    @Test
    fun hitsFarApartKeepTheirLevel() {
        val out = render(0.0, 12.0)
        assertEquals(0.5f, out[750], 1e-4f)
        assertEquals(0.5f, out[1750], 1e-4f)
    }
}
