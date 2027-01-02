package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.i18n.tr
import java.io.File
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-005: « Je vide une case : un « Annuler » apparaît sur le même écran et nomme la case. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807ClearCellTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun end() {
        try { screens.closeAll() } finally {
            com.pocketstudio.engine.NativeEngine.sink = null
            File(app.filesDir, "mysounds").deleteRecursively()
            kotlinx.coroutines.runBlocking { com.pocketstudio.app.library.MySoundLibrary.refresh(app) }
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "t1807-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private val kick = Project(name = "Cases", scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B")), scene = 0, drums = DrumPattern().toggle(0, 0))

    @Test
    fun anEmptiedCellIsNamedWithItsUndo() {
        val vm = open(kick)
        vm.clearCell(SongPart.DRUMS, 0)
        assertFalse(vm.project.value.cellHasContent(SongPart.DRUMS, 0))
        val said = vm.done.value.orEmpty()
        assertTrue("said: « $said »", tr("Batterie") in said && "A" in said)
        vm.undoDone()
        assertTrue("« Annuler » gives it back", vm.project.value.cellHasContent(SongPart.DRUMS, 0))
        assertNull(vm.done.value)
    }

    @Test
    fun anEmptyCellSaysNothing() {
        val vm = open(kick)
        vm.clearCell(SongPart.DRUMS, 1)
        assertNull(vm.done.value)
    }
}
