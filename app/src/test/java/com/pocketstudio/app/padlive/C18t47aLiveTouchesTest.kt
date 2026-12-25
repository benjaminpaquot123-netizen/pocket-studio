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

/** Lot C18T-47A: ▶ in Pad Live while a one-shot pad still rings (C18-live-62). */
@RunWith(RobolectricTestRunner::class)
class C18t47aLiveTouchesTest {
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
}
