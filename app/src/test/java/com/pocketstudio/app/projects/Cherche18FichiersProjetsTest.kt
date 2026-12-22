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
class Cherche18FichiersProjetsTest {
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

    /** The copy of the version of before opens in the mode of its project, as « Dupliquer » does. */
    @Test
    fun theVersionBeforeTheSessionKeepsTheMode() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Simple"))
        catalog.store.keepOpening(id)
        ProjectModes.set(app, id, true)
        val vm = ProjectsViewModel(app)
        vm.duplicate(catalog.info(id)!!)
        waitFor("the duplicate") { catalog.list().size == 2 && !vm.state.value.busy }
        val dup = catalog.list().single { it.id != id }.id
        assertEquals(true, ProjectModes.of(app, dup))
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { catalog.list().size == 3 && !vm.state.value.busy }
        val copy = catalog.list().single { it.id != id && it.id != dup }.id
        assertEquals(true, ProjectModes.of(app, copy))
    }

    /** « Version d'avant » asked twice: two cards that cannot be told apart. */
    @Test
    fun twoVersionsOfBeforeHaveTwoNames() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Nuit"))
        catalog.store.keepOpening(id)
        val vm = ProjectsViewModel(app)
        repeat(2) { vm.restoreOpening(catalog.info(id)!!) }
        waitFor("the copies") { catalog.list().size == 3 && !vm.state.value.busy }
        val names = catalog.list().map { it.name }
        assertEquals("$names", 3, names.toSet().size)
    }

    /** The same .zip imported beside its project: two cards with the same name. */
    @Test
    fun anImportedProjectNeverTakesANameAlreadyThere() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Nuit"))
        val zip = ByteArrayOutputStream().also { catalog.exportZip(id, it) }.toByteArray()
        val uri = Uri.parse("content://com.example.files/nuit.zip")
        shadowOf(app.contentResolver).registerInputStream(uri, ByteArrayInputStream(zip))
        val vm = ProjectsViewModel(app)
        vm.importZip(uri)
        waitFor("the import") { catalog.list().size == 2 && !vm.state.value.busy }
        assertEquals(2, catalog.list().map { it.name }.toSet().size)
    }

    /** A remix whose separated song is no longer on the phone: its .zip leaves without the song and nothing says it. */
    @Test
    fun aZipWithoutItsSeparatedSongSaysSo() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        val vm = ProjectsViewModel(app)
        var shared = false
        vm.exportZip(catalog.info(id)!!) { shared = true }
        waitFor("the zip") { shared && !vm.state.value.busy }
        assertNotNull("nothing says that the song is not in the .zip", vm.state.value.message)
    }

    /** The other phone: a remix .zip without its song is announced as whole. */
    @Test
    fun aRemixImportedWithoutItsSongSaysSo() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        val zip = ByteArrayOutputStream().also { catalog.exportZip(id, it) }.toByteArray()
        val uri = Uri.parse("content://com.example.files/remix.zip")
        shadowOf(app.contentResolver).registerInputStream(uri, ByteArrayInputStream(zip))
        val vm = ProjectsViewModel(app)
        vm.importZip(uri)
        waitFor("the import") { vm.state.value.message != null && !vm.state.value.busy }
        val said = vm.state.value.message
        assertTrue("said as whole: $said", !vm.state.value.messageOk)
    }
}
