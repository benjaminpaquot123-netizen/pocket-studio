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
 * T14-TUTO-4, defect 4 (tuto sweep, techno ch. 3: 9 « amenée ratée », the foldable at 200 % and the narrow phone in
 * Japanese at 100 %): « Reprendre le tuto » touched, the tutorial never came back. Acceptance: « Le tuto amène bien à
 * la grille rythme au chapitre 3 de la Techno. »
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class T14Tuto4AmeneeFoldableTest(private val lang: String, private val device: String, private val mode: String, private val font: String) :
    HumanTester("t14tuto4amenee") {
    @Test
    fun theChapterIsReached() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to device, "font" to font, "mode" to mode, "amenee" to "tuto:techno:3")).first
        begin(o)
        val journal = File.createTempFile("t14tuto4", ".txt").apply { deleteOnExit() }
        val r = runCatching { amenee("tuto:techno:3", journal) }
        assertTrue("$lang $device $mode $font: ${r.exceptionOrNull()?.message}\n" + screenLines().joinToString("\n"), r.isSuccess)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1} {2} {3}")
        fun cases(): List<Array<String>> = listOf(arrayOf("fr", "foldable", "pro", "200"), arrayOf("ja", "phone360", "pro", "100"))
    }
}
