package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PadLive
import com.pocketstudio.app.report.LogTail
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.IOException

/** CHERCHE-18, zone « fichiers »: creating, copying and rescuing projects, red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersCreationTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val langBefore = I18n.lang

    @Before fun french() { I18n.lang = Lang.FR; NewProjectName.take() }
    @After fun back() { I18n.lang = langBefore; NewProjectName.take() }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    /** A name typed for a song of the assistant, the assistant left, then the first touch of « Live »: its own name. */
    @Test
    fun aNameTypedForAnAbandonedSongIsNotGivenToAnotherProject() {
        // « Nouveau projet », « Nom du morceau » typed, the assistant opened then closed (✕ clears nothing).
        NewProjectName.ask("Pour Marie", NewProjectName.WIZARD_KEEP_MS)
        com.pocketstudio.app.library.SoundLibraryViewModel(app).closeWizard()
        var id: String? = null
        ProjectsViewModel(app).create(PadLive.newProject()) { id = it }
        waitFor("the Live project") { id != null }
        assertEquals(PadLive.newProject().name, projectCatalog(app).info(id!!)!!.name)
    }

    /** A full phone, creating a project: the sentence the app has for it, not Android's. */
    @Test
    fun aFullPhoneIsSaidInPlainWords() {
        val vm = ProjectsViewModel(app)
        vm.beforeOperationForTest = { throw IOException("write failed: ENOSPC (No space left on device)") }
        vm.create(Project(name = "Nuit")) {}
        waitFor("the message") { vm.state.value.message != null }
        val said = vm.state.value.message!!
        assertFalse(said, "ENOSPC" in said || "No space" in said)
    }

    /** The same demo opened twice from the home: two songs one can tell apart in the list. */
    @Test
    fun theSameDemoOpenedTwiceMakesTwoNames() {
        val vm = ProjectsViewModel(app)
        var made = 0
        repeat(2) { vm.create(Project(name = "Démo du soir")) { made++ } }
        waitFor("two projects") { made == 2 }
        val names = projectCatalog(app).list().map { it.name }.filter { it.startsWith("Démo du soir") }
        assertEquals("$names", 2, names.toSet().size)
    }

    /** The project and its copy both damaged, but the version of before the session is whole: it is offered. */
    @Test
    fun anUnreadableProjectStillOffersItsVersionOfBefore() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Nuit"))
        catalog.store.keepOpening(id)
        val dir = catalog.store.folder(id)
        File(dir, ProjectStore.MAIN).writeText("{\"name\":")
        File(dir, ProjectStore.BACKUP).writeText("{\"name\":")
        assertEquals("the older version is whole", "Nuit", catalog.store.loadOpening(id)?.name)
        val info = catalog.info(id)!!
        assertTrue("unreadable", info.unreadable)
        assertTrue("the version of before is not offered", info.hasOpening)
    }

    /** A project name with « » of its own, in the line the app logs: none of it goes in the public issue. */
    @Test
    fun aNameWithQuotesOfItsOwnIsNeverPublic() {
        val sent = LogTail.forPublicIssue("Projet restauré : « Chanson « Zoé » de Marie »")
        assertFalse(sent, "Marie" in sent || "Chanson" in sent)
    }

    /** A .zip export that fails half way leaves nothing taking the room again. */
    @Test
    fun aZipThatFailedLeavesNoHalfFile() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Nuit"))
        File(catalog.store.folder(id), ProjectStore.MAIN).writeText("{\"name\":")
        val vm = ProjectsViewModel(app)
        vm.exportZip(id, "Nuit") {}
        waitFor("the refusal") { vm.state.value.message != null }
        val left = app.filesDir.walk().plus(app.cacheDir.walk()).plus(app.getExternalFilesDir(null)?.walk() ?: emptySequence())
            .filter { it.isFile && it.name.endsWith(".pocketstudio.zip") }.toList()
        assertEquals("said: ${vm.state.value.message}", emptyList<File>(), left)
    }

    /** A copy of a project whose long name has an emoji at the cut: never half an emoji. */
    @Test
    fun aCopyNameIsNeverCutThroughAnEmoji() {
        val catalog = projectCatalog(app)
        for (n in 10..ProjectCatalog.MAX_NAME) {
            val name = catalog.copyName("a".repeat(n - 1) + "\uD83C\uDFB9".repeat(10))
            val halves = name.indices.filter { i ->
                name[i].isHighSurrogate() && !(i + 1 < name.length && name[i + 1].isLowSurrogate())
            }
            assertTrue("half an emoji in the name (${name.length} letters)", halves.isEmpty())
        }
    }
}
