package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * T10-PROJETS, defect 1 (Coquille2SeatTest p5, CI 46648384687: « Chargement de la liste… » for 2 minutes, « aucun fil
 * de l'appli au travail »). Opening another project clears the screens' models (`viewModelStore.clear()`) before the
 * activity is rebuilt; a screen still drawn on a cleared model asks it for the list, and its only worker had ended with
 * the model: nothing ever read the list. Acceptance: « Un projet Live qu'on vient de fermer est tout de suite dans Mes
 * projets et se rouvre sur Pad Live. » Here: the list asked of a model already cleared still comes.
 */
@RunWith(RobolectricTestRunner::class)
class ProjectsClearedModelTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun theListAskedOfAClearedModelStillLoads() {
        projectCatalog(app).create(Project(name = "Gardé"))
        val store = ViewModelStore()
        val vm = ViewModelProvider(store, ViewModelProvider.AndroidViewModelFactory.getInstance(app))[ProjectsViewModel::class.java]
        store.clear()
        vm.refresh()
        val until = System.currentTimeMillis() + 10_000
        while (vm.state.value.loading || vm.state.value.projects.isEmpty()) {
            assertTrue("the list asked of a cleared model never loaded", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        assertTrue(vm.state.value.projects.any { it.name == "Gardé" })
    }
}
