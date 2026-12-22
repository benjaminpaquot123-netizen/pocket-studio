package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the favourites in the sound picker of a layer. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Cherche18RythmeCouchesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)


    @After
    fun back() {
        h.finish()
    }

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun startOn(p: Project = jumpUp()) {
        h.start { session.edit { p } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    private fun bass() = h.vm.project.value.instrumentTracks.first { it.name == "Basse" }.id

    /** Sons › the bass held › « Fiche de la piste ». */
    private fun openBassSheet() {
        tap("tab_Sons")
        val bass = bass()
        compose.onNodeWithTag("track_$bass").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        tap("track_menu_sheet")
        await("sheet") { shown("track_sheet_title") }
        compose.onNodeWithTag("track_sheet_title").assertTextContains("Basse", substring = true)
    }

    /** « Air » › « Favoris » › ✕ on the only kept sound: it goes, or there is no ✕. */
    @Test
    fun theCrossOfAFavouriteInTheLayerPickerRemovesIt() {
        startOn()
        while (h.vm.favorites.value.synth.isNotEmpty()) h.vm.deleteSynthFavorite(0)
        h.vm.saveSynthFavorite("Mien")
        h.vm.dismissNotice()
        openBassSheet()
        tap("track_sheet_layers")
        await("editor") { shown("layers_editor") }
        tap("layers_add_air")
        var up = 0
        while (!shown("layer_synth_sounds_shelf_mine") && shown("layer_synth_sounds_back") && up++ < 4) tap("layer_synth_sounds_back")
        tap("layer_synth_sounds_shelf_mine")
        assertTrue("the kept sound is there", shown("layer_synth_sounds_fav_0"))
        val cross = "layer_synth_sounds_sound_remove_0"
        if (!shown(cross)) return
        tap(cross)
        assertEquals("the ✕ did nothing", 0, h.vm.favorites.value.synth.size)
    }
}
