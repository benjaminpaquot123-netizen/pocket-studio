package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.TrackColors
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-N5 (as C18-morceau-35, lot 55): « TalkBack dit la couleur de chaque piste et laquelle est choisie. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class C18tN5TrackColourTest {
    @get:Rule
    val compose = createComposeRule()

    private var lang by mutableStateOf(Lang.FR)
    private var color by mutableStateOf(3)

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                key(lang) { TrackBar(TracksUi(listOf(InstrumentTrack(0, "Basse", color = color)), 0, setColor = { _, c -> color = c })) }
            }
        }
        compose.waitForIdle()
    }

    private fun open() {
        compose.onNodeWithTag("track_0").performClick()
        compose.onNodeWithText(tr("Couleur")).performClick()
        compose.waitForIdle()
    }

    private fun discs() = TrackColors.indices.map { compose.onNodeWithTag("track_color_$it").fetchSemanticsNode().config }
    private fun names() = discs().map { it.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty() }
    private fun chosen() = discs().withIndex().filter { it.value.getOrNull(SemanticsProperties.Selected) == true }.map { it.index }

    @Test
    fun everyColourHasAName() {
        I18n.lang = Lang.FR
        show()
        open()
        // The words of the « Pistes » screen (AudioTracksScreen.colorName, lot 55).
        assertEquals(listOf("Bleu ciel", "Orange", "Vert", "Violet", "Jaune", "Turquoise", "Rose", "Lavande"), names())
        compose.onNodeWithText(tr("Fermer")).performClick()
        I18n.lang = Lang.EN
        lang = Lang.EN
        compose.waitForIdle()
        open()
        assertFalse("a colour without a name: ${names()}", names().any(String::isBlank))
        assertEquals("no colour twice", TrackColors.size, names().toSet().size)
    }

    @Test
    fun theChosenColourIsSaid() {
        show()
        open()
        assertEquals("the track's own colour", listOf(3), chosen())
        assertEquals(List(TrackColors.size) { Role.RadioButton }, discs().map { it.getOrNull(SemanticsProperties.Role) })
        compose.onNodeWithTag("track_color_5").performClick()
        compose.waitForIdle()
        open()
        assertEquals("the one just touched", listOf(5), chosen())
    }

    @Test
    fun control_aTouchStillPaintsTheTrack() {
        show()
        open()
        compose.onNodeWithTag("track_color_5").performClick()
        compose.waitForIdle()
        assertEquals(5, color)
    }
}
