package com.pocketstudio.app.human

import com.pocketstudio.app.ui.DoubleTouchGuard
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C10, LP-29: « Quand je touche « + » pour ajouter un son au live, je choisis un son sans quitter le live (pas
 * la Bibliothèque entière). » An empty pad's « + » opens a small chooser of sounds to hear over Pad Live, not the
 * whole library; a sound placed lands on that pad and Pad Live is still there.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class C10PadLivePickTest : HumanTester("c10-padlive-pick") {
    @Before
    fun notOnTheBench() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        DoubleTouchGuard.reset()
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            check(System.currentTimeMillis() < until) { "$what never came" }
            act("attends 0.5")
        }
    }

    @Test(timeout = 90_000)
    fun anEmptyPadsPlusChoosesASoundInsidePadLive() {
        begin()
        val card = reachTag("launch_padlive")
        assertNotNull("the Pad Live card", card)
        act("touche ${card!!.first} ${card.second}")
        waitFor("Pad Live") { centerOf("padlive") != null }
        standInForTheStarter()
        waitFor("the pads ready") { centerOf("padlive_busy") == null }
        // One pad of page A made empty: its « + ».
        val pad = 15
        onApp { s -> s.onActivity { rhythm()!!.clearLive(pad) } }
        act("attends 0.5")
        val plus = centerOf("padlive_pad_$pad")
        assertNotNull("the empty pad", plus)
        act("touche ${plus!!.first} ${plus.second}")
        waitFor("the chooser") { centerOf("padlive_pick") != null }
        assertNull("not the whole library", centerOf("library_sounds"))
        assertNotNull("Pad Live is still under it", centerOf("padlive"))
        // Sounds to hear, as tiles: one touched plays, « Poser » puts it on the pad.
        val use = centerOf("padlive_pick_sound_use_0")
        assertNotNull("a sound's « Poser »\n" + screenLines().joinToString("\n"), use)
        act("touche ${use!!.first} ${use.second}")
        waitFor("the sound on the pad") { project()?.live?.at(pad) != null }
        waitFor("the chooser closed") { centerOf("padlive_pick") == null }
        assertNotNull("still in Pad Live", centerOf("padlive"))
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
