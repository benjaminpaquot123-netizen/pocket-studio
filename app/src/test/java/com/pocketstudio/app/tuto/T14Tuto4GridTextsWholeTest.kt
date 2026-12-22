package com.pocketstudio.app.tuto

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * T14-TUTO-4, defect 5 (tuto sweep, techno ch. 3: 16 « texte coupé »): once the tutorial brings the rhythm grid in
 * sight, the grid's words under the cells (« Remplir », « Décalage », its arrows) or over them (« 1 → » in Arabic)
 * were drawn half under the tutorial's card. Acceptance: « Aucun texte de la grille n'est caché par la carte du tuto. »
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class T14Tuto4GridTextsWholeTest(private val lang: String, private val device: String, private val mode: String, private val font: String) :
    HumanTester("t14tuto4texts") {
    @Test
    fun noTextOfTheGridIsCut() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to device, "font" to font, "mode" to mode, "amenee" to "tuto:techno:3")).first
        begin(o)
        val journal = File.createTempFile("t14tuto4", ".txt").apply { deleteOnExit() }
        amenee("tuto:techno:3", journal)
        val lines = screenLines()
        val cut = lines.filter { it.startsWith("texte") && "coupé" in it }
        assertTrue("$lang $device $mode $font: $cut\n" + lines.joinToString("\n"), cut.isEmpty())
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2} {3}")
        fun cases(): List<Array<String>> = listOf(
            arrayOf("fr", "phone360", "simple", "200"), arrayOf("de", "phone360", "simple", "200"),
            arrayOf("ja", "phone360", "simple", "200"), arrayOf("ar", "foldable", "simple", "200"),
            arrayOf("ar", "phone360", "pro", "200"), arrayOf("ja", "phone360", "pro", "130"),
        )
    }
}
