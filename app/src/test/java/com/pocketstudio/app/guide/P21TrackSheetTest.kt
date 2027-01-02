package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.whoPlaysWhere
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.AloneEngineSink
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.songPlaying
import com.pocketstudio.app.synth.trackSoundName
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.TrackLayer
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.guide.GuideChange
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** Lot P-21: a track's sheet, as the app opens it (V2-366, 367, 369, 391, 393, 396, 403, 404; V2-368 and V2-392 proved from it). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class P21TrackSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun song(): Project {
        val style = StarterWizard.style("house")!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    /** The same song, and at its end a part nobody wrote anything in. */
    private fun songWithAnEmptyPart() = song().let { p -> p.copy(scenes = p.allScenes + Scene("Vide"), song = p.song + SongPart(p.allScenes.size)) }

    private val Project.bass get() = instrumentTracks.first { it.name == "Basse" }

    private fun start(project: Project) {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        vm.session.edit { project }
    }

    private fun open(key: String) {
        compose.setContent {
            PocketStudioTheme { TrackSheetRoute(vm, key, close = {}, changeSound = {}, layers = {}, effects = {}, reuse = { _, _ -> }) }
        }
        until("the sheet of $key") { shown("track_sheet_elsewhere") }
    }

    private fun until(what: String, done: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!done()) {
            pass()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private fun pass(times: Int = 1) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun words(tag: String): String {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }
        return compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().flatMap { all(it) }
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }
    }

    private fun countSaid() = Regex("\\d+").find(words("track_sheet_plays"))!!.value.toInt()

    private fun Project.partsHeard(name: String) = whoPlaysWhere(this).count { name in it.second }

    /** V2-366, V2-403: lit in a part where it has no note, the track is not counted there; « Ce qui joue » says the same. */
    @Test
    fun theSheetCountsThePartsWhereTheTrackIsHeard() {
        val p = songWithAnEmptyPart()
        val heard = p.partsHeard("Basse")
        start(p)
        open("inst:${p.bass.id}")
        assertTrue("the empty part's box stays lit", p.song.last().plays(SongPart.inst(p.bass.id)))
        assertEquals("« ${words("track_sheet_plays")} »", heard, countSaid())
        // Muted in the Mix: heard nowhere, in both.
        vm.session.edit { q -> q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i == InstrumentTrack.mixerChannel(p.bass.id)) c.copy(mute = true) else c })) }
        pass(3)
        assertEquals(0, vm.project.value.partsHeard("Basse"))
        assertEquals("« ${words("track_sheet_plays")} »", 0, countSaid())
    }

    /** V2-403: a pad is counted where that pad has a hit, not wherever the drums play. */
    @Test
    fun aPadIsCountedWhereItHasAHit() {
        val p = song().let { p -> p.copy(scenes = p.allScenes.mapIndexed { i, s -> if (i == 0) s else s.copy(drums = s.drums.without(0)) }, drums = p.allScenes[p.scene].drums.let { if (p.scene == 0) it else it.without(0) }) }
        val kicks = p.song.count { part -> part.plays(SongPart.DRUMS) && p.allScenes[part.sceneFor(SongPart.DRUMS)].drums.lanes[0].hits.isNotEmpty() }
        assertTrue(kicks < p.song.size)
        start(p)
        open("pad:0")
        assertEquals("« ${words("track_sheet_plays")} »", kicks, countSaid())
    }

    private fun com.pocketstudio.model.DrumPattern.without(lane: Int) = copy(lanes = lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = emptyMap()) else l })

    /** V2-367: the chain copied from the bottom of the sheet: « Chaîne copiée » is on the screen I am on. */
    @Test
    fun theChainCopiedIsSaidOnTheScreenIAmOn() {
        val p = song()
        start(p)
        val key = "inst:${p.bass.id}"
        open(key)
        compose.onNodeWithTag("track_sheet_elsewhere").performScrollTo()
        compose.waitForIdle()
        val to = p.guideTracks().first { it.key.startsWith("inst:") && it.key != key }.key
        vm.copyChain(key, to)
        pass()
        assertTrue(vm.notice.value, vm.notice.value.orEmpty().startsWith("Chaîne copiée"))
        assertTrue("the message is out of sight", compose.onNodeWithTag("track_sheet_notice").isDisplayed())
    }

    /** V2-369: « Écouter seule » touched, the other buttons of the layer stay where they are. */
    @Test
    fun hearingALayerAloneMovesNoButton() {
        var heard by mutableStateOf<Int?>(null)
        var muted by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme {
                LayersEditor(
                    LayersEditorUi("Basse", "Basse ronde", listOf(TrackLayer(LayerSound(), mute = muted)), heard, playing = false),
                    LayersEditorActions(listen = { heard = it }, setMute = { _, on -> muted = on }),
                )
            }
        }
        compose.waitForIdle()
        val others = listOf("layer_mute_0", "layer_sound_0", "layer_remove_0")
        fun places() = others.associateWith { compose.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot }
        compose.onNodeWithTag("layer_alone_0").performScrollTo()
        val before = places()
        compose.onNodeWithTag("layer_alone_0").performClick()
        compose.waitForIdle()
        assertEquals(0, heard)
        assertEquals(before, places())
        compose.onNodeWithTag("layer_mute_0").performClick()
        compose.waitForIdle()
        assertTrue(muted)
        assertEquals("« Couper » touched", before.minus("layer_mute_0"), places().minus("layer_mute_0"))
    }

    private fun lines(key: String) = vm.project.value.guide.history.filter { it.track == key }

    /** V2-391: a part touched in the sheet is in its history, and « Ramener » puts it back. */
    @Test
    fun aPartChangedInTheSheetIsInItsHistory() {
        val p = song()
        val key = "inst:${p.bass.id}"
        start(p)
        open(key)
        val was = p.song[0].plays(SongPart.inst(p.bass.id))
        tap("track_sheet_part_0")
        assertEquals(!was, vm.project.value.song[0].plays(SongPart.inst(p.bass.id)))
        pass(10)
        val line = lines(key).singleOrNull()
        assertNotNull("nothing kept of the part changed", line)
        assertEquals(GuideChange.PART, line!!.kind)
        until("its line") { shown("track_sheet_line_${line.id}") }
        tap("track_sheet_revert_${line.id}")
        pass(5)
        assertEquals(was, vm.project.value.song[0].plays(SongPart.inst(p.bass.id)))
    }

    /** V2-391: a sound chosen from the sheet is in its history, and « Ramener » gives the one before. */
    @Test
    fun aSoundChosenFromTheSheetIsInItsHistory() {
        val p = song()
        val key = "inst:${p.bass.id}"
        start(p)
        open(key)
        val before = vm.project.value.instrumentTracks.first { it.id == p.bass.id }
        val lead = SoundLibrary.SYNTH.first { it.category == "Leads" }
        vm.selectTrack(p.bass.id)
        vm.applySynthPreset(lead.sound, name = lead.name)
        pass(10)
        val line = lines(key).singleOrNull()
        assertNotNull("nothing kept of the sound chosen: ${lines(key)}", line)
        assertEquals(GuideChange.SOUND, line!!.kind)
        until("its line") { shown("track_sheet_line_${line.id}") }
        tap("track_sheet_revert_${line.id}")
        // The Guide works it out on another thread.
        until("brought back") { lines(key).any { it.reverted } }
        pass(10)
        val now = vm.project.value.instrumentTracks.first { it.id == p.bass.id }
        assertEquals(before.engine to before.synth, now.engine to now.synth)
        assertEquals("the notes stay", before.notes, now.notes)
        assertEquals("bringing back is no sound chosen anew", listOf(true), lines(key).map { it.reverted })
    }

    /** V2-391: a sound undone by the app's own undo leaves no line for it. */
    @Test
    fun aSoundUndoneLeavesNoLine() {
        val p = song()
        val key = "inst:${p.bass.id}"
        start(p)
        open(key)
        val lead = SoundLibrary.SYNTH.first { it.category == "Leads" }
        vm.selectTrack(p.bass.id)
        vm.applySynthPreset(lead.sound, name = lead.name)
        pass(5)
        vm.undo()
        pass(5)
        assertEquals(emptyList<GuideChange>(), lines(key))
    }

    /** V2-393: « → 45 autres » touched: the next parts come. */
    @Test
    fun theOtherPartsComeWhenTouched() {
        val p = song().let { p -> p.copy(song = List(48) { p.song[it % p.song.size] }) }
        start(p)
        open("inst:${p.bass.id}")
        compose.onNodeWithTag("track_sheet_parts_more").performScrollTo()
        val left = words("track_sheet_parts_more")
        assertTrue(compose.onNodeWithTag("track_sheet_part_0").isDisplayed())
        compose.onNodeWithTag("track_sheet_parts_more").performClick()
        compose.waitForIdle()
        assertFalse("the first part is still there", compose.onNodeWithTag("track_sheet_part_0").isDisplayed())
        assertTrue("« ${words("track_sheet_parts_more")} » after « $left »", words("track_sheet_parts_more") != left)
        val height = compose.onNodeWithTag("track_sheet_parts_more").fetchSemanticsNode().size.height / compose.density.density
        assertTrue("$height dp to touch", height >= 48f)
    }

    private fun soundSaid(name: String) = compose.onAllNodes(hasText(name).and(hasAnyAncestor(hasTestTag("track_sheet_sound")))).fetchSemanticsNodes().isNotEmpty()

    /** V2-396: a kept sound has the name I gave it, on the tab and on the sheet; a library sound the library's. */
    @Test
    fun theSoundHasTheSameNameOnTheTabAndOnTheSheet() {
        val p = song()
        start(p)
        val id = p.bass.id
        vm.selectTrack(id)
        val lead = SoundLibrary.SYNTH.first { it.category == "Leads" }
        vm.applySynthPreset(lead.sound, name = lead.name)
        open("inst:$id")
        until("« ${lead.name} »") { soundSaid(lead.name) }
        assertEquals(lead.name, trackSoundName(vm.project.value.instrumentTracks.first { it.id == id }))
        // Four knobs turned, then kept: the tab says the kept sound's name.
        vm.applySynthPreset(listOf(SynthPatch.RESONANCE, SynthPatch.CUTOFF, SynthPatch.A_ATTACK, SynthPatch.A_RELEASE, SynthPatch.A_SUSTAIN).fold(lead.sound) { s, k -> s.with(k, if (s.get(k) < 0.5f) s.get(k) + 0.3f else s.get(k) - 0.3f) })
        vm.saveFavoriteOf(id)
        pass(10)
        val kept = vm.keptSoundName(id)
        assertNotNull("the sound was not kept", kept)
        assertTrue("the sheet says « ${words("track_sheet_sound")} », the tab « $kept »", soundSaid(kept!!))
    }

    /** V2-404: no curve moves the track: the sheet has the gesture that draws one. */
    @Test
    fun withNoCurveTheSheetOffersToDrawOne() {
        val p = song().copy(automation = emptyList())
        start(p)
        open("inst:${p.bass.id}")
        assertTrue("Aucune courbe ne la fait bouger." in words("track_sheet_often"))
        val draw = compose.onNode(hasText("Dessiner la courbe").and(hasAnyAncestor(hasTestTag("track_sheet_often"))))
        draw.performScrollTo()
        draw.performClick()
        pass()
        assertEquals(AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(p.bass.id)), vm.automateTarget.value)
    }

    /** V2-404: a pad's volume has no curve: nothing is promised there. */
    @Test
    fun aPadPromisesNoCurve() {
        val p = song().copy(automation = emptyList())
        start(p)
        open("pad:0")
        assertTrue(Mixer.isPad(Mixer.padChannel(0)))
        assertFalse("Dessiner la courbe" in words("track_sheet_often"))
    }

    /** V2-368: « Garder ce son dans mes favoris », at the bottom of the sheet: a message in sight says it, with its name. */
    @Test
    fun aSoundKeptIsSaidWithItsName() {
        val p = song()
        start(p)
        val lead = SoundLibrary.SYNTH.first { it.category == "Leads" }
        vm.selectTrack(p.bass.id)
        vm.applySynthPreset(lead.sound.with(SynthPatch.RESONANCE, if (lead.sound.get(SynthPatch.RESONANCE) < 0.5f) 0.9f else 0.1f))
        vm.dismissNotice()
        open("inst:${p.bass.id}")
        tap("track_sheet_favorite")
        until("the message") { shown("track_sheet_notice") }
        val name = vm.keptSoundName(p.bass.id)
        assertNotNull("kept under no name", name)
        assertTrue("« ${words("track_sheet_notice")} » without « $name »", name!! in words("track_sheet_notice"))
        assertTrue("the message is out of sight", compose.onNodeWithTag("track_sheet_notice").isDisplayed())
    }

    /** V2-392: the sheet's « Écouter seule » stopped, the song that played goes on. */
    @Test
    fun theSongGoesOnOnceTheSheetsSoundAloneStops() {
        val p = song()
        NativeEngine.sink = AloneEngineSink()
        start(p)
        vm.engineStarted()
        open("inst:${p.bass.id}")
        vm.toggleWholeSong()
        pass(2)
        assertTrue("the song does not play", vm.songPlaying())
        tap("track_sheet_alone")
        pass(2)
        assertNotNull(vm.alone.value)
        tap("track_sheet_alone")
        pass(2)
        val after = vm.songPlaying()
        vm.stop()
        pass(5)
        assertEquals(null, vm.alone.value)
        assertTrue("the song stopped with the sound alone", after)
    }
}
