package com.pocketstudio.app.mixer

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * C8 (tri COMPO): « La liste "Joue dans" d'un effet ne montre que les parties présentes dans le
 * morceau. » A part taken out of the song is no longer offered under an effect.
 */
@RunWith(RobolectricTestRunner::class)
class PlaysInSongPartsTest {
    @get:Rule
    val compose = createComposeRule()

    private val threeParts = Project(
        scenes = listOf(Scene("A", label = "Intro"), Scene("B", label = "Couplet"), Scene("C", label = "Drop")),
        song = listOf(SongPart(scene = 0), SongPart(scene = 2), SongPart(scene = 0)),
    )

    @Test
    fun aPartOutOfTheSongIsNotOffered() {
        val labels = playsInLabels(threeParts)
        assertEquals(3, labels.size)  // still by scene index: the effect's choice keeps its meaning
        assertEquals(listOf(0, 2), playsInShown(labels))
    }

    @Test
    fun withNoSongYetEveryPartIsOffered() {
        val labels = playsInLabels(threeParts.copy(song = emptyList()))
        assertEquals(listOf(0, 1, 2), playsInShown(labels))
    }

    @Test
    fun theEffectsBoxShowsOnlyTheSongsParts() {
        val inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION)))
        var picked: Set<Int>? = setOf(-1)
        val actions = MixerActions(
            scenes = MutableStateFlow(playsInLabels(threeParts)),
            setInsertScenes = { _, _, s -> picked = s },
        )
        compose.setContent { PocketStudioTheme { InsertChain(0, inserts, actions) } }
        compose.onNodeWithTag("fx_scene_0_0_0").assertExists()
        compose.onNodeWithTag("fx_scene_0_0_2").assertExists()
        compose.onAllNodesWithTag("fx_scene_0_0_1").assertCountEquals(0)
        // Picking one of the two parts keeps the effect to it, among the song's parts (LOT-COMPO-SORTIE-5: B,
        // out of the song, keeps it too, so playing B alone live still has the effect).
        compose.onNodeWithTag("fx_scene_0_0_2").performClick()
        assertEquals(setOf(1, 2), picked)
    }

    /** LOT-COMPO-SORTIE-5 « "Joue dans" visible même sur un morceau d'une partie ». */
    @Test
    fun aOnePartSongShowsAnEffectKeptToThatPart() {
        val onePart = threeParts.copy(song = listOf(SongPart(scene = 0)))
        val inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION).copy(scenes = setOf(0))))
        val actions = MixerActions(scenes = MutableStateFlow(playsInLabels(onePart)))
        compose.setContent { PocketStudioTheme { InsertChain(0, inserts, actions) } }
        compose.onNodeWithTag("fx_scenes_0_0").assertExists()
        compose.onNodeWithTag("fx_scene_0_0_all").performClick()
    }

    /** LOT-COMPO-SORTIE-5 « effet audible hors morceau »: a part played alone live, out of the song, keeps the effect. */
    @Test
    fun anEffectKeptToSongPartsStillPlaysInThePartsOutOfTheSong() {
        val inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION)))
        var picked: Set<Int>? = setOf(-1)
        val actions = MixerActions(scenes = MutableStateFlow(playsInLabels(threeParts)), setInsertScenes = { _, _, s -> picked = s })
        compose.setContent { PocketStudioTheme { InsertChain(0, inserts, actions) } }
        compose.onNodeWithTag("fx_scene_0_0_0").performClick()
        assertEquals("B is out of the song: the effect still plays there", setOf(0, 1), picked)
    }

    @Test
    fun anEffectKeptToARemovedPartSaysItPlaysNowhere() {
        val inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION).copy(scenes = setOf(1))))
        val actions = MixerActions(scenes = MutableStateFlow(playsInLabels(threeParts)))
        compose.setContent { PocketStudioTheme { InsertChain(0, inserts, actions) } }
        compose.onNodeWithTag("fx_scenes_none_0_0").assertExists()
    }
}
