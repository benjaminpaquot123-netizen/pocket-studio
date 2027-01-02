package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * LOT-KICK-CORRIGE-4: a blank song saved before the new kick (no kick voice, no music bus) is still a blank one nobody
 * touched: deleting it throws it away, as a blank made today, instead of filling the trash.
 */
@RunWith(RobolectricTestRunner::class)
class OldBlankProjectTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            shadowOf(Looper.getMainLooper()).idle()
            check(System.currentTimeMillis() < until) { "timed out waiting for $what" }
            Thread.sleep(10)
        }
    }

    private fun oldBlank(name: String) = Project(name = name).let { it.copy(mixer = it.mixer.copy(masterDb = Mixer.NEW_PROJECT_DB)) }

    @Test
    fun anEmptySongSavedBeforeTheUpdateIsThrownAwayNotTrashed() {
        val catalog = projectCatalog(app)
        // As the app made it before the new kick: the master leveled, nothing else.
        val id = catalog.create(oldBlank("Mon projet 1"))
        val vm = ProjectsViewModel(app)
        var untouched: Boolean? = null
        vm.checkUntouched(id) { untouched = it }
        waitFor("the check") { untouched != null }
        assertEquals(true, untouched)
        vm.delete(catalog.info(id)!!)
        waitFor("the deletion") { catalog.list().isEmpty() && !vm.state.value.busy }
        assertTrue("thrown away, not in the trash", catalog.trashed().isEmpty())
    }

    /** FIX-L34: « Un ancien projet vide que j'ai renommé n'est pas remplacé ni effacé. » */
    @Test
    fun anOldBlankSongTheUserRenamedIsKept() {
        val catalog = projectCatalog(app)
        val id = catalog.create(oldBlank("Ma ballade"))
        val vm = ProjectsViewModel(app)
        var untouched: Boolean? = null
        vm.checkUntouched(id) { untouched = it }
        waitFor("the check") { untouched != null }
        assertEquals("a name typed by the user is an edit", false, untouched)
        vm.delete(catalog.info(id)!!)
        waitFor("the deletion") { catalog.list().isEmpty() && !vm.state.value.busy }
        assertEquals("deleted to the trash, where it can come back", 1, catalog.trashed().size)
    }

    @Test
    fun anOldSongSomeoneChangedIsNotThrownAway() {
        val catalog = projectCatalog(app)
        val old = oldBlank("Mon projet 2")
        val beat = old.copy(tempoBpm = old.tempoBpm + 7)
        val id = catalog.create(beat)
        val vm = ProjectsViewModel(app)
        var untouched: Boolean? = null
        vm.checkUntouched(id) { untouched = it }
        waitFor("the check") { untouched != null }
        assertEquals(false, untouched)
    }
}
