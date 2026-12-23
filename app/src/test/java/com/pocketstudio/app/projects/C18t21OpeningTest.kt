package com.pocketstudio.app.projects

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.PadSamples
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.previousTakeFiles
import com.pocketstudio.model.sampleFiles
import com.pocketstudio.model.versionSampleFiles
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/** CHERCHE-18, zone « fichiers »: defects of « Mes projets », each one red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class C18t21OpeningTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val langBefore = I18n.lang

    @Before fun french() { I18n.lang = Lang.FR }
    @After fun back() { I18n.lang = langBefore }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    private fun voice() = DrumPattern().withSample(0, PadSample("voix.wav", "Voix"))

    /**
     * Session 1 takes a sound off its pad (its first save keeps the version of before); the next opening sets that
     * sound aside; « Revenir à la version d'avant » then makes a copy whose pad names a sound that is not there.
     */
    @Test
    fun theVersionBeforeTheSessionComesBackWithItsSounds() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Avant", drums = voice())) { it.mkdirs(); File(it, "voix.wav").writeBytes(ByteArray(64)) }
        catalog.store.keepOpening(id)
        catalog.store.save(id, Project(name = "Avant"))
        // The next opening, as RhythmViewModel.loadPadSamples does it: the sounds of the project now, the rest set aside.
        val now = catalog.store.load(id)!!
        PadSamples(File(catalog.store.folder(id), "samples"))
            .loadAll(now.sampleFiles, cleanUp = true, keep = now.previousTakeFiles + now.versionSampleFiles)
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { vm.state.value.message != null }
        val copy = catalog.list().single { it.id != id }.id
        assertEquals(setOf("voix.wav"), catalog.store.load(copy)!!.sampleFiles)
        assertTrue("the copy has its sound (said: ${vm.state.value.message})", File(catalog.store.folder(copy), "samples/voix.wav").isFile)
    }

}
