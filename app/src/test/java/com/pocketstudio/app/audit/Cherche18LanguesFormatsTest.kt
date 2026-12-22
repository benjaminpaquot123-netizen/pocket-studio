package com.pocketstudio.app.audit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.export.ExportSummary
import com.pocketstudio.app.export.shareClock
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.LibraryActions
import com.pocketstudio.app.library.LibraryScreen
import com.pocketstudio.app.library.LibraryUi
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.mixer.AutomationActions
import com.pocketstudio.app.mixer.AutomationCard
import com.pocketstudio.app.mixer.AutomationUi
import com.pocketstudio.app.projects.shortDate
import com.pocketstudio.app.record.versionTime
import com.pocketstudio.app.report.BugReportState
import com.pocketstudio.app.report.Journal
import com.pocketstudio.app.report.bugSummary
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Searcher round 18, zone « langues »: numbers, dates and counts said by the app. Red on purpose (nothing
 * repaired here): docs/audits/ultra/cherche-18/langues.md.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18LanguesFormatsTest {
    @get:Rule
    val compose = createComposeRule()

    private val phone: Locale = Locale.getDefault()

    @After
    fun back() {
        Locale.setDefault(phone)
        I18n.lang = Lang.FR
        Journal.clear()
    }

    /** The share sheet on a phone set to Egyptian Arabic: the length keeps the digits of the lines beside it. */
    @Test
    fun theShareLengthKeepsTheAppsDigitsOnAnArabicPhone() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        I18n.lang = Lang.AR
        assertEquals("3:05", shareClock(185))
    }

    /** « 44,1 kHz » has a decimal point where the language writes one, as every other number of the report. */
    @Test
    fun theExportReportWritesTheRateAsTheLanguageDoes() {
        val wrong = listOf(Lang.EN, Lang.JA, Lang.KO, Lang.ZH_CN, Lang.HI).mapNotNull { l ->
            I18n.lang = l
            ExportSummary(seconds = 60.0, lufs = -14.0, truePeakDb = -1.5, sampleRate = 44100, bits = 16).formatLine().takeIf { "44,1" in it }?.let { "${l.code}: $it" }
        }
        assertEquals("", wrong.joinToString("\n"))
    }

    /** The song's versions and « Mes projets » write the same day in the same order. */
    @Test
    fun aSongVersionsDayIsWrittenAsTheProjectsDate() {
        val at = java.util.GregorianCalendar(2026, 9, 23, 14, 32).timeInMillis
        val later = at + 3 * 86_400_000L
        val wrong = Lang.entries.mapNotNull { l ->
            I18n.lang = l
            // The day and month as « Mes projets » writes them, its year taken off.
            val project = shortDate(at, l).replace("2026", "").trim('/', '.', '-', ' ')
            val version = versionTime(at, later)
            if (version.startsWith(project)) null else "${l.code}: « $version » against « ${shortDate(at, l)} »"
        }
        assertEquals("", wrong.joinToString("\n"))
    }

    /** One gesture since the app opened: « Les 1 derniers écrans et gestes ». */
    @Test
    fun theBugReportSaysOneGestureInTheSingular() {
        Journal.clear()
        Journal.action("▶ Lecture")
        val line = bugSummary(BugReportState(), null).first { "écrans et gestes" in it || "geste" in it }
        assertFalse(line, "Les 1 derniers" in line)
    }

    /** A single pack left to download: « 1 pack », on the button and in its question. */
    @Test
    fun onePackLeftIsSaidInTheSingular() {
        compose.setContent {
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(listOf(PackEntry("essai", "Pack essai", "essai.zip", "a".repeat(64), 2_000_000, 10, 1))))), target = "le pad 1 (Kick)"), LibraryActions()) }
        }
        val button = compose.onNodeWithTag("library_download_all").performScrollTo()
        val said = button.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString("") { it.text }
        assertTrue(said, "1 pack" in said)
        assertFalse(said, "1 packs" in said)
    }

    /** A song of one bar, its curve drawn over the whole song: « 1 mesure », never « 1 mesures ». */
    @Test
    fun aOneBarSongIsSaidInTheSingularUnderItsCurve() {
        val lanes = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 5), mode = AutomationLane.SONG))
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Column { AutomationCard(AutomationUi(lanes, 16, songBars = 1, stepsPerBar = 16), List(16) { Channel() }, emptyList(), AutomationActions()) }
            }
        }
        compose.waitForIdle()
        val said = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("text") { androidx.compose.ui.semantics.SemanticsProperties.Text in it.config }, useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { it.config[androidx.compose.ui.semantics.SemanticsProperties.Text] }.map { it.text }
        assertTrue("the line under the curve is not on screen: $said", said.any { "mesure" in it })
        assertEquals(emptyList<String>(), said.filter { Regex("\\b1 mesures").containsMatchIn(it) })
    }
}
