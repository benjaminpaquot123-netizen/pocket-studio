package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.export.ShareSheetActions
import com.pocketstudio.app.export.ShareSheetContent
import com.pocketstudio.app.export.ShareSheetUi
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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

/** Lot REP-AIDE: « Volume visé » and the loudness figures say what the user has under their eyes. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class RepAideTargetTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun shown(): String = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { root ->
        val all = ArrayList<String>()
        fun walk(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { all += it.text }
            n.children.forEach(::walk)
        }
        walk(root)
        all
    }.joinToString("\n")

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }

    /** SEA-59. Acceptance: exporting the loop alone, the target never speaks of « tout le morceau ». */
    @Test
    fun aLoopsTargetNeverSpeaksOfTheWholeSong() {
        var ui by mutableStateOf(ExportUi(what = ExportWhat.Loop))
        var pick by mutableStateOf(TargetPick(TargetChoice.STREAMING))
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { ExportCard(ui, MixerActions(), hasSong = true, target = pick) } }
        }
        for (choice in listOf(TargetChoice.STREAMING, TargetChoice.APPLE, TargetChoice.FREE)) {
            pick = TargetPick(choice, freeLufs = -10f)
            ui = ui.copy(what = ExportWhat.Loop)
            compose.waitForIdle()
            val loop = text("export_target_hint")
            assertFalse("$choice, the loop: $loop", "tout le morceau" in loop)
            assertTrue("$choice says what it is measured on: $loop", "toute la boucle" in loop)
            ui = ui.copy(what = ExportWhat.Song)
            compose.waitForIdle()
            assertTrue("$choice, the song: ${text("export_target_hint")}", "sur tout le morceau" in text("export_target_hint"))
        }
    }

    private fun exportHelp(choice: TargetChoice, what: ExportWhat = ExportWhat.Song, lang: Lang = Lang.FR): String {
        I18n.lang = lang
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ExportCard(ExportUi(what = what), MixerActions(), hasSong = true, target = TargetPick(choice, freeLufs = -10f))
                }
            }
        }
        val before = shown()
        compose.onNodeWithTag("help_" + tr("Volume visé"), useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        return shown().removePrefix(before).lines().filter { it.length > 60 && it !in before }.joinToString("\n").also { assertTrue("the help is read", it.isNotBlank()) }
    }

    /** DIALOG-139. Acceptance: the help names only the targets offered under it. */
    @Test
    fun theHelpWhereOneExportsNamesOnlyTheTargetsOffered() {
        val help = exportHelp(TargetChoice.CLUB)
        assertFalse("Apple Music is not offered here: $help", "Apple" in help)
        assertFalse("« Libre » is not offered here: $help", "Libre" in help)
        for (name in listOf("Auto", "Club", "Streaming")) assertTrue("$name is offered: $help", name in help)
    }

    /** A target kept from Mix has its chip here: the help names it then. */
    @Test
    fun aTargetKeptFromMixIsNamedWithItsChip() {
        val help = exportHelp(TargetChoice.APPLE)
        assertTrue(help, "Apple Music" in help)
        assertFalse(help, "Libre" in help)
    }

    /** The loop alone: its help does not speak of the whole song either. */
    @Test
    fun theHelpOfALoopSpeaksOfTheLoop() {
        val help = exportHelp(TargetChoice.STREAMING, ExportWhat.Loop)
        assertFalse(help, "morceau" in help)
        assertTrue(help, "boucle" in help)
    }

    /** The Mix panel offers the six targets: its help keeps them all. */
    @Test
    fun theMixPanelsHelpKeepsThemAll() {
        val help = com.pocketstudio.app.help.ScreenHelp.MASTER_TARGET.text
        for (name in listOf("Auto", "Club", "Streaming", "Apple Music", "Libre")) assertTrue("$name: $help", name in help)
    }

    private val none = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }

    /** AIDE-MESURE, in Mix. Acceptance: the piece playing already, nobody is told to touch ▶. */
    @Test
    fun theMixPlayingSaysToWaitForTheMeasure() {
        var step by mutableIntStateOf(-1)
        compose.setContent {
            PocketStudioTheme {
                MixerScreen(Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), loudness = { none },
                    automation = AutomationUi(playStep = { step }))
            }
        }
        compose.onNodeWithTag("loudness_details").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        assertTrue("stopped: ${text("loudness_chip_details")}", "▶" in text("loudness_chip_details"))
        step = 3
        compose.waitForIdle()
        val playing = text("loudness_chip_details")
        assertFalse("already playing: $playing", "▶" in playing)
        assertTrue("it says to wait: $playing", "attends" in playing)
        step = -1
        compose.waitForIdle()
        assertTrue("stopped again: ${text("loudness_chip_details")}", "▶" in text("loudness_chip_details"))
    }

    /** AIDE-MESURE, at sharing: « Écouter » is « Arrêter » while it plays. */
    @Test
    fun theSharePagePlayingSaysToWaitForTheMeasure() {
        var ui by mutableStateOf(ShareSheetUi("Mon tube", 180, parts = 1, checks = emptyList(), lufs = null, truePeakDb = null, exportLufs = -8.0,
            target = TargetPick(TargetChoice.CLUB)))
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions()) } }
        compose.onNodeWithTag("share_details").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("stopped: ${text("share_loudness_details")}", "« Écouter »" in text("share_loudness_details"))
        ui = ui.copy(playing = true)
        compose.waitForIdle()
        val playing = text("share_loudness_details")
        assertFalse("already playing: $playing", "Écouter" in playing)
        assertTrue("it says to wait: $playing", "attends" in playing)
    }

    /** AIDE-CRETE. Acceptance: Mix and sharing write the same peak the same way, in every language. */
    @Test
    fun thePeakIsWrittenTheSameWayEverywhere() {
        val values = none.copyOf().also { it[NativeEngine.LOUDNESS_SHORT_TERM] = -8.1f; it[NativeEngine.LOUDNESS_TRUE_PEAK] = -1.2f }
        val fr = loudnessDetailsText(values)
        assertTrue(fr, "crête" in fr)
        for (lang in Lang.entries) {
            I18n.lang = lang
            val mix = loudnessDetailsText(values)
            assertFalse("$lang: $mix", Regex("\\bTP\\b") in mix)
            assertEquals("$lang", tr("%s LUFS · crête %s dBTP", loudnessText(-8.1f), loudnessText(-1.2f)), mix)
        }
    }
}
