package com.pocketstudio.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * REP-ETAGE-1, point 4: two threads changing the project at once keep both changes. The cut screen's first auto cuts,
 * written from a worker while a piece landed on a live pad, put back the project of before: the pad was empty and the
 * message said the piece was on it (C18t49AllerVoirTest, red in the big suite only).
 */
class ProjectSessionTwoThreadsTest {
    private val dir = Files.createTempDirectory("two-threads").toFile()
    private val scope = CoroutineScope(Dispatchers.Default + Job())

    @After
    fun clean() { scope.cancel(); dir.deleteRecursively() }

    /** [slow] is held in the middle of its change on a worker while the project is renamed here; the project after both. */
    private fun renamedDuring(slow: ProjectSession.(hold: () -> Unit) -> Unit): Project {
        val session = ProjectSession("p", Project(name = "avant"), ProjectStore(dir), scope, Dispatchers.IO)
        val inside = CountDownLatch(1)
        val renamed = CountDownLatch(1)
        val worker = thread { session.slow { inside.countDown(); renamed.await(300, TimeUnit.MILLISECONDS) } }
        assertTrue("the slow change never started", inside.await(5, TimeUnit.SECONDS))
        session.edit { it.copy(name = "après") }
        renamed.countDown()
        worker.join(5_000)
        assertTrue("the slow change never ended", !worker.isAlive)
        assertEquals("the name given meanwhile is lost", "après", session.project.value.name)
        session.undo()
        assertEquals("« Annuler » no longer takes the name back", "avant", session.project.value.name)
        session.redo()
        return session.project.value
    }

    @Test
    fun aQuietChangeOnAnotherThreadKeepsTheEditMadeMeanwhile() {
        val p = renamedDuring { hold -> editQuietly { hold(); it.copy(tempoBpm = 97.0) } }
        assertEquals(97.0, p.tempoBpm, 0.0)
    }

    @Test
    fun aChangeOfWhatIsShownKeepsTheEditMadeMeanwhile() {
        val p = renamedDuring { hold -> showQuietly { hold(); it.copy(tempoBpm = 97.0) } }
        assertEquals(97.0, p.tempoBpm, 0.0)
    }

    @Test
    fun aChangeInEveryStepKeepsTheEditMadeMeanwhile() {
        val held = java.util.concurrent.atomic.AtomicBoolean()
        val p = renamedDuring { hold -> editEverywhere { if (held.compareAndSet(false, true)) hold(); it.copy(tempoBpm = 97.0) } }
        assertEquals(97.0, p.tempoBpm, 0.0)
    }
}
