package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LiveRemixCells
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red test, nothing repaired): the name a passage gives to an empty brick. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixNomBriqueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** What `LiveRemixCells.place` writes. */
    private fun RhythmViewModel.put(scene: Int, name: String) = session.edit {
        LiveRemixCells.withBrickFor(it, scene, name).let { q -> q.copy(remix = q.remix.withCell(scene, RemixCell(scene, "$name.wav", name)).copy(setId = "song")) }
    }

    private fun RhythmViewModel.label(scene: Int) = project.value.allScenes.getOrNull(scene)?.label.orEmpty()

    @Test
    fun aBrickNamedByItsPassageFollowsTheNextPassage() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.clearScene()
        vm.toggleHit(0, 0)
        vm.put(1, "Voix")
        assertEquals("Voix", vm.label(1))
        vm.put(1, "Batterie")
        assertEquals("the cell plays the drums", "Batterie", vm.project.value.remix.cell(1)?.name)
        assertEquals("the brick is still named after the passage that left", "Batterie", vm.label(1))
    }

    @Test
    fun aBrickWhosePassageWasReplacedThenTakenAwayKeepsNoPassagesName() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.clearScene()
        vm.toggleHit(0, 0)
        vm.put(1, "Voix")
        vm.put(1, "Batterie")
        com.pocketstudio.app.live.LiveRemixCells(vm).also { it.clear(1); it.close() }
        assertEquals("no passage left, yet the empty brick is named after one", "", vm.label(1))
    }
}
