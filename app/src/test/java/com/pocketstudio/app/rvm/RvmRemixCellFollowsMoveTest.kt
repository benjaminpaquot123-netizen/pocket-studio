package com.pocketstudio.app.rvm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.RemixCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** REV-216: the Remix passage put in a brick's cell follows the brick when it is moved (and Annuler brings it back). */
@RunWith(RobolectricTestRunner::class)
class RvmRemixCellFollowsMoveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        vm.session.edit { it.copy(remix = it.remix.withCell(0, RemixCell(0, "a.wav", "Passage A"))) }
        return vm
    }

    @Test
    fun aSwappedBrickTakesItsPassageAlong() {
        val vm = vm()
        vm.moveScene(0, 1)
        assertEquals("Passage A", vm.project.value.remix.cell(1)?.name)
        assertNull(vm.project.value.remix.cell(0))
        vm.undo()
        assertEquals("Passage A", vm.project.value.remix.cell(0)?.name)
        assertNull(vm.project.value.remix.cell(1))
    }

    @Test
    fun aBrickMovedOverAnotherReplacesItsPassage() {
        val vm = vm()
        vm.session.edit { it.copy(remix = it.remix.withCell(1, RemixCell(1, "b.wav", "Passage B"))) }
        vm.moveScene(0, 1, replace = true)
        assertEquals("Passage A", vm.project.value.remix.cell(1)?.name)
        assertNull(vm.project.value.remix.cell(0))
    }
}
