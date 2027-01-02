package com.pocketstudio.app.export

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot P-03, the report of a file made.
 * V2-198: « Je lis « moins fort que la cible » : la raison et le geste à faire sont écrits à côté. »
 * V2-215: « Je lis le bilan : un seul avis dit s'il faut monter, baisser ou envoyer. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1600dp-xxhdpi")
class P03BilanTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun export(
        lufs: Double, peak: Double = -1.2, target: Double = -9.0, format: ExportFormat = ExportFormat.Wav,
        loss: Double? = 1.0, bits: Int = 24,
    ) = ExportUi(
        files = listOf(File("Mon tube.wav")), savedInMusic = true, loudness = lufs, truePeakDb = peak, seconds = 120.0,
        writtenFormat = format, writtenBits = bits, targetLufs = target, targetChoice = TargetChoice.CLUB,
        targetWholeSong = true, lossDb = loss,
    )

    /** Everything the export card and « C'est prêt » say of a file, the verdict first. */
    private fun ExportUi.said(): String =
        (listOf(exportVerdict(summary!!, bilan).first) + shareReportLines(this, simple = false) + shareReportLines(this, simple = true)).joinToString("\n")

    private fun raises(text: String) = Regex("\\bmonte (le|un peu)").containsMatchIn(text)

    private fun lowers(text: String) = Regex("\\bbaisse un peu le volume").containsMatchIn(text)

    /** A mix too soft for the master to reach the target: why, and what to do, in both modes. */
    @Test
    fun softerThanTheTargetSaysWhyAndWhatToDo() {
        val e = export(-14.0)
        assertEquals("Niveau : moins fort que la cible (Club)", e.bilan!!.levelWords())
        for (simple in listOf(false, true)) {
            val lines = shareReportLines(e, simple).joinToString("\n")
            assertTrue("why (simple $simple): $lines", "mix est trop doux" in lines)
            assertTrue("what to do (simple $simple): $lines", "monte le volume général" in lines)
        }
    }

    /** Stopped before crushing the song (decision 1A): the reason was there, never the gesture; nothing at all in the Mode simple. */
    @Test
    fun aMasterThatWouldCrushSaysWhatToLower() {
        val e = export(-11.0, loss = 6.0)
        for (simple in listOf(false, true)) {
            val lines = shareReportLines(e, simple).joinToString("\n")
            assertTrue("why (simple $simple): $lines", "avant d'écraser" in lines)
            assertTrue("what to do (simple $simple): $lines", "baisse un peu les graves" in lines)
            assertFalse("louder would crush it: $lines", raises(lines))
        }
    }

    /** An M4A lowered so that its compression does not crackle: another reason, another gesture. */
    @Test
    fun anM4aLoweredForItsCompressionSaysSo() {
        val lines = shareReportLines(export(-9.9, format = ExportFormat.M4a), simple = true).joinToString("\n")
        assertTrue(lines, "WAV" in lines)
        assertFalse(lines, raises(lines))
    }

    /** At its target, or louder: no line about raising it. */
    @Test
    fun control_atTheTargetNothingToDo() {
        assertNull(export(-9.2).bilan!!.whyLine())
        assertFalse(raises(export(-7.0).said()))
    }

    /** Made without the limiter, a mix under the target is what the mastering asks for: no gesture. */
    @Test
    fun withoutTheLimiterNothingToRaise() {
        val lines = shareReportLines(export(-18.0, bits = 32), simple = false).joinToString("\n")
        assertFalse(lines, raises(lines))
    }

    /** Peaks too high in a file under its target: lower it, and nothing else. */
    @Test
    fun aFileThatCracklesIsOnlyToldToGoDown() {
        for (lufs in listOf(-14.0, -30.0)) {
            val said = export(lufs, peak = 0.4).said()
            assertTrue(said, lowers(said))
            assertFalse("never « up » beside « down »: $said", raises(said))
            assertFalse("never too soft and too loud: $said", "moins fort que la cible" in said)
        }
    }

    /** A Drop at its target in a song of quiet passages: to send, not to raise. */
    @Test
    fun aDropAtItsTargetIsReady() {
        val bilan = ExportBilan(-24.0, -1.2, "WAV", 120.0, TargetChoice.CLUB, -9.0, wholeSong = false, loudLufs = -9.1, lossDb = 1.0)
        assertEquals("Niveau : à la cible (Club)", bilan.levelWords())
        assertEquals("Prêt à partager" to true, exportVerdict(export(-24.0).summary!!, bilan))
    }

    /** Very soft and under the target: the verdict and the reason both say up. */
    @Test
    fun control_aVerySoftFileIsOnlyToldToGoUp() {
        val said = export(-28.0, peak = -14.0).said()
        assertTrue(said, raises(said))
        assertFalse(said, lowers(said))
    }

    /** V2-198 on the share sheet, before the file is made: under the target, the reason and what to do. */
    @Test
    fun theShareSheetSaysWhatToDoToo() {
        for (whole in listOf(true, false)) {
            val said = shareShortLine(lufs = -12.0, targetLufs = -9.0, lossDb = 6.0, wholeSong = whole).orEmpty()
            assertTrue(said, said.contains(TargetReach.why()))
            assertTrue(said, said.endsWith("Pour t'en approcher : baisse un peu les graves."))
        }
    }

    /** V2-199: « Je lis le volume avant de partager : je vois le mot « visé », ou la valeur mesurée. » */
    @Test
    fun theVolumeBeforeSharingSaysItIsAimedAt() {
        val ui = ShareSheetUi(name = "Mon tube", seconds = 150, parts = 4, checks = emptyList(), projectName = "Mon tube")
        var shown by mutableStateOf(ui.copy(exportLufs = -9.0, lufs = -13.0))
        compose.setContent { PocketStudioTheme { ShareSheetContent(shown, ShareSheetActions(), page = true, simple = true) } }
        assertTrue(volume(), volume().startsWith("Volume visé : −9,0"))
        // No volume aimed at: the figure is the one heard, and says so.
        shown = ui.copy(exportLufs = null, lufs = -13.0)
        compose.waitForIdle()
        assertTrue(volume(), volume().startsWith("Volume : −13,0"))
        compose.onNodeWithTag("share_loudness_heard").assertExists()
    }

    private fun volume() =
        compose.onNodeWithTag("share_loudness").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
}
