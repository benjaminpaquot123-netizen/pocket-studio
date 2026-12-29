package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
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
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** T18-16, V2-138: « Réutiliser ce motif dans une autre partie », a part chosen: the pattern is in it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816ReuseMotifTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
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
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun bassSheet() {
        h.start { session.edit { song("jump_up") } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        tap("tab_Sons")
        compose.onNodeWithTag("track_$bass").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        tap("track_menu_sheet")
        await("sheet") { shown("track_sheet_title") }
    }

    private val bass get() = h.vm.project.value.instrumentTracks.first { it.name == "Basse" }.id

    /** « Ce motif »: the shown part's, else the first the song plays (the intro's bass is empty). */
    private fun motifOf(p: Project, key: String): Int = p.scene.takeIf { p.cellHasContent(key, it) }
        ?: p.song.first { it.plays(key) && p.cellHasContent(key, it.sceneFor(key)) }.sceneFor(key)

    private fun heardIn(part: Int, key: String, motif: Int) =
        h.vm.project.value.song.filter { it.scene == part }.all { it.plays(key) && it.sceneFor(key) == motif }

    @Test
    fun theMotifIsInThePartChosen() {
        bassSheet()
        val key = SongPart.inst(bass)
        val before = h.vm.project.value
        val motif = motifOf(before, key)
        // A part is offered once, by its scene, wherever the song plays it.
        val (having, lacking) = before.song.partition { it.plays(key) && it.sceneFor(key) == motif }
        val part = lacking.first().scene
        tap("track_sheet_reuse")
        assertTrue("the parts are not offered", shown("track_sheet_reuse_$part"))
        assertFalse("a part that plays it already is offered", having.any { shown("track_sheet_reuse_${it.scene}") })
        val offered = compose.onNodeWithTag("track_sheet_reuse_$part").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        tap("track_sheet_reuse_$part")
        await("the pattern in the part") { heardIn(part, key, motif) }
        val after = h.vm.project.value
        assertEquals("the track is not said by its name", tr("« %1\$s » rejoue dans « %2\$s ».", "Basse", offered), h.vm.done.value)
        assertEquals("another track or part moved", before.song.filter { it.scene != part }, after.song.filter { it.scene != part })
        assertEquals("a pattern was written over", before.allScenes, after.allScenes)
        assertTrue("the song's parts show it", shown("session"))
        // One touch of « Annuler » takes the whole thing back.
        compose.runOnUiThread { h.vm.undo() }
        await("undone") { h.vm.project.value.song == before.song }
    }

    /** The track silent in the part chosen plays there again. */
    @Test
    fun aPartWhereTheTrackIsSilentPlaysIt() {
        bassSheet()
        val key = SongPart.inst(bass)
        val motif = motifOf(h.vm.project.value, key)
        val last = h.vm.project.value.song.indices.last()
        val part = h.vm.project.value.song[last].scene
        compose.runOnUiThread { h.vm.togglePartTrack(last, key) }
        await("silent") { !h.vm.project.value.song[last].plays(key) }
        val before = h.vm.project.value.song
        tap("track_sheet_reuse")
        assertTrue("the parts are not offered", shown("track_sheet_reuse_$part"))
        tap("track_sheet_reuse_$part")
        await("heard there") { heardIn(part, key, motif) }
        compose.runOnUiThread { h.vm.undo() }
        await("undone at once") { h.vm.project.value.song == before }
    }
}
