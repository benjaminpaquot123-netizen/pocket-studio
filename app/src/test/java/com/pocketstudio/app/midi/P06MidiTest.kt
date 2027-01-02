package com.pocketstudio.app.midi

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-06, the MIDI page: V2-328 (no MIDI, no « plug your keyboard ») and V2-329 (why the grey button does not open). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06MidiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    /** Every text drawn under [tag], the greyed cards' too (they hide from the semantics, not from the eye). */
    private fun drawn(tag: String): List<String> {
        val out = ArrayList<String>()
        fun walk(l: LayoutInfo) {
            l.getModifierInfo().forEach { m ->
                val element = m.modifier
                element.javaClass.declaredFields.filter { it.name == "text" }.forEach { f -> f.isAccessible = true; out += f.get(element).toString() }
            }
            val children = l.javaClass.methods.first { it.name.startsWith("getChildren") && it.parameterCount == 0 }.invoke(l) as List<*>
            children.forEach { walk(it as LayoutInfo) }
        }
        walk(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().layoutInfo)
        return out
    }

    private fun page(available: Boolean) {
        compose.setContent {
            PocketStudioTheme { MidiScreen(MidiUi(available = available), MidiActions(), controller = { ControllerCard(ControllerCardUi(), ControllerCardActions()) }) }
        }
        compose.waitForIdle()
    }

    private val plug = "Aucun contrôleur branché. Branche ton clavier en USB : il est reconnu tout seul."

    /** V2-328, « Sur un appareil sans MIDI, je ne lis plus « Branche ton clavier ». » */
    @Test
    fun withoutMidiNothingAsksToPlugAKeyboard() {
        page(available = false)
        val said = drawn("midi_greyed_controller")
        assertTrue("the greyed card is read: $said", said.any { it.equals("Contrôleur MIDI", ignoreCase = true) })
        assertEquals("still said without MIDI", emptyList<String>(), said.filter { "Branche" in it })
    }

    /** With MIDI, the sentence stays: it is the way in. */
    @Test
    fun withMidiTheCardStillSaysToPlugAKeyboard() {
        page(available = true)
        assertTrue(plug in drawn("controller_card"))
    }

    private var on by mutableStateOf(false)

    /** V2-329, « Je lis à côté du bouton gris pourquoi il ne s'ouvre pas. », in every language, in big text. */
    @Test
    fun theGreyButtonSaysWhyAndTheLitOneDoesNot() {
        var lang by mutableStateOf(Lang.FR)
        RuntimeEnvironment.setFontScale(2f)
        compose.setContent { PocketStudioTheme { key(lang) { AutoKnobsCard(on, {}, {}) } } }
        val said = HashSet<String>()
        for (l in Lang.entries) {
            I18n.lang = l
            lang = l
            on = false
            compose.waitForIdle()
            compose.onNodeWithTag("midi_auto_knobs_open").assertIsNotEnabled()
            assertEquals("$l: the reason is there", 1, compose.onAllNodesWithTag("midi_auto_knobs_why", useUnmergedTree = true).fetchSemanticsNodes().size)
            val why = compose.onNodeWithTag("midi_auto_knobs_why", useUnmergedTree = true)
            val text = why.fetchSemanticsNode().config[SemanticsProperties.Text].single().text
            assertTrue("$l: « $text » names the switch « ${tr("Potards automatiques")} »", tr("Potards automatiques") in text)
            assertTrue("$l: said in its own words", said.add(text))
            val button = compose.onNodeWithTag("midi_auto_knobs_open").getUnclippedBoundsInRoot()
            assertTrue("$l: right under the button", (why.getUnclippedBoundsInRoot().top - button.bottom).value in 0f..16f)
            on = true
            compose.waitForIdle()
            assertEquals("$l: lit, no reason", 0, compose.onAllNodesWithTag("midi_auto_knobs_why", useUnmergedTree = true).fetchSemanticsNodes().size)
        }
    }
}
