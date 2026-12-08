package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CMA-45: « Quand j'annule en Mode simple, un petit message me dit ce qui a été annulé. » */
@RunWith(RobolectricTestRunner::class)
class C04UndoSaysWhatTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun undoingTheTempoSaysTheTempo() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { Project(tempoBpm = 100.0) }
        vm.setTempo(130.0)
        vm.undo()
        assertEquals(tr("Annulé : %s", tr("le tempo")), vm.undoneSaid)
    }

    @Test
    fun nothingToUndoSaysNothing() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        while (vm.session.canUndo.value) vm.session.undo()
        vm.undo()
        assertNull(vm.undoneSaid)
    }

    @Test
    fun eachKindOfStepHasItsWords() {
        val p = Project()
        assertEquals(tr("le tempo"), undoneWhat(p.copy(tempoBpm = 90.0), p))
        assertEquals(tr("le nom du morceau"), undoneWhat(p.copy(name = "X"), p))
        assertEquals(tr("le mixage"), undoneWhat(p.copy(mixer = p.mixer.copy(masterDb = -3f)), p))
        assertEquals(tr("la dernière action"), undoneWhat(p, p))
    }
}
