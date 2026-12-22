package com.pocketstudio.app.human

import com.pocketstudio.app.rhythm.ClosingSaves
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * T12-50 (seats t9-07, t9-27: « l'écran vide après un geste, il faut taper attends 5 »): the bench waited for a blank screen
 * at the launch only ([HumanTester] « firstScreen »). A touch that opens a song shows the opening too, and a loaded machine
 * holds it longer than the end of a gesture waits. The same rule as at the launch: waited for while the bench's own
 * workers run, shown as it is with the bench at rest.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RepBancSiegesScreenTest : HumanTester("ecran-apres-geste") {
    @Before
    fun notInASeatRun() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun touch(words: String, before: () -> Unit = {}) {
        val row = checkNotNull(screenLines().firstOrNull { words in it }) { "no « $words »:\n" + screenLines().joinToString("\n") }
        val (x, y) = Regex("@ (\\d+),(\\d+)").find(row)!!.destructured
        before()
        act("touche $x $y")
    }

    /** A new song opened by a touch (« Pro », the last of its pages) while [save] is still being written. */
    private fun openedWhile(save: suspend () -> Unit): List<String> {
        begin(SeatOptions(simple = false))
        val new = checkNotNull(reachTag("launch_new")) { "no « launch_new »:\n" + screenLines().joinToString("\n") }
        act("touche ${new.first} ${new.second}")
        touch("Je pars de zéro")
        touch("« Pro ") { ClosingSaves.launch(20_000, save) }
        return screenLines()
    }

    @Test
    fun aGestureThatOpensASongIsWaitedForWhileTheBenchIsBusy() {
        val stop = AtomicBoolean(false)
        try {
            val lines = openedWhile {
                // Longer than the app's own wait for a save (ProjectOpening.WAIT_MS, 10 s): the touch alone takes 8 s here.
                val end = System.nanoTime() + 18_000_000_000L
                while (System.nanoTime() < end && !stop.get()) Thread.onSpinWait()
            }
            assertTrue("after the touch, the bench's workers busy, the song's screen is there:\n" + lines.joinToString("\n"), lines.none { "Ouverture du projet" in it } && lines.size > 5)
            // A machine so slow that the touch alone outlasts the app's wait: nothing was waited for, nothing to say.
            assertTrue("$openingWaited s waited are said, never hidden: $benchSaid", openingWaited < OPENING_WAIT_SAID_S || benchSaid.any { "écran attendu" in it })
            println("MESURE T12-50 : ouverture attendue $openingWaited s après le geste")
        } finally {
            stop.set(true)
        }
    }

    @Test
    fun anOpeningWithTheBenchAtRestIsShownAsItIsAfterAGesture() {
        val seen = CountDownLatch(1)
        try {
            val lines = openedWhile { seen.await(18, TimeUnit.SECONDS) }
            assertTrue("the bench at rest does not hide the app's own opening:\n" + lines.joinToString("\n"), lines.any { "Ouverture du projet" in it })
        } finally {
            seen.countDown()
        }
    }
}
