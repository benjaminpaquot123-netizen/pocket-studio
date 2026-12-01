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
}
