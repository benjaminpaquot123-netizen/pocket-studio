package com.pocketstudio.app.journey

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneShare
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.sampleFiles
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowToast
import java.io.File

/** Lot C18T-24, touch for touch: a .zip that lacks a sound, a song an older version still plays, a name typed for nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t24ParcoursTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val j = Journey(compose)

    @Before fun fresh() { NewProjectName.take(); ShadowToast.reset() }

    @After
    fun back() { StemStore.dirFor(h.app, SET).deleteRecursively(); NewProjectName.take(); h.finish() }

    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher("any text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }

    /** C18-parcours-05: « Partager › Sauvegarder le morceau en .zip » of a song whose sound is gone from the phone: said, where it is asked. */
    @Test
    fun aZipMadeFromShareSaysTheSoundItLacks() = zipSaysTheSoundItLacks()

    /**
     * REP-ETAGE-1, point 3: the same again. A phone has one app per process, the tests have one per test in the same process:
     * whichever of the two runs second is after a test that shared a file, as in the big suite (FileProvider kept that test's
     * folders, « Le menu de partage n'a pas pu s'ouvrir » took the place of what is checked here).
     */
    @Test
    fun aZipMadeFromShareAfterAnotherTestSharedSaysItToo() = zipSaysTheSoundItLacks()

    private fun zipSaysTheSoundItLacks() {
        h.start { session.edit { p -> p.copy(name = "Nuit", drums = p.drums.withSample(0, PadSample("perdu.wav", "perdu"))) } }
        runBlocking { h.vm.flushNow() }
        assertTrue("perdu.wav" in projectCatalog(h.app).store.load(h.vm.projectId)!!.sampleFiles)
        j.tap("tab_Mix")
        j.tap(compose.oneShare())
        j.await("share_sheet")
        compose.onNodeWithTag("share_project", useUnmergedTree = true).performScrollTo()
        j.tap("share_project")
        // The .zip is written on a background thread: waited for, not timed.
        fun seen() = texts() + listOfNotNull(ShadowToast.getTextOfLatestToast())
        fun said() = seen().any { "part sans" in it || "ne sont plus sur" in it }
        val end = System.currentTimeMillis() + 15_000
        while (!said() && System.currentTimeMillis() < end) j.idle(250)
        assertTrue("the .zip leaves without a sound, and it is said: ${seen()}", said())
    }

    /** C18-parcours-04: A song's Remix replaced in the last session: the first song cannot be thrown away under « Copie d'avant la dernière séance ». */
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
        assertEquals("the version that plays it is named", listOf("Nuit (Copie d'avant la dernière séance)"), StemStore.usersOf(h.app, SET))
        val deleted = StemStore.delete(h.app, set)
        assertTrue("« ${set.name} » thrown away, though « Copie d'avant la dernière séance » still offers the version that plays it", !deleted && dir.isDirectory)
    }

    private fun names() = projectCatalog(h.app).list().map { it.name }

    private fun awaitProjects(count: Int) {
        val end = System.currentTimeMillis() + 15_000
        while (names().size < count) {
            check(System.currentTimeMillis() < end) { "still ${names()}" }
            Thread.sleep(50)
            compose.waitForIdle()
        }
    }

    /** The dialog's focused field blinks its cursor for ever: the clock is moved by hand while it is open. */
    private fun typeName(name: String) {
        j.await("new_project_name")
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("new_project_name").performSemanticsAction(SemanticsActions.OnClick)
        repeat(5) { compose.mainClock.advanceTimeBy(200); ShadowLooper.idleMainLooper() }
        compose.onNodeWithTag("new_project_name_field").performTextReplacement(name)
        compose.onNodeWithTag("new_project_name_ok").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }

    /** C18-fichiers-25: « Nouveau morceau », a name typed, « Fais-moi un morceau », ✕; then the Pad Live card. */
    @Test
    fun aNameTypedForASongNotMadeNeverNamesPadLive() {
        h.start(launchChoice = true)
        h.app.getSharedPreferences("project_modes", 0).edit().putBoolean("last", true).commit()
        val before = names()
        j.await("launch", 30_000)
        j.tap("launch_new")
        typeName("Anniversaire de Lea")
        j.tap("starter_wizard")
        j.await("wizard")
        j.tap("wizard_close")
        j.awaitGone("wizard")
        if (!j.exists("launch")) j.tap(if (j.exists("new_project_back")) "new_project_back" else "projects_back")
        j.tap("launch_padlive")
        awaitProjects(before.size + 1)
        assertEquals("Pad Live's own song", listOf("Live"), names() - before.toSet())
        assertFalse("Anniversaire de Lea" in names())
    }

    private companion object { const val SET = "c18t24seance00000000abcd" }
}
