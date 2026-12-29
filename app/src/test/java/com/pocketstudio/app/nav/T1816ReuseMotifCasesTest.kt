package com.pocketstudio.app.nav

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.guide.TrackSheetRoute
import com.pocketstudio.app.guide.reuseMotif
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** T18-16, V2-138: « Réutiliser ce motif » on a pad's sheet, on a take's, and in a part the song plays twice. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816ReuseMotifCasesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var vm: RhythmViewModel

    private fun song(): Project {
        val style = StarterWizard.style("house")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    /** The track's sheet, as the app opens it; « Réutiliser » does what the app does. */
    private fun sheet(project: Project, key: String) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        vm.session.edit { project }
        compose.setContent {
            PocketStudioTheme {
                TrackSheetRoute(vm, key, close = {}, changeSound = {}, layers = {}, effects = {},
                    reuse = { from, to -> GuideTrack.partKey(key)?.let { vm.reuseMotif(it, from, to) } })
            }
        }
        compose.waitForIdle()
        val end = System.currentTimeMillis() + 60_000
        while (!shown("track_sheet_elsewhere")) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "the sheet of $key: not in time" }
            Thread.sleep(5)
        }
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun DrumPattern.kicks() = lanes[0].hits.keys.any { it < steps }

    /** The part shown has hats and no kick: « ce motif », on the kick's sheet, is one the kick plays in. */
    @Test
    fun aPadsPatternIsOneThePadPlaysIn() {
        val p = song().let { p ->
            p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = emptyMap()) else if (i == 2) l.copy(hits = mapOf(0 to Hit())) else l }))
        }
        sheet(p, "pad:0")
        tap("track_sheet_reuse")
        val part = p.song.map { it.scene }.first { shown("track_sheet_reuse_$it") }
        tap("track_sheet_reuse_$part")
        val now = vm.project.value
        now.song.filter { it.scene == part }.forEach {
            assertTrue(it.plays(SongPart.DRUMS))
            assertTrue("the kick is not in the part chosen", now.allScenes[it.sceneFor(SongPart.DRUMS)].drums.kicks())
        }
    }

    private fun withTake(clip: AudioClip) = song().let { it.copy(audioTracks = listOf(AudioTrack(1, "Voix", clip = clip))) }

    /** A take laid on the song stays at its place in time: no part can be given its pattern, none is promised. */
    @Test
    fun aTakeOfTheSongPromisesNothing() {
        sheet(withTake(AudioClip("voix.wav", "Voix", seconds = 4.0, start = 64, song = true)), "audio:1")
        assertFalse(shown("track_sheet_reuse"))
    }

    /** A take of one part is heard in the part chosen. */
    @Test
    fun aTakeOfAPartPlaysInThePartChosen() {
        val first = song().song.first().scene
        sheet(withTake(AudioClip("voix.wav", "Voix", seconds = 4.0, scene = first)), "audio:1")
        tap("track_sheet_reuse")
        val part = vm.project.value.song.map { it.scene }.first { shown("track_sheet_reuse_$it") }
        tap("track_sheet_reuse_$part")
        val now = vm.project.value
        now.song.filter { it.scene == part }.forEach { assertTrue(now.audioPlays(1, it)) }
    }

    /** One pass of the part plays the pattern already, from its third bar: only the other pass changes. */
    @Test
    fun aPassThatPlaysItAlreadyIsLeftAsItIs() {
        val p = song()
        val bass = SongPart.inst(p.instrumentTracks.first { it.name == "Basse" }.id)
        val motif = p.song.first { p.cellHasContent(bass, it.scene) }.scene
        val part = p.song.first { it.scene != motif }.scene
        val going = SongPart(part, play = mapOf(bass to motif), from = mapOf(bass to 2))
        sheet(p.copy(song = listOf(SongPart(motif), going, SongPart(part))), bass)
        val before = vm.project.value.song
        tap("track_sheet_reuse")
        tap("track_sheet_reuse_$part")
        val after = vm.project.value.song
        assertEquals("the pass that played it began again", before[1], after[1])
        assertTrue(after[2].plays(bass) && after[2].sceneFor(bass) == motif)
    }

    /** Two parts are called « Drop » and one plays the pattern already: the other is still told apart, by its letter. */
    @Test
    fun aPartOfASharedNameKeepsItsLetter() {
        val p = song()
        val bass = SongPart.inst(p.instrumentTracks.first { it.name == "Basse" }.id)
        val motif = p.song.first { p.cellHasContent(bass, it.scene) }.scene
        val part = p.song.first { it.scene != motif }.scene
        sheet(p.copy(song = listOf(SongPart(motif), SongPart(part))).renameScene(motif, "Drop").renameScene(part, "Drop"), bass)
        tap("track_sheet_reuse")
        val name = compose.onNodeWithTag("track_sheet_reuse_$part").fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        assertEquals(vm.project.value.sceneTitle(part), name)
    }
}
