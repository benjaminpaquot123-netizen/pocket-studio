package com.pocketstudio.app.export

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.mixer.ExportCard
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-146 (seat Ic #77): without the limiter, a file softer than the target is normal, never told in amber as a miss. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t16NoLimiterTest {
    @get:Rule val compose = createComposeRule()

    private fun export(noLimiter: Boolean, peak: Double) = ExportUi(
        files = listOf(File("Techno-song-club-20261105-033338.wav")), savedInMusic = true, loudness = -16.4, truePeakDb = peak,
        seconds = 320.0, writtenFormat = ExportFormat.Wav, targetLufs = -8.0, targetChoice = TargetChoice.CLUB, targetWholeSong = false,
        what = ExportWhat.Song, noLimiter = noLimiter, writtenBits = if (noLimiter) 32 else 24,
    )

    private fun texts(match: SemanticsMatcher) = compose.onAllNodes(match, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }

    private fun show(noLimiter: Boolean, peak: Double = -3.0) {
        compose.setContent { PocketStudioTheme { ExportCard(export(noLimiter, peak), MixerActions(), hasSong = true) } }
        compose.waitForIdle()
    }

    @Test
    fun withoutTheLimiterTheReportSaysItIsNormal() = saidNormal(peak = -3.0)

    /** Its peaks over the ceiling are kept whole in a float WAV: nothing to lower. */
    @Test
    fun peaksKeptWholeAreNormalToo() = saidNormal(peak = 2.0)

    private fun saidNormal(peak: Double) {
        show(noLimiter = true, peak = peak)
        val verdict = texts(hasTestTag("export_verdict")).single()
        assertTrue("green, never amber: $verdict", verdict.startsWith("✓ "))
        assertTrue("it says that it is normal: $verdict", "normal" in verdict && "sans limiteur" in verdict)
        assertEquals("no amber line under it", emptyList<String>(), texts(hasTestTag("export_short")))
        val all = texts(SemanticsMatcher("any") { true })
        assertEquals("never told as a miss", emptyList<String>(), all.filter { "moins fort que la cible" in it || "grésiller" in it })
    }

    /** With the limiter the gap is still told. */
    @Test
    fun withTheLimiterTheGapIsStillTold() {
        show(noLimiter = false)
        assertTrue(texts(hasTestTag("export_verdict")).single().startsWith("Prêt, mais moins fort que la cible"))
    }

    /** The verdict is the file's own: « Sans limiteur » touched after the export says nothing of the file already made. */
    @Test
    fun theChipTouchedAfterwardsDoesNotExcuseAFileMadeWithTheLimiter() {
        compose.setContent { PocketStudioTheme { ExportCard(export(noLimiter = false, peak = -3.0).copy(noLimiter = true), MixerActions(), hasSong = true) } }
        compose.waitForIdle()
        assertTrue(texts(hasTestTag("export_verdict")).single().startsWith("Prêt, mais moins fort que la cible"))
    }

    @Test
    fun theChipPutBackAfterwardsDoesNotBlameAFileMadeWithoutTheLimiter() {
        compose.setContent { PocketStudioTheme { ExportCard(export(noLimiter = true, peak = -3.0).copy(noLimiter = false), MixerActions(), hasSong = true) } }
        compose.waitForIdle()
        assertTrue("sans limiteur" in texts(hasTestTag("export_verdict")).single())
    }
}
