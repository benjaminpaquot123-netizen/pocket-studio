package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.AccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.AnnotatedString
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.time.Duration

/** P-14: the row of the tracks: the chosen chip whole, a name typed never lost, where the layers are in the Mode simple. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P14TrackBarTest {
    @get:Rule
    val compose = createComposeRule()

    private fun idle() = repeat(8) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    /** The part of [tag] on the screen, and its whole width. */
    private fun seen(tag: String): Pair<Float, Int> {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        return n.boundsInRoot.width to n.size.width
    }

    private fun wholeWhenChosen(font: Float, name: String) {
        RuntimeEnvironment.setFontScale(font)
        val tracks = List(8) { InstrumentTrack(it, "$name $it") }
        var selected by mutableIntStateOf(0)
        compose.setContent { PocketStudioTheme { TrackBar(TracksUi(tracks, selected, changeSound = {})) } }
        idle()
        for (i in listOf(4, 7, 2, 5, 0)) {
            selected = i
            idle()
            val (part, whole) = seen("track_$i")
            assertTrue("track $i: $part px of its chip's $whole are on the screen", part >= whole - 1f)
        }
    }

    /** V2-310: « Je choisis une piste : son onglet reste entier à l'écran. » */
    @Test
    fun theChosenChipStaysWholeWithAWideSoundButton() = wholeWhenChosen(2f, "Mélodie du refrain")

    /** The same at the letters' usual size. */
    @Test
    fun theChosenChipStaysWholeAtTheUsualSize() = wholeWhenChosen(1f, "Mélodie du refrain")

    private var name by mutableStateOf("Refrain")

    /** The window's focused field blinks its cursor for ever: the clock is moved by hand while it is open (as RepAccueilNameBackTest). */
    private fun settle() = repeat(5) { compose.mainClock.advanceTimeBy(200); shadowOf(Looper.getMainLooper()).idle() }

    // A field with the cursor in it never lets Robolectric rest (C18tN4NameFieldTest): read, and touched, without waiting.
    private fun nodes(matcher: SemanticsMatcher) = compose.runWithoutImplicitWait { compose.onAllNodes(matcher).fetchSemanticsNodes(atLeastOneRootRequired = false) }

    private fun <T : Function<Boolean>> act(matcher: SemanticsMatcher, key: SemanticsPropertyKey<AccessibilityAction<T>>, call: (T) -> Unit) {
        val action = nodes(matcher).single().config[key].action!!
        compose.runOnUiThread { call(action) }
        settle()
    }

    private fun click(matcher: SemanticsMatcher) = act(matcher, SemanticsActions.OnClick) { it() }

    private val field = hasTestTag("track_name_field")

    private fun renaming() {
        compose.setContent { PocketStudioTheme { TrackBar(TracksUi(listOf(InstrumentTrack(0, name)), 0, rename = { _, n -> name = n })) } }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        openRename()
    }

    private fun openRename() {
        click(hasTestTag("track_0"))
        click(hasText("Renommer") and hasClickAction())
    }

    private fun typed() = nodes(field).single().config.getOrNull(SemanticsProperties.EditableText)?.text

    private fun type(text: String) = act(field, SemanticsActions.SetText) { it(AnnotatedString(text)) }

    /** Retour until the window is gone (the first one may only drop the keyboard). */
    private fun back() {
        repeat(3) {
            if (nodes(field).isEmpty()) return
            compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
            settle()
        }
        assertTrue("the window never closed", nodes(field).isEmpty())
    }

    /** V2-360: « Je tape un nom de piste puis fais retour : le nom est encore là quand je rouvre. » */
    @Test
    @GraphicsMode(GraphicsMode.Mode.LEGACY)
    fun aNameTypedThenRetourIsThereAgain() {
        renaming()
        type("Voix du pont")
        back()
        assertEquals("Retour renames nothing", "Refrain", name)
        openRename()
        assertEquals("Voix du pont", typed())
    }

    /** Control: « Annuler » and « OK » leave no draft, and a name not touched is the track's. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.LEGACY)
    fun annulerAndOkLeaveNoDraft() {
        renaming()
        type("Voix du pont")
        click(hasText("Annuler") and hasClickAction())
        openRename()
        assertEquals("Refrain", typed())
        type("Couplet")
        click(hasText("OK") and hasClickAction())
        assertEquals("Couplet", name)
        openRename()
        assertEquals("Couplet", typed())
    }

    private fun menu(simple: Boolean) {
        compose.setContent {
            PocketStudioTheme { TrackBar(TracksUi(listOf(InstrumentTrack(0, "Refrain")), 0, simple = simple, sheet = if (simple) null else ({}))) }
        }
        idle()
        compose.onNodeWithTag("track_0", useUnmergedTree = true).performClick()
        idle()
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /** V2-365: « En Simple, le menu d'une piste me dit où trouver les couches. » */
    @Test
    fun theSimpleMenuSaysWhereTheLayersAre() {
        menu(simple = true)
        assertEquals("a line about the layers", 1, count("track_menu_layers"))
        compose.onNodeWithText("Les couches d'une piste sont en Mode Pro, dans « Fiche de la piste ».").assertExists()
    }

    /** Control: with the sheet in the menu, no such line. */
    @Test
    fun theFullMenuHasTheSheetItself() {
        menu(simple = false)
        assertEquals(1, count("track_menu_sheet"))
        assertEquals(0, count("track_menu_layers"))
    }
}
