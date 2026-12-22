package com.pocketstudio.app.human

import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.PcmListenPlayer
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.SoundRef
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 18, wave 1 (seats Ee #71, Fe #13, Hf #37, Ie #45 and #93, Ce #41): « Son : rien ne joue. » after a touch that did
 * play a sound: a library sound of a fifth of a second is over before the screen is taken, and the Guide's comparison
 * (« Sans / Avec ») was no source of the sound line at all. That the app plays: V26LibraryPreviewPlaysTest, without the bench.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchListenedToTest : HumanTester("listened") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun silentPhone() {
        begin()
        act("attends 0.5")
        val before = act("attends 0.5")
        assertTrue("silent before the touch: $before", SILENT in before)
    }

    @Test
    fun aShortLibrarySoundIsHeardOnceOver() {
        silentPhone()
        onApp { s -> s.onActivity { ViewModelProvider(it)[SoundLibraryViewModel::class.java].preview(SoundRef.Kit(0)) } }
        // The sound is made on another thread: the seat's next screens, a few at most.
        val screens = (0 until 20).map { act("attends 1") }
        val told = screens.filter { SILENT !in it }
        assertTrue("the library's sound is never heard: ${screens.distinct()}", told.isNotEmpty())
        assertTrue("said as the library's: $told", told.all { "bibliothèque" in it })
        assertTrue("told on its screen only, not on the next ones: $screens", told.size <= 2 && SILENT in screens.last())
    }

    @Test
    fun aComparisonIsHeardWhileItPlaysThenOnceOver() {
        silentPhone()
        val player = PcmListenPlayer()
        onApp { s -> s.onActivity { assertTrue(player.play(Pcm(FloatArray(2 * 8 * 48_000), 2, 48_000)) {}) } }
        val during = act("attends 1")
        assertTrue("the comparison plays: $during", "une écoute joue" in during)
        val end = act("attends 12")
        assertTrue("it ended since the screen before: $end", "a joué" in end)
        assertTrue("then nothing", SILENT in act("attends 1"))
    }

    @Test
    fun aSoundCutByTheAppIsNoLongerPlaying() {
        silentPhone()
        val player = PcmListenPlayer()
        onApp { s -> s.onActivity { player.play(Pcm(FloatArray(2 * 8 * 48_000), 2, 48_000)) {} } }
        act("attends 1")
        onApp { s -> s.onActivity { player.stop() } }
        act("attends 0.2")
        val after = act("attends 0.2")
        assertFalse("stopped: $after", "une écoute joue" in after)
    }

    private companion object {
        const val SILENT = "rien ne joue"
    }
}
