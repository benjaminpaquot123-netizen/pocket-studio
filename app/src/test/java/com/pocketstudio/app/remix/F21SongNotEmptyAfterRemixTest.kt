package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F21, CMA-08: back from the Remix after putting 2 pieces in the song, the song card said
 * « Ton morceau est vide ». Two song clips put on new audio tracks, as the Remix does it, hold music.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class F21SongNotEmptyAfterRemixTest {
    @get:Rule
    val compose = createComposeRule()

    private val empty = "Ton morceau est vide : ajoute tes parties dans l'ordre où elles jouent (Intro, Couplet, Refrain…)."

    /** As the Remix's « mettre sur une nouvelle piste audio » builds it: a song clip, played once. */
    private fun Project.withSongPiece(name: String, atStep: Int): Project {
        val next = addAudioTrack(name)!!
        val added = next.audioTracks.last()
        val clip = AudioClip("$name.wav", name, seconds = 8.0, start = atStep, loopSteps = 4 * stepsPerBar, song = true, once = false, bpm = tempoBpm, scene = null)
        return next.withAudioTrack(added.copy(clip = clip))
    }

    @Test
    fun twoPiecesPutInTheSongAreNotAnEmptySong() {
        val p = Project().withSongPiece("Voix", 0).withSongPiece("Batterie", 16)
        assertEquals(2, p.audioTracks.count { it.clip != null })
        val rows = timelineRows(p)
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(scenes = p.scenes, current = 0, pending = null, song = emptyList(), songIndex = -1, playing = false, tempoBpm = p.tempoBpm, rows = rows),
                    SessionActions(),
                )
            }
        }
        compose.waitForIdle()
        assertEquals("two pieces of the Remix in the song: not « vide »", 0, compose.onAllNodesWithText(empty).fetchSemanticsNodes().size)
    }
}
