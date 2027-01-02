package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.remix.WorkshopTestKit
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuideStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot C18T-77: what finished lots (N4, 42, 06, N5) left to do in AppRoot.kt and on the live pads. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class C18t77LeftoversTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val pack get() = File(PackStore.dir(h.app), "c18t77")
    private val stems get() = StemStore.dirFor(h.app, SONG)

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        pack.deleteRecursively()
        stems.deleteRecursively()
        File(h.app.filesDir, "mysounds").deleteRecursively()
    }

    /** A song of UK garage whose Guide has one card left: [card]. */
    private fun startOn(card: String) {
        val style = StarterWizard.style("uk_garage")!!
        val p = StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
        val guide = GuideLibrary.forProject(p).cards.map { it.id }.filter { it != card }
            .fold(p.guide) { g, c -> g.withStatus(c, GuideStatus.DONE, System.currentTimeMillis(), "keep") }
        h.start(simple = true) { session.edit { p.copy(guide = guide, audioTracks = listOf(AudioTrack(0, "Voix"))) } }
        assertTrue("the Guide is ready on $card", shell.reached(60_000) { h.vm.guide.ui.value.next?.id == card })
        shell.idle(600)
    }

    private fun openCard(card: String) {
        if (!shell.has("guide_panel")) shell.tap("guide_bar")
        assertTrue("the card $card", shell.reached(5_000) { shell.has("guide_card_$card") })
    }

    // N4, point 8: the bubble.

    @Test
    fun aTabTouchedRightAwayTakesTheBubbleAway() {
        startOn("arr.yours")
        openCard("arr.yours")
        shell.tap("guide_open_voice")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.tap("tab_simple_Clavier")
        assertTrue("the bubble of the page left stays over the keys", shell.reached(5_000) { !shell.has("guide_spot") })
    }

    // N4, point 8: a sound of the Guide that cannot be placed.

    /** The Guide's pad sheet over the keys, a pack with one kick whose file is missing. */
    private fun padSheetOverTheKeys() {
        startOn("sound.kick")
        pack.mkdirs()
        File(pack, "pack.json").writeText("""{"id":"c18t77","name":"Essai","sounds":[{"file":"a.flac","kind":"kick","name":"Coup"}]}""")
        shell.tap("tab_simple_Clavier")
        shell.idle(600)
        openCard("sound.kick")
        shell.tap("guide_open_other")
        assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") })
        assertTrue("my pack is offered", shell.reached(10_000) { packTile() != null })
    }

    private fun packTile(): String? = (0 until 12).map { "pad_sound_$it" }.firstOrNull { tag ->
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes().any { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Essai" in it.text } }
    }

    private fun said(words: String) = compose.onAllNodes(hasText(words, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aSoundOfTheGuidesSheetThatCannotBeReadIsSaidOverMyPage() {
        padSheetOverTheKeys()
        shell.tap(packTile()!!)
        assertTrue("not a word", shell.reached(10_000) { said("pas pu être lu") })
        assertTrue("I am no longer in the keys", shell.has("mode_keyboard"))
    }

    /** What the app does when the sound cannot be put on the pad (a full phone, an engine that refuses it). */
    private fun refused(words: String) = compose.runOnUiThread {
        RhythmViewModel::class.java.getDeclaredMethod("failedPlacing", String::class.java, Int::class.javaObjectType)
            .apply { isAccessible = true }.invoke(h.vm, words, null)
    }

    /** The sheet closes on the sound chosen: the page's own notice says what went wrong. */
    @Test
    fun aRefusedSoundIsSaidOnThePageOnceTheSheetIsClosed() {
        padSheetOverTheKeys()
        shell.tap("pad_sheet_close")
        assertTrue("the sheet closes", shell.reached(5_000) { !shell.has("pad_sheet") })
        refused("Essai refusé.")
        assertTrue("not a word", shell.reached(5_000) { said("Essai refusé.") })
    }

    /** A layer, or a pad heard alone, leaves the sheet open: said over it, not behind it. */
    @Test
    fun aRefusedSoundIsSaidOverTheOpenSheet() {
        padSheetOverTheKeys()
        refused("Essai refusé.")
        assertTrue("said behind the sheet, or not at all", shell.reached(5_000) { shell.has("pad_refused") && said("Essai refusé.") })
        assertTrue("the sheet is gone", shell.has("pad_sheet"))
        shell.tap("pad_refused_ok")
        assertTrue("the words stay", shell.reached(5_000) { !said("Essai refusé.") })
    }

    // Lot 42 (C18-remix-172): the workshop keeps what the live pad was given.

    /** The bench engine, whose song is twenty flat seconds, heard on the drums only. */
    private class Song(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        override fun stemsLoad(paths: Array<String>): Long = bench.stemsFromPcm(FloatArray(2 * 48_000 * 20) { 0.1f })
    }

    private fun padLive() {
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        compose.runOnIdle { h.vm.clearLive(PAD) }
        assertTrue("the pad is empty", shell.reached(5_000) { h.vm.project.value.live.at(PAD) == null })
    }

    /** One piece of a separated song on the shelf, Pad Live open; its id. */
    private fun pieceAndPadLive(): String {
        NativeEngine.sink = Song()
        stems.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(stems, "$it.wav").writeBytes(ByteArray(44)) }
        StemStore.commit(stems, "Chanson d'essai", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        padLive()
        val shelf = checkNotNull(h.vm.stemBoard.cutShelf())
        compose.runOnIdle { WorkshopTestKit.seed(shelf, SONG, "Chanson d'essai", 1, stem = 0) }
        shell.idle(300)
        return shelf.pieces(SONG).single().id
    }

    private fun theShelfKnowsThePadsSound(id: String) {
        assertTrue("the piece on the pad", shell.reached(20_000) { h.vm.project.value.live.at(PAD) != null })
        val shelf = checkNotNull(h.vm.stemBoard.cutShelf())
        assertTrue("the workshop says the pad", shell.reached(5_000) { shelf.pieces(SONG).single { it.id == id }.uses.any { it.pad == PAD } })
        val piece = shelf.pieces(SONG).single { it.id == id }
        assertEquals("the pad's file", h.vm.project.value.live.at(PAD)!!.file, piece.padFiles[PAD])
        assertEquals("the bounds it was cut at", listOf(piece.start, piece.end), piece.padCuts[PAD])
    }

    @Test
    fun aPieceChosenInPadLiveIsKnownByItsPadsSound() {
        val id = pieceAndPadLive()
        shell.tap("padlive_pad_$PAD")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        if (!shell.has("padlive_pick_piece_put_$id")) shell.tap("padlive_pick_shelf_pieces")
        shell.tap("padlive_pick_piece_put_$id")
        theShelfKnowsThePadsSound(id)
    }

    @Test
    fun aPieceChosenInTheLibraryForALivePadIsKnownByItsPadsSound() {
        val id = pieceAndPadLive()
        shell.tap("padlive_pad_$PAD")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_more")
        assertTrue("the library opens", shell.reached(10_000) { shell.has("library_close") })
        if (!shell.has("library_piece_put_$id")) shell.tap("library_shelf_pieces")
        shell.tap("library_piece_put_$id")
        theShelfKnowsThePadsSound(id)
    }

    // Lot 06 (V1-038, V1-039, V1-212): the sound chooser of a live pad.

    private fun mineUnderSnares() {
        File(h.app.filesDir, "mysounds").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        val pcm = Pcm(FloatArray(48_000) { i -> if (i < 4_800) 0.5f else 0f }, 2, 48_000)
        runBlocking {
            MySoundLibrary.keep(h.app, pcm, "Mon kick", "kick")
            MySoundLibrary.keep(h.app, pcm, "Ma caisse", "snare")
        }
        padLive()
        shell.tap("padlive_pad_$PAD")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_snare")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("my sounds", shell.reached(10_000) { shell.has("padlive_pick_sound_use_0") })
    }

    @Test
    fun theChooserKeepsAllMySoundsWhateverTheFamily() {
        mineUnderSnares()
        val shown = shell.textOf("padlive_pick")
        assertTrue("my kick is gone: $shown", "Mon kick" in shown)
        assertTrue("the family chosen first: $shown", shown.indexOf("Ma caisse") in 0 until shown.indexOf("Mon kick"))
    }

    /** The list shows other families than the one chosen: each sound wears its own icon and colour, as in the library. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun aKickListedUnderTheSnaresKeepsItsOwnLook() {
        mineUnderSnares()
        val sheet = compose.onNodeWithTag("padlive_pick")
        val origin = sheet.fetchSemanticsNode().boundsInRoot.topLeft
        val picture = sheet.captureToImage().toPixelMap()
        // The icon's square, at the left of the row of « Poser ».
        fun look(i: Int): List<Float> {
            val y = (compose.onNodeWithTag("padlive_pick_sound_use_$i").fetchSemanticsNode().boundsInRoot.center.y - origin.y).toInt()
            val dots = (44 until 100).flatMap { x -> (y - 24 until y + 24).map { picture[x, it] } }
            return listOf(dots.map { it.red }.average().toFloat(), dots.map { it.green }.average().toFloat(), dots.map { it.blue }.average().toFloat())
        }
        val apart = look(0).zip(look(1)) { a, b -> kotlin.math.abs(a - b) }.max()
        assertTrue("my kick wears the snare's look: ${look(0)} and ${look(1)}", apart > 0.05f)
    }

    // Lot N5: a bassoon is no bass.

    @Test
    fun aBassoonsPadIsNotColouredAsABass() {
        val bass = livePadColor("Basse", 0)
        assertEquals("control: a bass keeps its colour wherever it is", bass, livePadColor("Bass 2", 5))
        assertNotEquals("the bassoon wears the bass's colour", bass, livePadColor("Basson solo", 0))
        assertNotEquals(bass, livePadColor("Bassoon", 5))
    }

    private companion object {
        const val SONG = "c18t77-chanson"
        const val PAD = 15
    }
}
