package com.pocketstudio.app.coquille

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot COQUILLE-3, DIALOG-69: « Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer » et le nom
 * change vraiment. » In the whole app (BARRE-1 made the sheet's button; AppRoot never passed the rename).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Coquille3RenameTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun idle(ms: Long = 300) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun there(tag: String) =
        compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        assertTrue("nothing to touch: $tag", there(tag))
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun aSimpleTracksSettingsRenameTheTrackForReal() {
        h.start(simple = true) { session.edit { acidTechnoSong() } }
        if (there("tab_simple_Morceau")) tap("tab_simple_Morceau")
        val synth = h.vm.project.value.instrumentTracks.first()
        tap("simple_volume_inst:${synth.id}")
        idle()
        tap("simple_track_rename")
        compose.onNodeWithTag("simple_track_name_field").performTextReplacement("Ma mélodie")
        tap("simple_track_rename_ok")
        idle()
        assertEquals("the track's new name", "Ma mélodie", h.vm.project.value.track(synth.id).name)
    }
}
