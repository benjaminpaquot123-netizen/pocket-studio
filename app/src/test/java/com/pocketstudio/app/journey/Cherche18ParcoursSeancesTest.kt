package com.pocketstudio.app.journey

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneShare
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectJson
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sampleFiles
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File

/** CHERCHE-18, zone « parcours »: a song left and taken up again, session after session. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18ParcoursSeancesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val j = Journey(compose)

    @Before fun fresh() { NewProjectName.take(); ShadowToast.reset() }

    @After
    fun back() { StemStore.dirFor(h.app, SET).deleteRecursively(); NewProjectName.take(); h.finish() }

    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher("any text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }

    /** The song opened again, only looked at (its pages, no change), then the app left: its version before the last session is still there. */
    @Test
    fun aSongOnlyLookedAtKeepsItsVersionBeforeTheLastSession() {
        h.start()
        val store = projectCatalog(h.app).store
        runBlocking { h.vm.flushNow() }
        val id = h.vm.projectId
        val saved = store.load(id)!!
        File(store.folder(id), ProjectStore.OPENING).writeText(ProjectJson.encode(saved.copy(name = "Avant la bêtise")))
        // The app opened again on it (a session of its own), another part touched to look at it, the app left.
        val again = com.pocketstudio.app.rhythm.RhythmViewModel(h.app)
        assertEquals(id, again.projectId)
        val other = again.project.value.allScenes.indices.first { it != again.project.value.scene }
        again.selectScene(other)
        runBlocking { again.flushNow() }
        val now = store.load(id)!!
        assertTrue("nothing but the part shown moved", saved == now.switchScene(saved.scene))
        assertEquals("nothing was changed in the song", "Avant la bêtise", store.loadOpening(id)?.name)
    }

    /** « Partager › Sauvegarder le morceau en .zip » of a song whose sound is gone from the phone: said, where it is asked. */
    @Test
    fun aZipMadeFromShareSaysTheSoundItLacks() {
        h.start { session.edit { p -> p.copy(name = "Nuit", drums = p.drums.withSample(0, PadSample("perdu.wav", "perdu"))) } }
        runBlocking { h.vm.flushNow() }
        assertTrue("perdu.wav" in projectCatalog(h.app).store.load(h.vm.projectId)!!.sampleFiles)
        j.tap("tab_Mix")
        j.tap(compose.oneShare())
        j.await("share_sheet")
        compose.onNodeWithTag("share_project", useUnmergedTree = true).performScrollTo()
        j.tap("share_project")
        j.idle(2500)
        val seen = texts() + listOfNotNull(ShadowToast.getTextOfLatestToast())
        val said = androidx.lifecycle.ViewModelProvider(compose.activity)[com.pocketstudio.app.projects.ProjectsViewModel::class.java].state.value.message
        println("C18 said $said ; zips ${File(h.app.cacheDir, "exports").list()?.toList()}")
        println("C18 zip ${seen.takeLast(25).joinToString(" | ") { it.take(70) }}")
        assertTrue("the .zip leaves without a sound, and it is said: $seen", seen.any { "part sans" in it || "ne sont plus sur" in it })
    }

    /** A song's Remix replaced in the last session: the first song cannot be thrown away under « Copie d'avant la dernière séance ». */
    @Test
    fun theRemixOfTheVersionBeforeIsNotThrownAway() {
        h.start()
        val catalog = projectCatalog(h.app)
        val dir = StemStore.dirFor(h.app, SET).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val set = StemStore.commit(dir, "Ma chanson", 180.0, SongInfo(bpm = 98.0, firstBeat = 0.1, root = 9, minor = true))
        val base = Project(name = "Nuit")
        val id = catalog.create(base.copy(remix = base.remix.copy(setId = SET)))
        catalog.store.keepOpening(id)
        catalog.store.save(id, base)
        assertEquals("the version before plays it", SET, catalog.store.loadOpening(id)!!.remix.setId)
        val deleted = StemStore.delete(h.app, set)
        assertTrue("« ${set.name} » thrown away, though « Copie d'avant la dernière séance » still offers the version that plays it", !deleted && dir.isDirectory)
    }

    private companion object { const val SET = "c18seances0000000000abcd" }
}
