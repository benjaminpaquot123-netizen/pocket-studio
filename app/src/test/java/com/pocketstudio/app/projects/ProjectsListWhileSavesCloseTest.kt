package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * P4b (CI 46707717312, tablet: « aucun autre projet visible dans « Mes projets » » after 20 s of « Chargement de la
 * liste… »): the list's first read waited for the last saves of the screen that closed and for the takes being
 * written (up to 2 × 10 s) before anything was listed. Coming back to « Mes projets », the other projects are there
 * at once; only the clean-up of the unused first project waits for those saves.
 */
@RunWith(RobolectricTestRunner::class)
class ProjectsListWhileSavesCloseTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun within(ms: Long, condition: () -> Boolean): Boolean {
        val until = System.currentTimeMillis() + ms
        while (!condition()) {
            if (System.currentTimeMillis() >= until) return false
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        return true
    }

    @Test
    fun theOtherProjectsAreListedWhileTheLastSaveOfTheClosedScreenRuns() {
        val catalog = projectCatalog(app)
        val other = catalog.create(Project(name = "Autre projet"))
        val saving = kotlinx.coroutines.CompletableDeferred<Unit>()
        com.pocketstudio.app.rhythm.ClosingSaves.launch(timeoutMs = 30_000) { saving.await() }
        try {
            val vm = ProjectsViewModel(app)
            vm.refresh()
            // Well under the 10 s the clean-up may wait: the list does not wait for it (a list shown carries no wait,
            // Lot6UiProjectsLoadingTest).
            assertTrue(
                "the list is shown while the closing save runs: ${vm.state.value}",
                within(3_000) { vm.state.value.projects.any { it.id == other } },
            )
        } finally {
            saving.complete(Unit)
        }
        assertTrue(within(5_000) { kotlinx.coroutines.runBlocking { com.pocketstudio.app.rhythm.ClosingSaves.awaitIdle(1) } })
        assertFalse(catalog.list().none { it.id == other })
    }

    /**
     * Tablet, 10 rounds, round 7 (8 s, the same « aucun autre projet visible »): the list was read when the model was
     * made, the first project's clean-up waiting for the closing save, and the list asked after a project was written
     * waited behind it. Asked, the list is read again at once.
     */
    @Test
    fun aProjectWrittenAfterTheListOpenedIsListedWhileTheFirstProjectWaits() {
        val store = com.pocketstudio.app.rhythm.ProjectOpening.projectStore(app)
        val starter = "starter-" + System.nanoTime()
        store.save(starter, com.pocketstudio.app.rhythm.RhythmViewModel.starterProject().sanitized())
        CurrentProject.rememberStarter(app, starter, store.load(starter)!!)
        val open = "open-" + System.nanoTime()
        store.save(open, Project(name = "Ouvert"))
        CurrentProject.set(app, open)
        val saving = kotlinx.coroutines.CompletableDeferred<Unit>()
        com.pocketstudio.app.rhythm.ClosingSaves.launch(timeoutMs = 30_000) { saving.await() }
        try {
            val vm = ProjectsViewModel(app)
            // Its first look at the projects done (the open one listed) before the next one is written.
            assertTrue("first list: ${vm.state.value}", within(3_000) { vm.state.value.projects.any { it.id == open } })
            val later = projectCatalog(app).create(Project(name = "Écrit après"))
            vm.refresh()
            assertTrue(
                "the project written after is listed while the first project waits: ${vm.state.value}",
                within(3_000) { vm.state.value.projects.any { it.id == later } },
            )
            assertFalse("the first project, which may still go, is not listed", vm.state.value.projects.any { it.id == starter })
        } finally {
            saving.complete(Unit)
            CurrentProject.set(app, com.pocketstudio.app.rhythm.RhythmViewModel.PROJECT_ID)
            // Its clean-up ended before the next test (the first project then forgotten, the saves idle).
            within(15_000) { CurrentProject.pendingStarter(app) == null }
        }
    }

    /** ProjectSwitchLoopTest, round 13: a screen drawn on a model cleared at once never asks it; the list is there all the same. */
    @Test
    fun theListIsShownWithoutTheScreenAsking() {
        val other = projectCatalog(app).create(Project(name = "Autre projet"))
        val vm = ProjectsViewModel(app)
        assertTrue("listed with no refresh asked: ${vm.state.value}", within(3_000) { vm.state.value.projects.any { it.id == other } })
    }
}
