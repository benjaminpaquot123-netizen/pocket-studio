package com.pocketstudio.app.record

import android.media.AudioDeviceInfo
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Headphones
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-24, « Que veux-tu enregistrer ? »: the microphone's button and what it asks before the count-in. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P24FeuilleMicroTest {
    @get:Rule(order = 0)
    val pristine = BenchPristineRule()

    @get:Rule(order = 1)
    val compose = createComposeRule()

    @After
    fun back() {
        I18n.lang = Lang.FR
        Headphones.route(emptyList())
    }

    private fun show(font: Float = 1f) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
                PocketStudioTheme { RecordChoiceDialog(keys = {}, pads = {}, mic = {}, dismiss = {}, acid = {}, import = {}) }
            }
        }
        compose.waitForIdle()
    }

    private fun layout(node: SemanticsNode): TextLayoutResult? {
        val out = ArrayList<TextLayoutResult>()
        node.config.getOrElseNullable(SemanticsActions.GetTextLayoutResult) { null }?.action?.invoke(out)
        return out.firstOrNull() ?: node.children.firstNotNullOfOrNull { layout(it) }
    }

    // V2-226: « Je lis le bouton du micro sur deux lignes : les deux lignes sont alignées. »

    private fun theLinesStartTogether(tag: String, lang: Lang, font: Float) {
        I18n.lang = lang
        show(font)
        val text = layout(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode())!!
        assertTrue("control: « ${text.layoutInput.text} » on several lines", text.lineCount > 1)
        val starts = (0 until text.lineCount).map { line ->
            val from = text.getLineStart(line)
            val letter = (from until text.getLineEnd(line)).first { !text.layoutInput.text[it].isWhitespace() }
            text.getHorizontalPosition(letter, usePrimaryDirection = true)
        }
        for (x in starts) assertEquals("the lines start at $starts", starts[0], x, 1.5f)
    }

    @Test
    fun theMicrophonesLinesStartTogether() = theLinesStartTogether("record_choice_mic", Lang.FR, 1f)

    @Test
    fun theMicrophonesLinesStartTogetherInBigLetters() = theLinesStartTogether("record_choice_mic", Lang.DE, 1.3f)

    // V2-356: « Je lis « Mets des écouteurs » avant le décompte. »

    @Test
    fun theSheetSaysToPutHeadphonesOn() {
        Headphones.route(emptyList())
        show()
        compose.onNodeWithTag("audio_headphones").assertIsDisplayed()
    }

    /** With a song, « Où va ta prise » is the last sheet before the count: it says it too. */
    @Test
    fun theSheetOfThePlaceSaysItToo() {
        Headphones.route(emptyList())
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext())
        vm.addSongPart(0)
        compose.setContent { PocketStudioTheme { RecordChoiceDialog(keys = {}, pads = {}, mic = {}, dismiss = {}, vm = vm) } }
        compose.onNodeWithTag("record_choice_mic").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("record_place").assertExists()
        compose.onNodeWithTag("audio_headphones").assertIsDisplayed()
    }

    @Test
    fun control_withWiredHeadphonesTheSheetSaysNothing() {
        Headphones.route(listOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
        show()
        compose.onNodeWithTag("audio_headphones").assertDoesNotExist()
        compose.onNodeWithTag("audio_bluetooth").assertDoesNotExist()
    }
}
