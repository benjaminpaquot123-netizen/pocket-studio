package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-22, zone live: proofs on the Live grid (bricks holding a song passage, one audio cell emptied). */
@RunWith(RobolectricTestRunner::class)
class C18t22LiveGridTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun twoScenes(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
    }

    /** A brick holding a passage of the song is not taken by « Dupliquer ». */
    @Test
    fun duplicatingDoesNotTakeABrickWithASongPassage() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(remix = it.remix.copy(setId = "s", name = "M").withCell(1, RemixCell(1, "b.wav", "Passage"))) }
        vm.duplicateScene()
        val p = vm.project.value
        assertNull("the copy (brick ${p.scene}) also plays a passage nobody put there", p.remix.cell(p.scene))
    }

    /** « Vider la case » of brick B: the sound keeps playing in the other bricks. */
    @Test
    fun emptyingOneAudioCellKeepsTheOthers() {
        val vm = twoScenes()
        vm.addAudioTrack()
        val id = vm.project.value.audioTracks.last().id
        val key = SongPart.audio(id)
        vm.session.edit { p -> p.copy(audioTracks = p.audioTracks.map { if (it.id == id) it.copy(clip = AudioClip("v.wav", "Voix", seconds = 2.0)) else it }) }
        assertTrue(vm.project.value.cellHasContent(key, 0) && vm.project.value.cellHasContent(key, 1))
        vm.clearCell(key, 1)
        assertFalse("the cell emptied", vm.project.value.cellHasContent(key, 1))
        assertTrue("the cell of brick A was not touched", vm.project.value.cellHasContent(key, 0))
    }
}
