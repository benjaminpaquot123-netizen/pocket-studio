package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LiveRemixCells
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the song passages put in the Live's bricks. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixBriquesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    /** Brick A: a drum hit and a passage. Brick B: a passage alone, as « Dans le Live » leaves it. */
    private fun twoPassages(): RhythmViewModel {
        val vm = vm()
        vm.clearScene()
        vm.toggleHit(0, 0)
        // What `LiveRemixCells.place` writes: the brick made and named, then its cell.
        for ((scene, name) in listOf(0 to "Refrain", 1 to "Voix")) vm.session.edit {
            LiveRemixCells.withBrickFor(it, scene, name).let { q -> q.copy(remix = q.remix.withCell(scene, RemixCell(scene, "$name.wav", name)).copy(setId = "song")) }
        }
        assertEquals("brick B is there, named after its passage", "Voix", vm.project.value.allScenes.getOrNull(1)?.label)
        assertEquals("on brick A", 0, vm.project.value.scene)
        return vm
    }

    @Test
    fun duplicatingNeverLandsOnABrickThatHoldsAPassage() {
        val vm = twoPassages()
        assertTrue("brick B: a passage, no note", vm.project.value.allScenes.getOrNull(1)?.isEmpty != false)
        vm.duplicateScene()
        val p = vm.project.value
        assertTrue("brick B holds the passage « Voix » alone, and gets the copy of A", p.allScenes.getOrNull(1)?.isEmpty != false)
    }

    @Test
    fun aNewPartHoldsNoPassageOfAnother() {
        val vm = twoPassages()
        vm.newScene()
        val p = vm.project.value
        assertNull("the new, empty part already plays « ${p.remix.cell(p.scene)?.name} »", p.remix.cell(p.scene))
    }

    @Test
    fun aCopiedBrickKeepsItsPassage() {
        val vm = vm()
        vm.clearScene()
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(remix = it.remix.withCell(0, RemixCell(0, "a.wav", "Refrain"))) }
        vm.duplicateScene()
        val p = vm.project.value
        assertEquals("the copy is shown, with its drums", true, p.scene == 1 && 0 in p.drums.lanes[0].hits)
        assertEquals("the copy lost its passage", "a.wav", p.remix.cell(1)?.file)
    }
}
