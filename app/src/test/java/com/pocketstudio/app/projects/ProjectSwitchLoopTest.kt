package com.pocketstudio.app.projects

import android.content.res.Configuration
import androidx.lifecycle.Lifecycle
import com.pocketstudio.app.oneMore
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Nightly 20 (« Nightly real use », round 22): after 21 rounds of « Mes projets » › another project, the activity
 * rebuilt on it crashed while its screens were taken down (Compose SlotTable, ArrayIndexOutOfBoundsException in
 * CompositionImpl.dispose). The same rounds here, the whole app as a person drives it: two projects opened in turn
 * 25 times from « Mes projets », each one played a moment. Acceptance (T10-PROJETS, defect 3): « Après 25
 * ouvertures/fermetures de l'appli, elle ne plante jamais. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class ProjectSwitchLoopTest : HumanTester("switchloop") {
    private fun screen() = screenLines().joinToString("\n")

    private fun tap(tag: String) {
        val at = reachTag(tag) ?: error("no $tag on:\n" + screen())
        act("touche ${at.first} ${at.second}")
    }

    /** « Mes projets » from wherever the app is: the studio's ⋮ menu, or Pad Live's ← then the home screen's link. */
    private fun toProjects() {
        if (centerOf("padlive_back") != null) {
            tap("padlive_back")
            val projects = centerOfText("Mes projets", substring = true) ?: error("no « Mes projets »:\n" + screen())
            act("touche ${projects.first} ${projects.second}")
        } else {
            tap(compose.oneMore()); tap("top_projects")
        }
    }

    @Test
    fun twentyFiveProjectSwitchesNeverCrash() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        begin(SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone", "font" to "100", "mode" to "simple")).first)
        amenee("premier-morceau", java.io.File("build/switchloop-journal.txt"))
        val song = rhythm()!!.projectId
        act("retour")
        tap("launch_padlive")
        repeat(3) { act("attends 1") }
        assertNotNull("Pad Live not open:\n" + screen(), centerOf("padlive"))
        val live = rhythm()!!.projectId
        repeat(25) { round ->
            val next = if (round % 2 == 0) song else live
            toProjects()
            tap("project_$next")
            repeat(2) { act("attends 1") }
            assertTrue("round ${round + 1}: ${rhythm()?.projectId} open, not $next", rhythm()?.projectId == next)
            // Played a moment, as the nightly does on each project.
            centerOf("thumb_play")?.let { play ->
                act("touche ${play.first} ${play.second}")
                act("attends 1")
                act("touche ${play.first} ${play.second}")
            }
        }
    }

    private fun tapIf(tag: String) = centerOf(tag)?.let { act("touche ${it.first} ${it.second}") }

    /** The phone turned ([land]) or back: the activity keeps its screens (configChanges), they are told of the new shape. */
    private fun turn(land: Boolean) = onApp { s ->
        RuntimeEnvironment.setQualifiers(if (land) "+land" else "+port")
        s.onActivity { a ->
            val c = Configuration(a.resources.configuration)
            a.onConfigurationChanged(c)
            a.window.decorView.dispatchConfigurationChanged(c)
        }
    }

    /**
     * Lot STABLE (D3), « quitter l'appli ne plante jamais »: the nightly's rounds as EnduranceTest plays them (the CI's
     * crash came at the third switch, in CompositionImpl.dispose): a project opened from « Mes projets », played, its part
     * looped, the Live page's pads, the app in the background and back, turned sideways and back; then the app closed,
     * a crash while its screens are taken down thrown, not hidden.
     */
    @Test
    fun enduranceRoundsThenClosingNeverCrash() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        begin(SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone", "font" to "100", "mode" to "simple")).first)
        amenee("premier-morceau", java.io.File("build/switchloop-journal.txt"))
        val song = rhythm()!!.projectId
        act("retour")
        tap("launch_padlive")
        repeat(2) { act("attends 1") }
        val live = rhythm()!!.projectId
        repeat(4) { round ->
            val next = if (round % 2 == 0) song else live
            toProjects()
            tap("project_$next")
            repeat(2) { act("attends 1") }
            assertTrue("round ${round + 1}: ${rhythm()?.projectId} open, not $next", rhythm()?.projectId == next)
            tapIf("thumb_play") ?: tapIf("top_song")
            act("attends 2")
            if (tapIf("top_loop_part") != null) { act("attends 1"); tapIf("top_loop_part") }
            if (tapIf("tab_Live") != null) {
                act("attends 1")
                screenLines().mapNotNull { Regex("""\blive_pad_\S+""").find(it)?.value }.distinct().take(3).forEach { tapIf(it); act("attends 1") }
                tapIf("tab_Structure")
            }
            onApp { it.moveToState(Lifecycle.State.CREATED) }
            act("attends 2")
            onApp { it.moveToState(Lifecycle.State.RESUMED) }
            turn(land = true)
            act("attends 1")
            turn(land = false)
            act("attends 1")
            tapIf("thumb_play")
        }
        closeApp()
    }
}
