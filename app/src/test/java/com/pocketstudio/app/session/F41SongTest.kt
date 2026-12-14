package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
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

/** Lot F41 (Morceau 5): SEA-33 and SEA-68, guards (not reproduced on the base). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F41SongTest {
    @get:Rule val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private val added = ArrayList<Int>()

    /** Tracks with notes in three parts, none in the song yet. */
    private fun tracks(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"), Scene("C", drums, label = "Refrain"))
        return Project(drums = drums, scenes = scenes, song = emptyList()).sanitized()
    }

    private fun show(p: Project, playing: Boolean) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = playing,
                    tempoBpm = 120.0, sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(addPart = { added += it }),
                arrangeOnly = true,
            )
        }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    /** SEA-33: « Quand je fais un appui long sur une partie à ajouter, les options s'ouvrent au lieu d'ajouter la partie. » (tuto on) */
    @Test
    fun aLongPressOnAPartToAddOpensItsOptionsDuringTheTuto() {
        TutoHints.active = true
        show(tracks(), playing = false)
        compose.onNodeWithTag("add_part_0").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals("a long press added the part", emptyList<Int>(), added)
        compose.onNodeWithTag("add_part_menu").assertExists()
    }

    /** SEA-68: « Quand j'ai des pistes et que la musique joue, l'appli ne me dit pas « Ton morceau est vide » sans expliquer qu'il faut ajouter des parties. » */
    @Test
    fun withTracksPlayingTheSongIsNotCalledEmpty() {
        show(tracks(), playing = true)
        val help = text("song_help")
        assertFalse("« vide » said with tracks playing: $help", help.contains("vide", ignoreCase = true))
        assertTrue("no word about adding the parts: $help", help.contains("Ajoute-les"))
    }

    /** SEA-68: tracks with notes, music stopped: still not « vide ». */
    @Test
    fun withTracksStoppedTheSongIsNotCalledEmpty() {
        show(tracks(), playing = false)
        val help = text("song_help")
        assertFalse("« vide » said with tracks: $help", help.contains("vide", ignoreCase = true))
        assertTrue("no word about adding the parts: $help", help.contains("Ajoute-les"))
    }
}
