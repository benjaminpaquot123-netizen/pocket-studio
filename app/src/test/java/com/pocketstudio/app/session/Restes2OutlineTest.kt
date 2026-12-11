package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.songSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot RESTES-2, DIALOG-126: « Quand l'assistant crée le morceau, une seule ligne « Refrain » (pas plusieurs) dans Morceau. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class Restes2OutlineTest {
    @get:Rule val compose = createComposeRule()

    private fun show(p: Project) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                    sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    private fun outline(): String =
        compose.onNodeWithTag("song_outline", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    private fun wizardSong(id: String): Project {
        val style = StarterWizard.style(id) ?: StarterWizard.STYLES.first()
        return StarterWizard.build(style, StarterWizard.Role.values().associateWith { null }, style.melody.mood, emptyMap())
    }

    /** A chorus the wizard cut around its fill is one « Refrain » in the plan, as it is one row: once per chorus. */
    @Test
    fun theWizardsChorusIsOneRefrainInThePlan() {
        val p = wizardSong("pop")
        val labels = p.allScenes.map { it.label }
        val choruses = songSections(p.song, labels).count { s -> labels.getOrNull(p.song[s.first].scene).orEmpty().startsWith("Refrain") }
        assertTrue("the wizard's song has a chorus", choruses > 0)
        assertTrue("its chorus is cut in pieces (else this test proves nothing)", p.song.count { labels.getOrNull(it.scene).orEmpty().startsWith("Refrain") } > choruses)
        show(p)
        val said = outline()
        assertEquals("« Refrain » once per chorus in « $said »", choruses, Regex("Refrain").findAll(said).count())
        assertFalse("no « Refrain ×2 » in « $said »", said.contains("Refrain ×"))
    }

    /** The same part placed twice by hand still says so (F39: « Couplet ×2 »). */
    @Test
    fun aPartPlacedTwiceByHandStillCountsTwice() {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Couplet"), Scene("C", drums, label = "Refrain"))
        val p = Project(drums = drums, scenes = scenes, song = listOf(SongPart(0, 1), SongPart(1, 2), SongPart(1, 2), SongPart(2, 2))).sanitized()
        show(p)
        assertEquals("Plan : Intro → Couplet ×2 → Refrain", outline())
    }

    @Test
    fun aVariationAloneKeepsItsOwnName() {
        val labels = listOf("Intro", "Refrain", "Refrain 2")
        val name = { i: Int -> labels[i] }
        assertEquals("Intro → Refrain 2", songOutlineWords(songPlanNames(listOf(SongPart(0), SongPart(2)), labels, name)))
        assertEquals("Intro → Refrain 2 ×2", songOutlineWords(songPlanNames(listOf(SongPart(0), SongPart(2), SongPart(2)), labels, name)))
        assertEquals("Intro → Refrain", songOutlineWords(songPlanNames(listOf(SongPart(0), SongPart(1), SongPart(2)), labels, name)))
    }
}
