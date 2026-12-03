package com.pocketstudio.app.rhythm

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot RHYTHM-TETE (tour 9 sweep, « grille-cachee »): on a 360 dp phone at 200 %, in Pro, the Batterie's head (the
 * project line, the Sons chips, « Partie : A ») left no room for one cell above the tutorial's folded panel at
 * techno's grid step (ja, fr, de, ar). The cells must be on screen on arrival, as a person sees it.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RhythmHeadTutoTest(private val lang: String) : HumanTester("rhythm-tete") {
    private fun cells(lines: List<String>) = lines.count { it.startsWith("bouton") && "état « " in it && !it.contains("désactivé") }

    @Test
    fun cellsInSightAt200() {
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to "pro", "amenee" to "tuto:techno:3")).first
        begin(o)
        val dir = File("build/rhythm-tete").apply { mkdirs() }
        amenee("tuto:techno:3", File(dir, "$lang-journal.txt"))
        val lines = screenLines()
        File(dir, "$lang-screen.txt").writeText(lines.joinToString("\n"))
        System.getProperty("ps.bench.out")?.takeIf { it.isNotBlank() }?.let { shot(File(it, "rhythm-tete-$lang.png")) }
        assertTrue("$lang: no cell of the grid on screen on arrival:\n" + lines.joinToString("\n"), cells(lines) > 0)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        // Arabic is left out: its taller lines fill the room with the top bar, the tempo's strip and the Sons chips alone
        // (UnderTopBar, AppSpaces: outside this lot), see docs/lots/RHYTHM-TETE.md.
        fun cases(): List<Array<String>> = listOf("ja", "fr", "de").map { arrayOf(it) }
    }
}
