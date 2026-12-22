package com.pocketstudio.app.journey

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.projects.projectCatalog
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/**
 * CHERCHE-18, zone « parcours »: a song asked for on a full phone. Its making fails as a full disk makes it fail (an
 * IOException while the project is written); red when nothing on the screen says so.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18ParcoursStockagePleinTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val j = Journey(compose)
    @Volatile private var refused = 0

    @Before fun fresh() { NewProjectName.take(); ShadowToast.reset() }

    @After
    fun back() { NewProjectName.take(); h.finish() }

    /** From now on the phone is full: every project made fails. */
    private fun fullPhone() {
        ViewModelProvider(compose.activity)[ProjectsViewModel::class.java].beforeOperationForTest = { what ->
            if (what != "Liste des projets") { refused++; throw java.io.IOException("write failed: ENOSPC (No space left on device)") }
        }
    }

    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher("any text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }

    /** What the user reads once the making was refused: the screen's texts and the last toast. */
    private fun assertSaid(where: String) {
        val end = System.currentTimeMillis() + 15_000
        while (refused == 0) { check(System.currentTimeMillis() < end) { "$where: no project was asked for" }; j.idle(50) }
        j.idle(1500)
        val seen = texts() + listOfNotNull(ShadowToast.getTextOfLatestToast())
        println("C18 $where refused=$refused launch=${j.exists("launch")} new=${j.exists("new_project")} projects=${j.exists("projects")} padlive=${j.exists("padlive")} : ${seen.take(45).joinToString(" | ") { it.take(40) }}")
        assertTrue("$where: the screen says the song could not be made; it says ${seen.map { it.take(60) }}",
            seen.any { t -> listOf("impossible", "téléphone plein", "Libère", "ENOSPC", "No space left").any { it in t } })
    }

    private fun modeKnown() = h.app.getSharedPreferences("project_modes", 0).edit().putBoolean("last", true).commit()

    @Test
    fun anEmptySongRefusedIsSaid() {
        h.start(launchChoice = true); modeKnown()
        j.await("launch", 30_000)
        j.tap("launch_new")
        j.await("start_empty")
        fullPhone()
        j.tap("start_empty")
        assertSaid("empty")
    }

    @Test
    fun aDemoRefusedIsSaid() {
        h.start(launchChoice = true); modeKnown()
        j.await("launch", 30_000)
        j.tap("launch_new")
        j.await("start_others"); j.tap("start_others"); j.await("starter_demo_0")
        fullPhone()
        j.tap("starter_demo_0")
        assertSaid("demo")
    }

    @Test
    fun padLiveRefusedIsSaid() {
        h.start(launchChoice = true); modeKnown()
        j.await("launch_padlive", 30_000)
        fullPhone()
        j.tap("launch_padlive")
        assertSaid("padlive")
    }

    @Test
    fun padLiveRefusedWithNoProjectIsSaid() {
        h.start(launchChoice = true, noProject = true) {}; modeKnown()
        j.await("launch_padlive", 30_000)
        fullPhone()
        j.tap("launch_padlive")
        assertSaid("padlive, no project")
    }

    @Test
    fun theFirstSongRefusedIsSaid() {
        h.start(firstLaunch = true, noProject = true) {}
        j.awaitGone("intro", 60_000)
        j.await("welcome", 30_000)
        fullPhone()
        j.tap("welcome_demo")
        if (j.awaitAny("mode_card_simple", "tab_Rythme", "top_projects", "top_home") == "mode_card_simple") j.tap("mode_card_simple")
        assertSaid("welcome demo")
    }

    /** A song already separated on the phone (its files are empty: nothing is played here). */
    @Test
    fun aRemixFromHomeRefusedIsSaid() {
        val dir = com.pocketstudio.app.remix.StemStore.dirFor(h.app, "c18-plein").apply { mkdirs() }
        try {
            listOf("drums", "bass", "other", "vocals").forEach { java.io.File(dir, "$it.wav").writeBytes(ByteArray(44)) }
            com.pocketstudio.app.remix.StemStore.commit(dir, "Ma chanson", 180.0, com.pocketstudio.app.remix.SongInfo(bpm = 98.0, firstBeat = 0.1, root = 9, minor = true))
            h.start(launchChoice = true); modeKnown()
            j.await("launch_remix", 30_000)
            j.tap("launch_remix")
            j.tap("use_c18-plein")
            j.await("remix_dest_new")
            fullPhone()
            j.tap("remix_dest_new")
            assertSaid("remix")
        } finally { dir.deleteRecursively() }
    }

    /** Pad Live « has its own song »: when that song could not be made, Pad Live must not open on the user's song. */
    @Test
    fun padLiveRefusedNeverOpensOnMySong() {
        h.start(launchChoice = true); modeKnown()
        val mine = h.vm.projectId
        j.await("launch_padlive", 30_000)
        fullPhone()
        j.tap("launch_padlive")
        val end = System.currentTimeMillis() + 15_000
        while (refused == 0) { check(System.currentTimeMillis() < end); j.idle(50) }
        j.idle(1500)
        println("C18 toast=${ShadowToast.getTextOfLatestToast()} project=${h.vm.projectId} mine=$mine home=${h.vm.project.value.padLive.home}")
        assertTrue("Pad Live is open on « ${h.vm.project.value.name} », while it said: ${ShadowToast.getTextOfLatestToast()}",
            !j.exists("padlive") || h.vm.projectId != mine)
    }
}
