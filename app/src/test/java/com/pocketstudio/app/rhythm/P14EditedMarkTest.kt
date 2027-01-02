package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.synth.TrackBar
import com.pocketstudio.app.synth.TracksUi
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * P-14, V2-345, as it is seen: « Je change un réglage et je lis encore le nom de mon son, avec un signe « modifié ». »
 * The tab cut « Ma basse · m… »: the mark was written, never read.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P14EditedMarkTest : P14Vm() {
    @get:Rule
    val compose = createComposeRule()

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    private fun shown(font: Float, turned: Boolean = true) {
        val vm = open(Project())
        for ((i, v) in listOf(SynthPatch.OSC_MIX to 0.21f, SynthPatch.SUB to 0.33f, SynthPatch.CUTOFF to 0.44f, SynthPatch.RESONANCE to 0.62f, SynthPatch.F_DECAY to 0.17f)) vm.setSynthParam(i, v)
        vm.keepSynthSound(0, "Ma basse")
        if (turned) vm.setSynthParam(SynthPatch.OSC_MIX, 0.27f)
        RuntimeEnvironment.setFontScale(font)
        val tracks = TracksUi(listOf(InstrumentTrack(0, "Refrain")), 0, changeSound = {}, keptNames = mapOf(0 to vm.keptSoundName(0)!!))
        compose.setContent { PocketStudioTheme { TrackBar(tracks) } }
        idle()
    }

    private fun readWhole(font: Float) {
        shown(font)
        val line = compose.onAllNodes(hasText("Ma basse", substring = true), useUnmergedTree = true).fetchSemanticsNodes().single()
        val text = line.config[SemanticsProperties.Text].joinToString("") { it.text }
        assertTrue("« $text » bears a mark beside the name", text != "Ma basse")
        val laid = mutableListOf<TextLayoutResult>()
        compose.runOnUiThread { line.config[SemanticsActions.GetTextLayoutResult].action!!(laid) }
        assertFalse("« $text » is cut on the tab at font $font", laid.single().isLineEllipsized(0))
    }

    @Test
    fun theNameAndItsMarkAreReadWholeOnTheTab() = readWhole(1f)

    @Test
    fun theNameAndItsMarkAreReadWholeInBigLetters() = readWhole(2f)

    /** The mark in words: in the track's menu, and for a screen reader. */
    @Test
    fun theMenuAndTheScreenReaderSayTheMarkInWords() {
        shown(1f)
        assertEquals("Ma basse · modifié", compose.onNodeWithTag("track_0", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
        compose.onNodeWithTag("track_0", useUnmergedTree = true).performClick()
        idle()
        compose.onNodeWithTag("track_menu_edited", useUnmergedTree = true).assertExists()
        compose.onNode(hasText("Ma basse · modifié")).assertExists()
    }

    /** Control: the kept sound itself, no mark anywhere. */
    @Test
    fun theSoundItselfBearsNoMark() {
        shown(1f, turned = false)
        compose.onNode(hasText("Ma basse"), useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("track_0", useUnmergedTree = true).performClick()
        idle()
        compose.onNodeWithTag("track_menu_edited", useUnmergedTree = true).assertDoesNotExist()
    }
}
