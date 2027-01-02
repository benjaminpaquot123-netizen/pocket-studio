package com.pocketstudio.model.audit3

import com.pocketstudio.model.AutoTempo
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectSession
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Audit stage 3, 3-2 and 3-4: PIT left ProjectSession's commitQuietEdits (end of a live take) and
 * redo without a test that notices a mutant (the call dropped, publish dropped, the depth ignored,
 * the tag not handed back), and AutoTempo's float edges (needsFit's 0.05, the snap's 0.06) moved.
 * Each test fails on one of them.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class QuietEditsRedoTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun TestScope.session() =
        ProjectSession("p", Project(), ProjectStore(tmp.newFolder()), this, StandardTestDispatcher(testScheduler), clock = { testScheduler.currentTime })

    @Test
    fun quietEditsCommittedAreOneUndoStepBackToTheStart() = runTest {
        val s = session()
        val before = s.project.value
        s.editQuietly { it.copy(name = "Un") }
        s.editQuietly { it.copy(name = "Deux") }
        assertFalse("quiet edits alone are not undoable", s.canUndo.value)
        s.commitQuietEdits(before)
        assertTrue("the take is one undo step, shown at once", s.canUndo.value)
        assertEquals(1, s.undoDepth)
        s.undo()
        assertEquals(before.name, s.project.value.name)
        assertFalse(s.canUndo.value)
        s.redo()
        assertEquals("Deux", s.project.value.name)
    }

    @Test
    fun editsMadeDuringTheTakeFoldIntoItsStep() = runTest {
        val s = session()
        s.edit { it.copy(name = "Avant") }
        val before = s.project.value
        val depth = s.undoDepth
        s.edit { it.copy(name = "Pendant") }
        s.editQuietly { it.copy(name = "Prise") }
        s.commitQuietEdits(before, depth)
        assertEquals("the edit during the take folds into it", depth + 1, s.undoDepth)
        s.undo()
        assertEquals("Avant", s.project.value.name)
    }

    @Test
    fun committingClearsWhatCouldBeRedoneAndPublishesIt() = runTest {
        val s = session()
        s.edit { it.copy(name = "A") }
        s.undo()
        assertTrue(s.canRedo.value)
        val before = s.project.value
        s.editQuietly { it.copy(name = "Prise") }
        s.commitQuietEdits(before)
        assertFalse("the take forgets the redo, and the screens see it", s.canRedo.value)
        assertEquals("Prise", s.project.value.name)
    }

    @Test
    fun redoComesBackWithTheStepAndItsTag() = runTest {
        val s = session()
        s.edit(tag = "nom") { it.copy(name = "Autre") }
        s.undo()
        assertTrue(s.canRedo.value)
        assertFalse(s.canUndo.value)
        assertEquals("nom", s.redo())
        assertEquals("Autre", s.project.value.name)
        assertFalse("nothing left to redo, shown at once", s.canRedo.value)
        assertTrue(s.canUndo.value)
        assertNull("nothing to redo: null", s.redo())
        assertEquals("Autre", s.project.value.name)
    }

    @Test
    fun redoTakesAwayWhatIsOnlyShownFirst() = runTest {
        val s = session()
        var calls = 0
        s.edit { it.copy(name = "Autre") }
        s.undo()
        s.beforeChange = { calls++ }
        s.redo()
        assertEquals(1, calls)
    }

    @Test
    fun aStretchIsNeededFromExactlyTheHairOn() {
        // 0.1 - 0.05 is exactly 0.05 as a double (and the ratio, 2, is still a clean stretch).
        assertTrue("exactly the hair: a stretch", AutoTempo.needsFit(0.1, 0.05))
        assertFalse("under the hair: none", AutoTempo.needsFit(100.0, 100.04))
        assertTrue("over the hair: a stretch", AutoTempo.needsFit(100.0, 100.06))
    }

    @Test
    fun aDetectedTempoSnapsOnlyWithinSixPercent() {
        // 4 s is 8 beats at 120: a tempo detected within 6 % of it snaps there, beyond it stays.
        // (The edge itself is never hit: whole / detected - 1 is never exactly the double 0.06.)
        assertEquals(120.0, AutoTempo.tempoOf(4.0, detected = 120.0 / 1.059), 1e-9)
        assertEquals(120.0 / 1.061, AutoTempo.tempoOf(4.0, detected = 120.0 / 1.061), 1e-9)
        assertEquals(120.0, AutoTempo.tempoOf(4.0, detected = 120.0 / 0.941), 1e-9)
        assertEquals(120.0 / 0.939, AutoTempo.tempoOf(4.0, detected = 120.0 / 0.939), 1e-9)
    }
}
