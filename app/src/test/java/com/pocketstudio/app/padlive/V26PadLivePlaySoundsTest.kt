package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/**
 * V26-17: « Dans Pad Live, toucher ▶ quand aucun pad ne joue fait entendre un son dans les 3 s. »
 * ▶ only played the scene (empty in the home « Live » project): silence. Now, nothing playing, ▶
 * also launches the first row holding a loop; pads already playing keep ▶ as it was.
 */
@RunWith(RobolectricTestRunner::class)
class V26PadLivePlaySoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun vmWithPads(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        var live = PadLive.newProject().live
        // Row 0: two hits only; row 1: a loop and a hit.
        live = live.with(PadLive.pad(0, 0), LiveClip("a.wav", "Clap", 1, oneShot = true))
        live = live.with(PadLive.pad(0, 1), LiveClip("b.wav", "Snare", 1, oneShot = true))
        live = live.with(PadLive.pad(0, 4), LiveClip("c.wav", "Boucle", 4))
        live = live.with(PadLive.pad(0, 5), LiveClip("d.wav", "Hit", 1, oneShot = true))
        vm.session.edit { p -> p.copy(padLive = PadLiveSet(home = true, page = 0), live = live) }
        shadowOf(Looper.getMainLooper()).idle()
        return vm
    }

    @Test
    fun playWithNothingPlayingLaunchesTheFirstLoopRow() {
        val vm = vmWithPads()
        vm.livePadsSoundingForTest = emptySet()
        val rows = mutableListOf<Int>()
        vm.padLive.rowForTest = { first, starting, _ -> rows += first; assertTrue("the loop starts: $starting", PadLive.pad(0, 4) in starting) }
        vm.padLive.play()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("▶ launched row 2 (its loop), not the hits' row", listOf(PadLive.pad(0, 4)), rows)
        assertTrue("▶ still starts the playback", vm.transport.value.playing)
    }

    @Test
    fun playWithPadsPlayingKeepsItsWay() {
        val vm = vmWithPads()
        vm.livePadsSoundingForTest = setOf(PadLive.pad(0, 4))
        val rows = mutableListOf<Int>()
        vm.padLive.rowForTest = { first, _, _ -> rows += first }
        vm.padLive.play()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("no row launched while pads play: $rows", rows.isEmpty())
        assertTrue("▶ starts the playback as before", vm.transport.value.playing)
    }
}
