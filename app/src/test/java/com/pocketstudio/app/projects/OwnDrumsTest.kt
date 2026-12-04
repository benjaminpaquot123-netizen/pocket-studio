package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.guide.GuideStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * LOT-KICK-CORRIGE-2: a song made from the library, a remix or a guide mission keeps its own drums; only « Partir de
 * zéro » gets the new kick (and the room made for it).
 */
@RunWith(RobolectricTestRunner::class)
class OwnDrumsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    @Test
    fun onlyABlankProjectGetsTheNewKick() {
        val catalog = projectCatalog(app)
        val vm = ProjectsViewModel(app)
        val ids = arrayOfNulls<String>(5)
        vm.create(Project(name = "")) { ids[0] = it }
        vm.create(Project(name = "Ma chanson"), emptyMap()) { ids[1] = it }  // library, « Fais-moi un morceau », remix from home
        vm.create(Project(name = "Remix")) { ids[2] = it }
        vm.create(GuideStart.begin(Project(name = ""), GuideStart.FIRST)) { ids[3] = it }
        vm.create(Project(name = "Assistant"), mapOf()) { ids[4] = it }
        waitFor("the projects") { ids.all { it != null } }
        val blank = catalog.store.load(ids[0]!!)!!
        assertTrue("« Partir de zéro » gets the kick", 0 in blank.padVoices)
        ids.drop(1).forEach { id ->
            val p = catalog.store.load(id!!)!!
            assertFalse("${p.name} keeps its own drums", 0 in p.padVoices)
            assertNull("${p.name}: no room made for a kick it has not", p.mixer.musicBus)
            assertEquals(Mixer.NEW_PROJECT_DB, p.mixer.masterDb)
        }
    }
}
