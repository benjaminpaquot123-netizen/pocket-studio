package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.session.songChordsUi
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.Scale
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** REP-TUTO-2, the key sheet: T12-17, T17-76, T12-67. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class RepTuto2KeySheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR }

    private val wanted = Harmony(root = 5, scale = Scale.Minor, lock = true)
    private var harmony by mutableStateOf(Harmony(root = 0, scale = Scale.Major, lock = true))

    private fun show() {
        compose.setContent { PocketStudioTheme { Box(Modifier.verticalScroll(rememberScrollState())) { TutoKeySheetContent(harmony, wanted, { harmony = it }, {}) } } }
        compose.waitForIdle()
    }

    private fun touch(tag: String) { compose.onNodeWithTag(tag).performScrollTo().performClick(); compose.waitForIdle() }

    private fun state(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    private fun words(tag: String) = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
        .joinToString { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty() }

    /** T12-17: « Quand je rouvre la feuille « Tonalité » du tuto (coréen, téléphone), elle marque la tonalité choisie, et l'en-tête suit mon choix. » */
    @Test
    fun openedAgainItMarksTheSongsKeyAndTheHeaderFollows() {
        I18n.lang = Lang.KO
        show()
        val marked = Scale.entries.filter { it != Scale.Off }.map { "tuto_scale_${it.name}" }.filter { state(it) != null } +
            (0..11).map { "tuto_root_$it" }.filter { state(it) != null }
        assertEquals(listOf("tuto_scale_Major", "tuto_root_0"), marked)
        val english = com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes
        touch("tuto_root_5")
        assertTrue("the header after a first touch: ${words("tuto_key_now")}", words("tuto_key_now").contains(NoteNames.key(5, english)))
        touch("tuto_scale_Dorian")
        assertTrue(words("tuto_key_now"), words("tuto_key_now").contains(NoteNames.key(5, english)) && words("tuto_key_now").contains(tr(Scale.Dorian.label)))
    }

    /** T17-76: « Si je ne change que la gamme, elle est prise en compte tout de suite ; si le tuto en demande une autre, il le dit. » */
    @Test
    fun theScaleAloneIsTakenAtOnceAndTheAskedKeyIsSaid() {
        show()
        touch("tuto_scale_Dorian")
        assertEquals(Harmony(root = 0, scale = Scale.Dorian, lock = true), harmony)
        val said = words("tuto_key_wanted")
        assertTrue("« $said »", said.contains(NoteNames.key(5, false)) && said.contains(Scale.Minor.label))
        touch("tuto_root_5")
        touch("tuto_scale_Minor")
        assertEquals(wanted, harmony)
        assertEquals("the key asked for: nothing more to say", "", words("tuto_key_wanted"))
    }

    /** T12-67: « « Accords du morceau » montre les accords de la tonalité choisie (italien). » */
    @Test
    fun theSongsChordsFollowTheKeyChosenInTheSheet() {
        I18n.lang = Lang.IT
        val song = TutoTarget.of("house")!!.blank()
        show()
        touch("tuto_scale_Minor")
        touch("tuto_root_5")
        assertEquals(wanted, harmony)
        val ui = songChordsUi(song.copy(harmony = harmony), null, english = false)
        val asked = songChordsUi(song.copy(harmony = wanted), null, english = false)
        assertEquals(asked.key, ui.key)
        assertEquals(asked.choices, ui.choices)
        assertTrue(ui.key, ui.key.startsWith(wanted.keyName(false)))
        assertTrue(ui.choices != songChordsUi(song.copy(harmony = Harmony(0, Scale.Major, lock = true)), null, english = false).choices)
    }
}
