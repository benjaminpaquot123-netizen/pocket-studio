package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Lot F07, DIALOG-47 (grave): the home's « Continuer » said « Sauvegardé » about the install's first song; another
 * song opened (Pad Live's « Live »), the first one went to the trash as « unused » and « Mes projets » no longer had it.
 * Shown on the home, it is a project like the others: listed, never trashed.
 */
@RunWith(RobolectricTestRunner::class)
class F07KeptStarterTest {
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
    fun theSongTheHomeSaidSavedIsStillInMyProjects() {
        val store = com.pocketstudio.app.rhythm.ProjectOpening.projectStore(app)
        val starter = "starter-" + System.nanoTime()
        store.save(starter, com.pocketstudio.app.rhythm.RhythmViewModel.starterProject().sanitized())
        CurrentProject.rememberStarter(app, starter, store.load(starter)!!)
        CurrentProject.set(app, starter)
        try {
            // The home shows it under « Continuer », « Sauvegardé il y a … ».
            ProjectsViewModel(app).keepStarter(starter)
            // Another song opened (Pad Live's « Live »), then « Mes projets ».
            val live = "live-" + System.nanoTime()
            store.save(live, Project(name = "Live"))
            CurrentProject.set(app, live)
            // Review of the lot: the home shows the new song before the starter's check: the starter stays kept.
            ProjectsViewModel(app).keepStarter(live)
            val vm = ProjectsViewModel(app)
            assertTrue("the first project's clean-up ran", within(15_000) { CurrentProject.pendingStarter(app) == null && !vm.state.value.loading })
            vm.refresh()
            assertTrue(
                "the song the home said saved is listed: ${vm.state.value.projects.map { it.id }}",
                within(5_000) { vm.state.value.projects.any { it.id == starter } },
            )
            assertTrue("never trashed", projectCatalog(app).list().any { it.id == starter })
        } finally {
            CurrentProject.set(app, com.pocketstudio.app.rhythm.RhythmViewModel.PROJECT_ID)
            within(15_000) { CurrentProject.pendingStarter(app) == null }
        }
    }
}
