package com.pocketstudio.app.projects

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

/** Lot C18T-24: « Mes projets » says what a .zip lacks, and keeps the way back of a song it cannot read. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t24ProjetsTest {
    @get:Rule val compose = createComposeRule()
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val langBefore = I18n.lang

    @Before fun french() { I18n.lang = Lang.FR; NewProjectName.take() }

    @After fun back() { I18n.lang = langBefore; NewProjectName.take(); StemStore.dirFor(app, "abc123").deleteRecursively() }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    /** A song whose two files are damaged, its version of before the last session whole. */
    private fun damaged(): String {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Nuit"))
        catalog.store.keepOpening(id)
        val dir = catalog.store.folder(id)
        File(dir, ProjectStore.MAIN).writeText("{\"name\":")
        File(dir, ProjectStore.BACKUP).writeText("{\"name\":")
        return id
    }

    /** C18-fichiers-28: the project and its copy both damaged, but the version of before the session is whole: it is offered. */
    @Test
    fun anUnreadableProjectStillOffersItsVersionOfBefore() {
        val id = damaged()
        val catalog = projectCatalog(app)
        assertEquals("the older version is whole", "Nuit", catalog.store.loadOpening(id)?.name)
        val info = catalog.info(id)!!
        assertTrue("unreadable", info.unreadable)
        assertTrue("the version of before is not offered", info.hasOpening)
    }

    private fun menuOf(info: ProjectInfo, asked: MutableList<String> = mutableListOf()) {
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(ProjectsUi(loading = false, projects = listOf(info)), "autre", emptyList(), ProjectsActions(restoreOpening = { asked += it.id }))
            }
        }
        compose.onNodeWithTag("project_menu_${info.id}").performClick()
    }

    @Test
    fun theMenuOfAnUnreadableProjectOffersItsVersionOfBefore() {
        val asked = mutableListOf<String>()
        menuOf(projectCatalog(app).info(damaged())!!, asked)
        compose.onNodeWithTag("project_opening_${projectCatalog(app).list().single().id}").performClick()
        assertEquals(1, asked.size)
    }

    @Test
    fun controlAnUnreadableProjectWithNoVersionOfBeforeOffersNone() {
        val id = damaged()
        File(projectCatalog(app).store.folder(id), ProjectStore.OPENING).delete()
        menuOf(projectCatalog(app).info(id)!!)
        compose.onNodeWithTag("project_raw_$id").assertExists()
        assertEquals(0, compose.onAllNodesWithTag("project_opening_$id").fetchSemanticsNodes().size)
    }

    /** The copy taken bears the song's name, not « Projet illisible ». */
    @Test
    fun theVersionOfBeforeOfAnUnreadableProjectBearsItsName() {
        val id = damaged()
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(projectCatalog(app).info(id)!!)
        waitFor("the copy") { vm.state.value.message != null && !vm.state.value.busy }
        assertEquals("Nuit (avant la séance)", projectCatalog(app).list().single { it.id != id }.name)
        assertTrue(vm.state.value.message!!, "Nuit" in vm.state.value.message!!)
    }

    /** C18-fichiers-05: A remix whose separated song is no longer on the phone: its .zip leaves without the song and nothing says it. */
    @Test
    fun aZipWithoutItsSeparatedSongSaysSo() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        val vm = ProjectsViewModel(app)
        var shared = false
        vm.exportZip(catalog.info(id)!!) { shared = true }
        waitFor("the zip") { shared && !vm.state.value.busy }
        assertTrue("nothing says that the song is not in the .zip: ${vm.state.value.message}", "La chanson du remix n'est pas dans le .zip" in vm.state.value.message.orEmpty())
        assertTrue("said as a success", !vm.state.value.messageOk)
    }

    /** The song is on the phone: nothing to say, here and on the other phone. */
    @Test
    fun controlAZipWithItsSongSaysNothingIsMissing() {
        val dir = StemStore.dirFor(app, "abc123").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        val vm = ProjectsViewModel(app)
        var shared = false
        vm.exportZip(catalog.info(id)!!) { shared = true }
        waitFor("the zip") { shared && !vm.state.value.busy }
        assertNull(vm.state.value.message)
    }

    /** C18-fichiers-06: The other phone: a remix .zip without its song is announced as whole. */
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
        assertTrue("the song is not named: $said", "chanson" in said!!)
        assertTrue("said as whole: $said", !vm.state.value.messageOk)
    }

    /** C18-fichiers-25: A name typed for a song of the assistant, the assistant left, then the first touch of « Live »: its own name. */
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

    /** AIL-33: two copies of before the session are two cards one can tell apart, each still said as what it is. */
    @Test
    fun theSecondCopyOfBeforeTheSessionIsStillSaidAsOne() {
        assertEquals("Nuit" to "Version d'avant la séance", copyReason("Nuit (avant la séance)"))
        assertEquals("Nuit" to "Version d'avant la séance 2", copyReason("Nuit (avant la séance) 2"))
    }
}
