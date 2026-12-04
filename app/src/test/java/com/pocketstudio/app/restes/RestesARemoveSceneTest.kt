package com.pocketstudio.app.restes

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot RESTES-A, REV-73: « On peut supprimer une scène vide » (the app's action; Annuler brings it back). */
@RunWith(RobolectricTestRunner::class)
class RestesARemoveSceneTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p ->
            val a = p.let { it.copy(drums = it.drums.toggle(0, 0)) }.sanitized().renameScene(0, "Intro")
            val b = a.switchScene(1).renameScene(1, "Vide")
            val c = b.switchScene(2).let { it.copy(drums = it.drums.toggle(1, 4)) }.sanitized().renameScene(2, "Drop")
            c.switchScene(0).copy(song = listOf(SongPart(0), SongPart(2))).sanitized()
        }
        return vm
    }

    @Test
    fun anEmptySceneGoesInOneUndoStep() {
        val vm = vm()
        assertEquals(3, vm.project.value.allScenes.size)
        assertTrue(vm.canRemoveScene(1))
        assertFalse("a full scene stays", vm.canRemoveScene(0))
        vm.removeEmptyScene(1)
        assertEquals(2, vm.project.value.allScenes.size)
        assertEquals("Drop", vm.project.value.allScenes[1].label)
        vm.undo()
        assertEquals(3, vm.project.value.allScenes.size)
    }

    @Test
    fun aFullSceneIsNeverRemoved() {
        val vm = vm()
        vm.removeEmptyScene(0)
        assertEquals(3, vm.project.value.allScenes.size)
    }
}
