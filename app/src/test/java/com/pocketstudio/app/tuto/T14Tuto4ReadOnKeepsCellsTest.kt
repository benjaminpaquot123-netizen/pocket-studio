package com.pocketstudio.app.tuto

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * T14-TUTO-4, defect 4 follow-up (tuto sweep once techno ch. 3 is reached: 13 « consigne dépliée cache grille »): the
 * panel had shed its head, kit offer and « Pourquoi ? » to leave the cells to touch in sight; « Lire la suite » brought
 * them all back and the panel covered every cell. Read on, only the words unfold: at least half the cells stay in sight.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class T14Tuto4ReadOnKeepsCellsTest(private val lang: String, private val device: String, private val mode: String, private val font: String) :
    HumanTester("t14tuto4readon") {
    private fun cells(lines: List<String>) = lines.count { it.startsWith("bouton") && "état « " in it && !it.contains("désactivé") }

    @Test
    fun readingOnLeavesTheCellsInSight() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to device, "font" to font, "mode" to mode, "amenee" to "tuto:techno:3")).first
        begin(o)
        val journal = File.createTempFile("t14tuto4", ".txt").apply { deleteOnExit() }
        amenee("tuto:techno:3", journal)
        val a = cells(screenLines())
        val more = reachTag("tuto_text_more")
        assertNotNull("$lang $device $mode $font: no « Lire la suite »", more)
        act("touche ${more!!.first} ${more.second}")
        val after = screenLines()
        val b = cells(after)
        assertTrue("$lang $device $mode $font: $b cells of $a after « Lire la suite »\n" + after.joinToString("\n"), a > 0 && b * 2 >= a)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2} {3}")
        fun cases(): List<Array<String>> = listOf(
            arrayOf("fr", "foldable", "simple", "200"), arrayOf("ja", "phone360", "pro", "100"),
            arrayOf("de", "foldable", "pro", "130"), arrayOf("hi", "foldable", "simple", "200"), arrayOf("de", "foldable", "pro", "200"),
        )
    }
}
