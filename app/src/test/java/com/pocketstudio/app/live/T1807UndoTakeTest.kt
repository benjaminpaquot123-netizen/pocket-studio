package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadTakeRecord
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partSteps
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-083: « J'annule ma prise : la question ne nomme que ce qui part vraiment. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807UndoTakeTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = Project(scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0), SongPart(1))).sanitized()

    /** The same song, the take's pads kept on the audio track [name], from the song's step [start]. */
    private fun withPads(name: String, start: Int): Project {
        val p = song.addAudioTrack(name)!!
        val t = p.audioTracks.last()
        return p.copy(
            audioTracks = p.audioTracks.map { if (it.id == t.id) it.copy(clip = AudioClip("pads.wav", DefaultNames.PADS_LIVE, 4.0, start = start, song = true)) else it },
            padLive = p.padLive.copy(take = PadTakeRecord(t.id, 0, 32, 120.0)),
        )
    }

    private fun asked(p: Project, firstPart: Int): String {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, take = TakeUi.Done(parts = 1, settings = 0, firstPart = firstPart)), LiveActions()) } }
        compose.onNodeWithTag("live_take_undo").performClick()
        compose.waitForIdle()
        val said = compose.onAllNodes(androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.isDialog()), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { it.config.getOrElseNullable(SemanticsProperties.Text) { null }.orEmpty() }.joinToString(" | ") { it.text }
        assertTrue("the question: $said", tr("Annuler la prise ?") in said)
        return said
    }

    @Test
    fun aTakeWithoutPadsNamesNoPadTrack() {
        val said = asked(song, 0)
        assertFalse(said, tr("Pads live") in said)
    }

    @Test
    fun theTrackOfTheTakesPadsIsNamedAsItIsCalled() {
        val said = asked(withPads("Ma voix", 0), 0)
        assertTrue(said, "Ma voix" in said)
        assertFalse(said, tr("Pads live") in said)
    }

    @Test
    fun theSoundOfAnOlderTakeIsNotSaidGone() {
        val said = asked(withPads("Pads live", 0), 1)
        assertFalse(said, tr("Pads live") in said)
    }

    @Test
    fun aTakeAddedAtTheEndTakesAwayOnlyItsParts() {
        val said = asked(withPads("Ma voix", song.partSteps(song.song[0])), 1)
        assertTrue(said, "Ma voix" in said)
        assertFalse("the whole song is not erased: $said", "Le morceau" in said)
    }
}
