package com.pocketstudio.app.acid

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36, SONS-21 (grave): the robot's route (Sons, « + », « Ligne acid ») in a song in F or A.
 * Acceptance: « la note de base Acid (acid_root) suit le choix F/A, pas Do ».
 * PAD-HARMONIE-V38, HARMONIE-303 (replaces SONS-21 on a written line): « Quand je change l'harmonie, une 303
 * qui a déjà des notes garde sa base, ses notes, sa longueur et son départ. Une 303 encore vide suit la tonique. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class V36AcidRootTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        compose.waitForIdle()
    }

    private fun text(tag: String): String = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.config
        ?.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }

    private fun rootFollowsTheSongsKey(root: Int, names: Regex) {
        // An empty 303 (its line removed in every part) follows the song's key.
        h.start(simple = false) { songWithTracks(); removeAcidLine(); setHarmony(Harmony(root, Scale.values().first { it != Scale.Off })) }
        tap("tab_Sons")
        tap("track_add")
        tap("track_add_acid")
        assertTrue("the 303's root in the song's key: « ${text("acid_root")} »", names.matches(text("acid_root").trim()))
    }

    @Test
    fun theAcidRootIsFInASongInF() = rootFollowsTheSongsKey(5, Regex("^(F|Fa)\\d*$"))

    @Test
    fun theAcidRootIsAInASongInA() = rootFollowsTheSongsKey(9, Regex("^(A|La)\\d*$"))

    @Test
    fun aWrittenAcidLineKeepsItsRootNotesLengthAndStartWhenTheKeyChanges() {
        h.start(simple = false) { songWithTracks() }
        val before = h.vm.project.value
        assertTrue("the song's 303 has notes", before.acid.steps.any { it.gate })
        compose.runOnIdle { h.vm.setHarmony(Harmony((before.acid.root + 5) % 12, Scale.values().first { it != Scale.Off })) }
        compose.waitForIdle()
        val after = h.vm.project.value
        assertEquals("the written 303 is left as I wrote it", before.acid, after.acid)
        assertEquals("in every part", before.scenes.map { it.acid }, after.scenes.map { it.acid })
    }
}
