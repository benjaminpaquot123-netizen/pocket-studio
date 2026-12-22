package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.PadMode
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** CHERCHE-18, zone live: red proofs on ▶ under a ringing hit, and on a pad's mode changed. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveTouchesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val hit = PadLive.pad(0, 0)
    private val loop = PadLive.pad(0, 4)

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun live(beatsPerBar: Int = 4) = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val pads = PadLive.newProject().live.withAt(hit, LiveClip("a.wav", "Coup", 1, oneShot = true)).withAt(loop, LiveClip("b.wav", "Boucle", 4))
            p.copy(beatsPerBar = beatsPerBar, live = pads, padLive = PadLiveSet(home = true, page = 0))
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun rowsOfPlay(sounding: Set<Int>): List<Int> {
        val vm = live()
        vm.livePadsSoundingForTest = sounding
        val rows = mutableListOf<Int>()
        vm.padLive.rowForTest = { first, _, _ -> rows += first }
        vm.padLive.play()
        shadowOf(Looper.getMainLooper()).idle()
        return rows
    }

    /** Witness: nothing sounds, ▶ launches the first row holding a loop. */
    @Test
    fun playInSilenceLaunchesTheLoops() = assertEquals(listOf(loop), rowsOfPlay(emptySet()))

    /** A hit still ringing is no music playing (the button shows ▶): ▶ launches the loops all the same. */
    @Test
    fun playUnderARingingHitLaunchesTheLoops() = assertEquals(listOf(loop), rowsOfPlay(setOf(hit)))

    /** In 3/4, a hit made a loop repeats over a bar: three beats. */
    @Test
    fun aHitMadeALoopLastsABarInThreeFour() {
        val vm = live(beatsPerBar = 3)
        vm.padLive.setMode(hit, PadMode.LOOP)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(3, vm.project.value.live.at(hit)?.beats)
    }

    /** A loop playing, made « Tenir »: no finger holds it, it stops. */
    @Test
    fun aPlayingLoopMadeHeldStops() {
        val vm = live()
        vm.livePadsSoundingForTest = setOf(loop)
        val sent = mutableListOf<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.setMode(loop, PadMode.HOLD)
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("the loop is stopped", listOf(loop), sent)
    }
}
