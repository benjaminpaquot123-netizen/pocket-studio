package com.pocketstudio.app.library

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.MultiInstrument
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.MySound
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PartySounds
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS, points 06a, 06b and Y5: the library's folders and words. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tAilleursLibraryTest {
    @get:Rule val compose = createComposeRule()

    @After fun back() { I18n.lang = Lang.FR }

    private fun party(kind: String) = shelvesOf(libraryChoices(kind, emptyList(), null), emptyList(), null, party = true)
        .filter { it.title == PartySounds.FAMILY }.flatMap { it.all }.map { it.ref }

    @Test
    fun voicesAndEffectsDoNotShowTheSamePartyFolder() {
        assertTrue(party("vocal").isNotEmpty())
        assertNotEquals("the very same sounds under « Voix » and « Bruitages »", party("vocal"), party("fx"))
    }

    @Test
    fun controlThePartyFolderIsThere() = assertTrue(party("fx").isNotEmpty())

    private fun edit(lang: Lang) {
        I18n.lang = lang
        compose.setContent { PocketStudioTheme { MySoundEditor(MySound("a", "Bes", "kick", "a.wav"), LibraryActions()) {} } }
    }

    /** « Opnemen » is what one does with a microphone; the change is kept with « Opslaan » or « Bewaren ». */
    @Test
    fun inDutchASoundsChangesAreNotRecorded() {
        edit(Lang.NL)
        assertEquals("the button that keeps the changes says « record »", 0, compose.onAllNodesWithText("Opnemen").fetchSemanticsNodes().size)
    }

    @Test
    fun controlInFrenchTheButtonSaysKeep() {
        edit(Lang.FR)
        compose.onNodeWithTag("library_mine_save").assertTextContains("Enregistrer")
    }

    private val piano = MultiInstruments.KNOWN.first()

    private fun askToDelete(instrument: Boolean) {
        val m = if (instrument) PackManifest(piano.pack, piano.name, MultiInstruments.FAMILY, instrument = MultiInstrument(piano.category))
        else PackManifest("drums", "Drums", "Techno")
        val e = PackEntry(m.id, m.name, "${m.id}.zip", "a".repeat(64), 1000, family = m.family)
        compose.setContent {
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(listOf(e))), installed = listOf(m)), target = ""), LibraryActions()) }
        }
        compose.onNodeWithTag("library_delete_${m.id}").performScrollTo().performClick()
    }

    private fun promised() = compose.onAllNodesWithText("Tes projets gardent ceux", substring = true).fetchSemanticsNodes().size

    @Test
    fun deletingAnInstrumentDoesNotPromiseThatProjectsKeepIt() {
        askToDelete(true)
        assertEquals("a project only names its instrument, its sounds go with the pack", 0, promised())
    }

    @Test
    fun controlDeletingADrumPackSaysProjectsKeepTheirSounds() {
        askToDelete(false)
        assertEquals(1, promised())
    }
}
