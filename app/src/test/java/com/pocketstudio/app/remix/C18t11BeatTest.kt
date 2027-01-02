package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongPlace
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.sceneView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-11 (C18-remix-97): « Mettre … dans mon projet » and the beat already there. */
@RunWith(RobolectricTestRunner::class)
class C18t11BeatTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val set = StemSet(File(app.filesDir, "boys"), "Boys", 80.0, 0L, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    private val parts = listOf(SongSection("Intro", 0, 4), SongSection("Refrain", 4, 8), SongSection("Couplet", 12, 8), SongSection("Refrain", 20, 8))

    /** A beat in brique A, no structure; then the voice put on it with the window's own choices ([bricks]: null, as they come). */
    private fun voiceOnMyBeat(place: SongPlace, bricks: Boolean?): Project {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.clearScene()
        vm.selectPad(0)
        listOf(0, 4, 8, 12).forEach { vm.toggleStep(it) }
        val before = vm.project.value
        assertTrue(before.song.isEmpty())
        assertEquals(4, before.drums.lanes[0].hits.size)
        val asOffered = SongImport.defaults(before).copy(place = place)
        vm.useSong(set, null, if (bricks == null) asOffered else asOffered.copy(bricks = bricks), parts)
        return vm.project.value
    }

    private fun Project.beatHeard() = song.any { sceneView(it.scene).drums.lanes[0].hits.isNotEmpty() }

    @Test
    fun control_withoutTheBricksTheBeatPlaysUnderTheVoice() = assertTrue(voiceOnMyBeat(SongPlace.VoiceOnly, false).beatHeard())

    @Test
    fun theVoiceAloneOnMyBeatIsHeardWithMyBeat() {
        val p = voiceOnMyBeat(SongPlace.VoiceOnly, null)
        assertTrue("my beat is in no part of the song: ${p.song.map { it.scene }}", p.beatHeard())
    }

    @Test
    fun theWholeSongFromBriqueAIsHeardWithMyBeat() {
        val p = voiceOnMyBeat(SongPlace.Whole, null)
        assertTrue("my beat is in no part of the song: ${p.song.map { it.scene }}", p.beatHeard())
    }

    /** Ticked by hand: the parts are made, and the beat plays in each of them. */
    @Test
    fun theBricksTickedByHandCarryMyBeat() {
        val p = voiceOnMyBeat(SongPlace.VoiceOnly, true)
        assertEquals("the parts: ${p.song}", listOf("Intro", "Refrain", "Couplet", "Refrain"), p.song.map { p.sceneLabel(it.scene) })
        assertTrue("a part without my beat: ${p.song}", p.song.all { p.sceneView(it.scene).drums.lanes[0].hits.size == 4 })
    }
}
