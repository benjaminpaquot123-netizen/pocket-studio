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
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F01, LP-28: Pad Live's « ← » leads back to the home it was opened from (« Que veux-tu faire ? », its Pad Live
 * card), and the phone's Retour still works there afterwards (it leaves the app, the song said saved).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class F01PadLiveBackTest : HumanTester("f01-padlive-back") {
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

    @Test(timeout = 60_000)
    fun backArrowLeadsHomeThenTheSystemBackStillWorks() {
        begin()
        val card = reachTag("launch_padlive")
        assertNotNull("the Pad Live card", card)
        act("touche ${card!!.first} ${card.second}")
        waitFor("Pad Live") { centerOf("padlive") != null }
        standInForTheStarter()
        waitFor("the pads ready") { centerOf("padlive_busy") == null }
        val back = centerOf("padlive_back")
        assertNotNull("Pad Live's ←", back)
        act("touche ${back!!.first} ${back.second}")
        assertNull("Pad Live closed", centerOf("padlive"))
        assertNotNull("the home it came from, its Pad Live card there", reachTag("launch_padlive"))
        var behind = false
        onApp { s -> s.onActivity { behind = shadowOf(it).isTaskMovedToBack } }
        assertTrue("not sent behind by ←", !behind)
        act("retour")
        onApp { s -> s.onActivity { behind = shadowOf(it).isTaskMovedToBack } }
        assertTrue("the phone's Retour does something on the home: it leaves the app", behind)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
