package com.pocketstudio.app.export

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot REP-T17-PARTAGE, T17-144: in Arabic, a file's name and a figure with its unit are each one block (a bidi isolate),
 * so « −12 LUFS » is never read « LUFS 12− » nor a name's pieces scattered in the sentence.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17PartageOrderTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun arabic() { I18n.lang = Lang.AR }

    @After
    fun back() { I18n.lang = Lang.FR }

    private val bilan = ExportBilan(-12.0, -1.0, "M4A, 48 kHz", 158.0, TargetChoice.CLUB, -8.0)
    private val export = ExportUi(loudness = -12.0, truePeakDb = -1.0, seconds = 158.0, targetLufs = -8.0, targetChoice = TargetChoice.CLUB)
    private val file = "Nuit-sur-la-ville-20261222-103000.m4a"

    /** [figure] and its [unit] stand in one left-to-right block, and nowhere else. */
    private fun assertOneBlock(unit: String, text: String) {
        val blocks = Regex("\u2066[−+]?[0-9٠-٩][0-9٠-٩.,٫٬]*\\s$unit\u2069").findAll(text).count()
        assertTrue("« $unit » in one block with its figure: $text", blocks > 0)
        assertEquals("every « $unit »: $text", Regex("(?<![A-Za-z])$unit(?![A-Za-z])").findAll(text).count(), blocks)
    }

    private fun assertNameWhole(name: String, text: String) = assertTrue("the name in one block: $text", "\u2068$name\u2069" in text)

    @Test
    fun theReportKeepsEachFigureWithItsUnit() {
        val lines = bilan.lines().joinToString("\n")
        assertOneBlock("LUFS", lines)
        assertOneBlock("dBTP", lines)
        assertOneBlock("LU", ExportBilan(-12.0, -1.0, "WAV", 158.0, TargetChoice.STREAMING, -14.0).whyLine()!!)
        assertNameWhole("M4A, 48 kHz", bilan.fileLine())
    }

    // The window after « Partager » passes the report's lines a second time through the same marks: nothing doubles.
    @Test
    fun theReportIsMarkedOnce() {
        val said = shareReportLines(export, simple = false).joinToString("\n")
        assertFalse(said, Regex("[\u2066\u2068][^\u2069]*[\u2066\u2068]").containsMatchIn(said))
        assertOneBlock("LUFS", said)
    }

    @Test
    fun theWindowAfterASharingKeepsTheNamesWhole() {
        for (copied in listOf(true, false)) assertNameWhole(file, shareReadyText(listOf(File("/x/$file")), copied))
        assertNameWhole(file, shareBack(emptyList(), listOf(file), returned = true, picked = false).second.single())
    }

    // A minus inside a name is a hyphen: the name is not cut into figures.
    @Test
    fun aNamesDigitsAreNotFigures() {
        val said = shareSigned(shareReadyText(listOf(File("/x/$file")), true))
        assertNameWhole(file, said)
        assertFalse(said, "\u2066" in said)
    }

    private fun shown(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    @Test
    fun theSheetKeepsItsNamesAndFiguresInOrder() {
        val ui = ShareSheetUi("Nuit", 180, parts = 1, checks = emptyList(), lufs = -14.0, truePeakDb = -1.2, projectName = "Mon tube", renameProject = false)
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions()) } }
        compose.waitForIdle()
        assertNameWhole("Mon tube", shown("share_keeps_name"))
        val level = shown("share_loudness")
        assertTrue(level, Regex("\u2066−14[.,٫]0\u2069").containsMatchIn(level))
        assertOneBlock("LUFS", level)
    }

    // Seen on a capture: the day « 22 » ran into the size « 2.3 » and read « 222.3 ».
    @Test
    fun aFilesDateAndSizeAreTwoBlocks() {
        val said = MyExports.detail(MyExport(file, android.net.Uri.parse("content://a/1"), 2_400_000, 1_766_400_000, null))
        assertTrue(said, Regex("\u2068[^\u2066-\u2069]+\u2069 · \u2068[^\u2066-\u2069]+\u2069").matches(said))
    }

    // T17-144: the phrase's own two figures.
    @Test
    fun aTempoAndALevelAreEachOneBlock() {
        assertEquals("السرعة \u206684 BPM\u2069، \u2066−12 LUFS\u2069", wholeFigures("السرعة 84 BPM، −12 LUFS"))
    }

    @Test
    fun leftToRightTextIsUntouched() {
        I18n.lang = Lang.FR
        val all = bilan.lines().joinToString() + shareReadyText(listOf(File("/x/$file")), true)
        assertFalse(all, all.any { it in '\u2066'..'\u2069' })
    }
}
