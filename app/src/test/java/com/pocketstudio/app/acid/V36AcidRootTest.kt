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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36, SONS-21 (grave): the robot's route (Sons, « + », « Ligne acid ») in a song in F or A.
 * Acceptance: « la note de base Acid (acid_root) suit le choix F/A, pas Do ».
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
        h.start(simple = false) { songWithTracks(); setHarmony(Harmony(root, Scale.values().first { it != Scale.Off })) }
        tap("tab_Sons")
        tap("track_add")
        tap("track_add_acid")
        assertTrue("the 303's root in the song's key: « ${text("acid_root")} »", names.matches(text("acid_root").trim()))
    }

    @Test
    fun theAcidRootIsFInASongInF() = rootFollowsTheSongsKey(5, Regex("^(F|Fa)\\d*$"))

    @Test
    fun theAcidRootIsAInASongInA() = rootFollowsTheSongsKey(9, Regex("^(A|La)\\d*$"))
}
