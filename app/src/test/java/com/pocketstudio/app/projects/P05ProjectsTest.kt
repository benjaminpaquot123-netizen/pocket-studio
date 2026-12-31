package com.pocketstudio.app.projects

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.onboarding.launchUi
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

/** Lot P-05: « Mes projets »: names of its own for each song added, a failed .zip leaves nothing, a copy opens as its song does. */
@RunWith(RobolectricTestRunner::class)
class P05ProjectsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val langBefore = I18n.lang
    private val exports = File(app.cacheDir, "exports")

    @Before fun french() { I18n.lang = Lang.FR; NewProjectName.take(); exports.deleteRecursively() }

    @After fun back() { I18n.lang = langBefore; NewProjectName.take(); exports.deleteRecursively() }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    private fun made(vm: ProjectsViewModel, project: Project, replacing: String? = null): String {
        var id: String? = null
        vm.create(project, replacing) { id = it }
        waitFor("the new song") { id != null }
        return id!!
    }

    private fun nameOf(id: String) = projectCatalog(app).store.load(id)!!.name

    /** C18-parcours-08: the remix, a demo, an example made twice. */
    @Test
    fun eachSongTheAppAddsHasANameOfItsOwn() {
        val vm = ProjectsViewModel(app)
        for (name in listOf("Remix", "Live", "Rétro techno")) {
            assertEquals(listOf(name, "$name 2", "$name 3"), List(3) { nameOf(made(vm, Project(name = name))) })
        }
    }

    /** The song about to go to the trash gives its name back (no « Remix » / « Remix 2 » seesaw). */
    @Test
    fun theSongReplacedGivesItsNameBack() {
        val vm = ProjectsViewModel(app)
        val first = made(vm, Project(name = "Remix"))
        assertEquals("Remix", nameOf(made(vm, Project(name = "Remix"), replacing = first)))
    }

    /** C18-parcours-08: the same .zip imported twice from the screen. */
    @Test
    fun aZipImportedTwiceGivesTwoNames() {
        val there = ProjectCatalog(File(app.cacheDir, "p05-there"), File(app.cacheDir, "p05-trash"))
        val zip = ByteArrayOutputStream().also { there.exportZip(there.create(Project(name = "Nuit")), it) }.toByteArray()
        val vm = ProjectsViewModel(app)
        repeat(2) { n ->
            val uri = Uri.parse("content://p05/nuit-$n.zip")
            shadowOf(app.contentResolver).registerInputStream(uri, ByteArrayInputStream(zip))
            vm.importZip(uri)
            waitFor("import $n") { projectCatalog(app).list().size == n + 1 }
        }
        assertEquals(setOf("Nuit", "Nuit 2"), projectCatalog(app).list().map { it.name }.toSet())
    }

    private fun shown() = projectCatalog(app).list().map { DefaultNames.shown(it.name) }

    /** Copies the song named [name] from the list; the name of the copy as saved. */
    private fun copied(vm: ProjectsViewModel, name: String): String {
        val catalog = projectCatalog(app)
        val before = catalog.list().map { it.id }.toSet()
        vm.duplicate(catalog.list().first { it.name == name })
        waitFor("the copy of $name") { catalog.list().size == before.size + 1 }
        return catalog.list().first { it.id !in before }.name
    }

    /** V1-127: a copy of a copy, from the list. */
    @Test
    fun aCopyOfACopyFromTheListKeepsItsWords() {
        val vm = ProjectsViewModel(app)
        projectCatalog(app).create(Project(name = "Une chanson (version longue de l'été)"))
        val first = copied(vm, "Une chanson (version longue de l'été)")
        assertEquals("Une chanson… (copie)", first)
        assertEquals("Une chanson… (copie 2)", copied(vm, first))
    }

    /** V1-127: « La version d'avant la séance », then its copy. */
    @Test
    fun aCopyOfTheVersionBeforeTheSessionFromTheListSaysBoth() {
        val vm = ProjectsViewModel(app)
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Une chanson (version longue de l'été)"))
        catalog.store.keepOpening(id)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the version of before") { catalog.list().size == 2 }
        val before = catalog.list().first { it.id != id }.name
        assertEquals("Une chanson… (avant la séance)", before)
        assertEquals("Une chanson… (avant la séance) (copie)", copied(vm, before))
    }

    /** V1-127: a name with no parenthesis gets none but the copy's. */
    @Test
    fun aNameWithoutWordsGetsNoStrayParenthesis() {
        val name = "-".repeat(ProjectCatalog.MAX_NAME)
        projectCatalog(app).create(Project(name = name))
        val copy = copied(ProjectsViewModel(app), name)
        assertEquals(copy, 1, copy.count { it == ')' })
        assertTrue(copy, copy.endsWith("… (copie)"))
    }

    /** V1-153: the app in Polish, the second copy. */
    @Test
    fun theSecondCopyFromTheListReadsInPolish() {
        I18n.lang = Lang.PL
        val vm = ProjectsViewModel(app)
        projectCatalog(app).create(Project(name = "Nuit"))
        repeat(2) { copied(vm, "Nuit") }
        assertEquals(setOf("Nuit", "Nuit (kopia)", "Nuit (kopia 2)"), shown().toSet())
    }

    /** C18-parcours-08: the name typed is the one of the song about to go to the trash. */
    @Test
    fun theNameTypedOfTheSongReplacedStaysAsTyped() {
        val vm = ProjectsViewModel(app)
        val first = made(vm, Project(name = "Remix"))
        NewProjectName.ask("Remix")
        assertEquals("Remix", nameOf(made(vm, Project(), replacing = first)))
    }

    private fun gone() = ProjectInfo("p-gone", "Nuit", 0, 120.0, 1, 1, false)

    private fun left() = exports.listFiles().orEmpty().map { it.name }

    /** C18-fichiers-30: the .zip begun is removed when it fails. */
    @Test
    fun aFailedZipLeavesNothingBehind() {
        val vm = ProjectsViewModel(app)
        var said: String? = null
        vm.exportZip("p-gone", "Nuit", failed = { said = it }) {}
        waitFor("the failure") { said != null }
        assertEquals(emptyList<String>(), left())
        assertTrue(said, said!!.contains("projet introuvable"))
    }

    @Test
    fun aFailedRawZipLeavesNothingBehind() {
        val vm = ProjectsViewModel(app)
        vm.exportRaw(gone()) {}
        waitFor("the failure") { vm.state.value.message != null }
        assertEquals(emptyList<String>(), left())
        assertEquals(false, vm.state.value.messageOk)
    }

    @Test
    fun control_aZipThatWorksStays() {
        val vm = ProjectsViewModel(app)
        val id = projectCatalog(app).create(Project(name = "Nuit"))
        var zip: File? = null
        var raw: File? = null
        vm.exportZip(id, "Nuit") { zip = it.file }
        vm.exportRaw(gone().copy(id = id)) { raw = it }
        waitFor("both files") { zip != null && raw != null }
        assertTrue(zip!!.length() > 0 && raw!!.length() > 0)
    }

    /** C18-fichiers-31: a name typed for a new song, cut on an emoji. */
    @Test
    fun aShortenedNameForANewSongNeverShowsABrokenSign() {
        NewProjectName.ask("a".repeat(ProjectCatalog.MAX_NAME - 1) + "\uD83C\uDFB5\uD83C\uDFB5")
        assertEquals("a".repeat(ProjectCatalog.MAX_NAME - 1), NewProjectName.take())
        NewProjectName.ask("a".repeat(ProjectCatalog.MAX_NAME - 2) + "\uD83C\uDFB5")
        assertEquals("a".repeat(ProjectCatalog.MAX_NAME - 2) + "\uD83C\uDFB5", NewProjectName.take())
    }

    /** C18-fichiers-31: the name of a sound kept in the library, cut on an emoji. */
    @Test
    fun aSoundKeptInTheLibraryNeverShowsABrokenSign() {
        for (n in 34..41) {
            val name = "a".repeat(n) + "\uD83C\uDFB5".repeat(6)
            val pcm = Pcm(FloatArray(9_600) { 0.2f }, 2, 48_000)
            val kept = runBlocking { MySoundLibrary.keep(app, pcm, name, "kick") }.name
            assertTrue("$n: $kept", kept.isNotEmpty() && kept.replace("\uD83C\uDFB5", "").none { it.isSurrogate() })
        }
    }

    /** C18-fichiers-02: « La version d'avant la séance » opens in the mode of its song, whichever it is. */
    @Test
    fun theCopyOpensInTheModeOfItsSong() {
        val vm = ProjectsViewModel(app)
        val catalog = projectCatalog(app)
        for (simple in listOf(true, false)) {
            val id = catalog.create(Project(name = "Nuit $simple"))
            catalog.store.keepOpening(id)
            ProjectModes.set(app, id, simple)
            // The last mode used is the other one: a copy without its own record would take it.
            ProjectModes.set(app, "autre", !simple)
            val before = catalog.list().map { it.id }.toSet()
            vm.restoreOpening(catalog.info(id)!!)
            waitFor("the version of before") { vm.state.value.messageAbout?.let { it !in before } == true }
            assertEquals(simple, ProjectModes.of(app, vm.state.value.messageAbout!!))
            vm.duplicate(catalog.info(id)!!)
            val known = catalog.list().map { it.id }.toSet() + vm.state.value.messageAbout!!
            waitFor("the copy") { vm.state.value.messageAbout?.let { it !in known } == true || catalog.list().size == before.size + 2 }
            catalog.list().filter { it.id !in before }.forEach { copy -> waitFor("the mode of ${copy.name}") { ProjectModes.of(app, copy.id) == simple } }
        }
    }

    /** C18-fichiers-26: a full phone is said in French, never in the system's English. */
    @Test
    fun aFullPhoneIsSaidInFrench() {
        val vm = ProjectsViewModel(app)
        val id = projectCatalog(app).create(Project(name = "Nuit"))
        vm.beforeOperationForTest = { if (it != "Liste des morceaux") throw IOException("write failed: ENOSPC (No space left on device)") }
        vm.duplicate(projectCatalog(app).info(id)!!)
        waitFor("the reason") { vm.state.value.message != null }
        assertEquals("Copie du morceau impossible (l'appareil est plein).", vm.state.value.message)
    }

    /** V2-361: the app in English, the home says the project's name in English. */
    @Test
    fun theHomeSaysTheProjectsNameInEnglish() {
        I18n.lang = Lang.EN
        val names = listOf("Nouveau projet", "Mon projet 3").map { launchUi(Project(name = it), null, 0L, simple = true, missionsActive = false).name }
        assertEquals(listOf("New project", "My project 3"), names)
        assertNotEquals("Nouveau projet", names.first())
    }
}
