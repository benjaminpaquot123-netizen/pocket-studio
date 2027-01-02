package com.pocketstudio.app.human

import com.pocketstudio.app.padlive.PlayedTakeUi
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T15-Ia (seat Ia, round 15): « Ta prise » came one move late, with another count of bars than its button's; the glossary's
 * « Écouter un exemple » was touched and the sound line said that nothing played.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RepBancSiegesSoundTest : HumanTester("son-au-bon-coup") {
    @Before
    fun notInASeatRun() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun lines() = screenLines().joinToString("\n")

    private fun tap(tag: String): String {
        val at = checkNotNull(reachTag(tag)) { "no « $tag »:\n" + lines() }
        return act("touche ${at.first} ${at.second}")
    }

    private fun padLive() {
        padsAsOnASeat = true
        begin(SeatOptions(amenee = AMENEE_PADLIVE))
        amenee(AMENEE_PADLIVE, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
    }

    /** The bar the take ends on is at most one bar away: the move after « touche pour finir » (longer than a bar) shows the sheet. */
    @Test
    fun theTakesSheetComesAtTheRightMoveWithItsButtonsBars() {
        padLive()
        val vm = rhythm()!!
        val loop = (0 until 16).first { project()!!.live.at(it)?.oneShot == false }
        tap("padlive_pad_$loop")
        tap("padlive_played")
        var moves = 0
        while (vm.padLive.played.ui.value !is PlayedTakeUi.Recording && moves++ < 20) act("attends 1")
        act("attends 3")
        val shown = lines()
        val said = Regex("(\\d+) mesures? · touche pour finir").find(shown)?.groupValues?.get(1)?.toInt()
        tap("padlive_played")
        val bar = 60.0 / project()!!.tempoBpm * project()!!.beatsPerBar
        act("attends ${"%.1f".format(java.util.Locale.ROOT, bar + 0.2)}")
        val after = lines()
        val sheet = Regex("Ta prise : (\\d+) mesure").find(after)?.groupValues?.get(1)?.toInt()
        assertTrue("the sheet is there on the move after:\n$after", sheet != null)
        assertTrue("the button said $said, the sheet $sheet", said != null && sheet!! in said..said + 1)
    }

    /** A machine loaded by other seats does not make the bench's clock run: a touch lasts what a touch lasts. */
    @Test
    fun aTakeDoesNotGrowWhileTheBenchWorks() {
        padLive()
        val vm = rhythm()!!
        val loop = (0 until 16).first { project()!!.live.at(it)?.oneShot == false }
        tap("padlive_pad_$loop")
        tap("padlive_played")
        var moves = 0
        while (vm.padLive.played.ui.value !is PlayedTakeUi.Recording && moves++ < 20) act("attends 1")
        val said = Regex("(\\d+) mesures? · touche pour finir").find(lines())!!.groupValues[1].toInt()
        val end = System.nanoTime() + 9_000_000_000L
        val stop = java.util.concurrent.atomic.AtomicBoolean(false)
        com.pocketstudio.app.rhythm.ClosingSaves.launch(20_000) { while (System.nanoTime() < end && !stop.get()) Thread.onSpinWait() }
        try {
            tap("padlive_played")
            val bar = 60.0 / project()!!.tempoBpm * project()!!.beatsPerBar
            act("attends ${"%.1f".format(java.util.Locale.ROOT, bar + 0.2)}")
        } finally {
            stop.set(true)
        }
        val sheet = Regex("Ta prise : (\\d+) mesure").find(lines())?.groupValues?.get(1)?.toInt()
        assertTrue("the button said $said, the sheet $sheet", sheet != null && sheet in said..said + 1)
    }

    @Test
    fun theExampleOfAHelpIsHeard() {
        begin(SeatOptions(amenee = AMENEE_SONG))
        amenee(AMENEE_SONG, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        tap("help_Swing")
        val said = tap("help_listen")
        assertTrue("the help stays, its button says it plays:\n" + lines(), "Arrêter l'écoute" in lines())
        assertTrue("the ear hears what the button says:\n$said", "l'exemple du mot « Swing »" in said)
        val later = act("attends 40")
        assertTrue("ended, the button says so:\n" + lines(), "Écouter un exemple" in lines())
        assertTrue("and the ear too:\n$later", "l'exemple du mot" !in later)
    }
}
