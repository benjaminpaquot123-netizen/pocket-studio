package com.pocketstudio.app.projects

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ShareSong
import com.pocketstudio.app.rhythm.PadSamples
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.Demos
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.sampleFiles
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * CHERCHE-18, zone « parcours »: « Mes projets » asked for real (its ViewModel). Red on the frozen code: each test
 * states what the user should see; see docs/audits/ultra/cherche-18/parcours.md.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18ParcoursMesProjetsTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val catalog by lazy { projectCatalog(app) }

    @Before fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
        NewProjectName.take()
        com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.FR
    }

    @After fun clean() { File(app.filesDir, "projects").deleteRecursively() }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    private fun create(vm: ProjectsViewModel, p: Project): String {
        var id: String? = null
        vm.create(p) { id = it }
        waitFor("the project") { id != null }
        return id!!
    }

    /** Pad 0 plays a.wav; the last session put b.wav instead; the song opened since (the sweep of its folder). */
    private fun songWhoseSoundWasReplacedLastSession(): String {
        fun with(file: String) = Project(name = "Nuit").let { it.copy(drums = it.drums.withSample(0, PadSample(file, file))) }
        val id = catalog.create(with("a.wav")) { dir -> dir.mkdirs(); File(dir, "a.wav").writeText("the voice") }
        val samples = File(catalog.store.folder(id), "samples")
        catalog.store.keepOpening(id)
        File(samples, "b.wav").writeText("another")
        catalog.store.save(id, with("b.wav"))
        assertTrue("the version before the session plays a.wav", "a.wav" in catalog.store.loadOpening(id)!!.sampleFiles)
        PadSamples(samples).loadAll(emptySet(), cleanUp = true, keep = setOf("b.wav"))
        return id
    }

    @Test fun theCopyFromBeforeTheSessionHasItsSounds() {
        val id = songWhoseSoundWasReplacedLastSession()
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { vm.state.value.message != null }
        val copy = catalog.list().single { it.id != id }
        val there = File(catalog.store.folder(copy.id), "samples/a.wav").isFile
        assertTrue("« ${vm.state.value.message} » but its sound a.wav is not in the copy", there || !vm.state.value.messageOk)
    }

    @Test fun theCopyFromBeforeTheSessionOpensInTheSongsMode() {
        val id = catalog.create(Project(name = "Nuit"))
        ProjectModes.set(app, id, simple = false)
        catalog.store.keepOpening(id)
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { vm.state.value.message != null }
        assertEquals("Pro, as the song it comes from", false, ProjectModes.of(app, catalog.list().single { it.id != id }.id))
    }

    @Test fun twoRemixesHaveTwoNames() {
        val vm = ProjectsViewModel(app)
        repeat(2) { create(vm, Project(name = "Remix")) }
        assertEquals("${catalog.list().map { it.name }}", 2, catalog.list().map { it.name }.toSet().size)
    }

    @Test fun theSameDemoOpenedTwiceHasTwoNames() {
        val vm = ProjectsViewModel(app)
        repeat(2) { create(vm, Demos.ALL.first().third()) }
        assertEquals("${catalog.list().map { it.name }}", 2, catalog.list().map { it.name }.toSet().size)
    }

    /** « Partager »: a name the app gave is asked for a real one; the second song of a style is one too. */
    @Test fun theSecondSongOfAStyleIsAskedForARealNameToo() {
        val style = StarterWizard.STYLES.first { it.id == "trap" }.name
        assertTrue(ShareSong.isDefaultName(style))
        catalog.create(Project(name = catalog.freeName(style)))
        val second = catalog.freeName(style)
        assertTrue("« $second » was not chosen by the user", ShareSong.isDefaultName(second))
    }

    @Test fun aRemixIsAskedForARealName() {
        assertTrue("« Remix » was not chosen by the user", ShareSong.isDefaultName("Remix"))
    }

    /** « Dupliquer » a song whose name the app gave: « Trap (copie) ». */
    @Test fun theImportedZipMessageNamesASongOfTheListAlone() {
        val a = catalog.create(Project(name = "Nuit"))
        val zip = ByteArrayOutputStream().also { catalog.exportZip(a, it) }.toByteArray()
        val uri = Uri.parse("content://c18/nuit.zip")
        shadowOf(app.contentResolver).registerInputStream(uri, ByteArrayInputStream(zip))
        val vm = ProjectsViewModel(app)
        vm.importZip(uri)
        waitFor("the import") { vm.state.value.message != null }
        assertEquals("« ${vm.state.value.message} »: which one? ${catalog.list().map { it.name }}", 1, catalog.list().count { it.name == "Nuit" })
    }
}
