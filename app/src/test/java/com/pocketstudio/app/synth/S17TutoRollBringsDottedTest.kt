package com.pocketstudio.app.synth

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 9, S17 (replay t9-s17-glisse-pointille: detroit chapter 5, step « lead_do », pt-BR, Pro, 130 %, phone360):
 * « Toucher la ligne des notes qui restent (tuto_notes_left) amène les notes en pointillé (La4, Do5, Mi5) dans la partie
 * visible du rouleau ; les toucher fait passer le bouton à « Falta tocar 1 nota pontilhada ». » On the bench's way in
 * (amenée tuto:detroit:5, « Criar a faixa Melodia »): the rows in sight, then a dotted note touched counts.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class S17TutoRollBringsDottedTest : HumanTester("s17-glisse-pointille") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun screen() = "\n" + screenLines().joinToString("\n")

    @Test
    fun theDottedNotesComeInSightAndTakeTheTouch() {
        val (o, warnings) = SeatOptions.parse(mapOf("lang" to "pt-BR", "device" to "phone360", "font" to "130", "mode" to "pro", "amenee" to "tuto:detroit:5"))
        assertTrue(warnings.toString(), warnings.isEmpty())
        begin(o)
        val journal = File.createTempFile("amenee", ".txt").apply { deleteOnExit() }
        amenee("tuto:detroit:5", journal)
        assertTrue(journal.readText(), journal.readLines().last().startsWith("#0 AMENEE prête"))
        val need = centerOf("tuto_need")
        assertNotNull("no « tuto_need »" + screen(), need)
        act("touche ${need!!.first} ${need.second}")
        act("attends 1")
        // The line of the notes left touched: the dotted notes' rows (Lá3, Dó4, Mi4 as the roll names them: 69, 72, 76;
        // « La4, Do5, Mi5 » in the seat's words) are in the rows in sight, above the tutorial's panel.
        val line = centerOf("tuto_notes_left")
        assertNotNull("no « tuto_notes_left »" + screen(), line)
        act("touche ${line!!.first} ${line.second}")
        act("attends 1")
        val panel = centerOf("tuto_panel")?.second ?: Float.MAX_VALUE
        val grid = compose.onNodeWithTag("roll_key_69", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val lineBottom = compose.onNodeWithTag("tuto_notes_left", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.bottom
        for (pitch in listOf(69, 72, 76)) {
            val at = centerOf("roll_key_$pitch")
            assertNotNull("row $pitch not drawn" + screen(), at)
            assertTrue("row $pitch out of sight (y ${at!!.second}, the line ends at $lineBottom, the panel at $panel)" + screen(), at.second > lineBottom && at.second < panel)
        }
        assertTrue("10 dotted notes to touch" + screen(), "Faltam tocar 10 notas pontilhadas" in screenLines().joinToString("\n"))
        // The bar's first dotted note (Lá3, at its start) touched: one fewer to touch.
        act("touche ${(grid.right + 12f).toInt()} ${((grid.top + grid.bottom) / 2).toInt()}")
        act("attends 1")
        val lines = screenLines().joinToString("\n")
        assertTrue("the dotted note did not take the touch" + screen(), "Faltam tocar 9 notas pontilhadas" in lines)
    }
}
