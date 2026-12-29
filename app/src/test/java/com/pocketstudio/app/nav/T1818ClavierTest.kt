package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
 * T18-18, in the whole app.
 * V2-132: « Depuis Notes, j'enregistre « Une mélodie au clavier » : le clavier est à l'écran avant la première mesure. »
 * V2-135: « J'ouvre « Changer le son » d'une autre piste et je ferme : au Clavier, ma piste est toujours choisie. »
 * V2-057: « Je change de gamme au Clavier : un mot dit que les notes déjà posées ne bougent pas. »
 * V2-062: « Je cherche à chanter une mélodie : ● ou l'aide me mène à « Importer des notes ». »
 * V1-269 (its end): a drum sound chosen in a live pad's menu says where it went.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class T1818ClavierTest {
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

    private fun track(id: Int) = h.vm.project.value.instrumentTracks.first { it.id == id }

    /** The song's bass, whatever word its style adds to its name. */
    private fun bass() = h.vm.project.value.instrumentTracks.first { it.name.startsWith("Basse") }.id

    private fun notes() = h.vm.project.value.instrumentTracks.map { it.id to it.notes.notes }

    private fun idle(times: Int = 12) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60))
        compose.mainClock.advanceTimeBy(60)
        compose.waitForIdle()
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            idle(1)
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        idle(2)
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        idle()
    }

    private fun shot(name: String) {
        val dir = System.getenv("T1818_SHOTS") ?: return
        java.io.File(dir, name).outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    // V2-132 ---------------------------------------------------------------------------------------

    private fun theKeysAreThere(simple: Boolean) {
        // In the mode Simple the take opens its own track: a song with room for one more.
        h.start(simple = simple) { session.edit { song(if (simple) "house" else "jump_up") } }
        tap(if (simple) "tab_simple_Clavier" else "tab_Sons")
        if (!simple) tap("track_${h.trackId("Lead")}")
        tap("mode_notes")
        assertTrue("the notes are shown", shown("piano_roll"))
        h.vm.playingForTest = true
        tap("top_record")
        tap("record_choice_keys")
        assertTrue("the take runs", h.vm.recording.value)
        assertEquals(TakeSource.KEYS, h.vm.noteTake.value?.source)
        shot("keys-$simple.png")
        assertFalse("still on the notes", shown("piano_roll"))
        wholeInSight("keyboard", "scale_keys")
    }

    /** One of [tags] on the screen, whole (a strip of it is not a keyboard). */
    private fun wholeInSight(vararg tags: String) {
        val seen = tags.filter { shown(it) }.map { t -> compose.onNodeWithTag(t).fetchSemanticsNode().let { Triple(t, it.boundsInRoot.height, it.size.height) } }
        assertTrue("no whole keyboard on the screen: $seen", seen.any { (_, sight, whole) -> whole > 0 && sight >= whole * 0.95f })
    }

    @Test fun aMelodyOnTheKeysAskedFromTheNotesShowsTheKeys() = theKeysAreThere(simple = false)

    @Test fun aMelodyOnTheKeysAskedFromTheNotesShowsTheKeysInTheModeSimple() = theKeysAreThere(simple = true)

    /** The keyboard's card folded one day: asked for, it opens. */
    @Test
    fun aMelodyOnTheKeysOpensTheKeyboardFoldedBefore() {
        h.start(simple = true) { session.edit { song("house") } }
        tap("tab_simple_Clavier")
        // By its title, as a finger does.
        compose.onNode(
            androidx.compose.ui.test.SemanticsMatcher("folds") { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.OnClick)?.label == "Replier" } and
                androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText("CLAVIER")),
            useUnmergedTree = true,
        ).performScrollTo().performClick()
        idle()
        assertTrue("the keyboard is folded", listOf("keyboard", "scale_keys").filter { shown(it) }.none { compose.onNodeWithTag(it).isDisplayed() })
        tap("mode_notes")
        h.vm.playingForTest = true
        tap("top_record")
        tap("record_choice_keys")
        wholeInSight("keyboard", "scale_keys")
    }

    /** An upright tablet has a keyboard under the notes, there to record while they are seen: they stay. */
    @Test @Config(qualifiers = "w800dp-h1280dp")
    fun onAnUprightTabletTheNotesStayWithTheirKeyboard() {
        h.start { session.edit { song("jump_up") } }
        tap("tab_Sons")
        tap("track_${h.trackId("Lead")}")
        tap("mode_notes")
        assertTrue("the notes' own keyboard", shown("notes_keyboard"))
        h.vm.playingForTest = true
        tap("top_record")
        tap("record_choice_keys")
        assertEquals(TakeSource.KEYS, h.vm.noteTake.value?.source)
        shot("keys-tablet.png")
        assertTrue("the notes are gone", shown("piano_roll"))
        wholeInSight("notes_keyboard")
    }

    /** Asked from elsewhere, the notes being the view left open there. */
    @Test
    fun aMelodyOnTheKeysAskedFromTheSongShowsTheKeysToo() {
        h.start(simple = true) { session.edit { song("house") } }
        tap("tab_simple_Clavier")
        tap("mode_notes")
        tap("tab_simple_Morceau")
        h.vm.playingForTest = true
        tap("top_record")
        tap("record_choice_keys")
        compose.onNodeWithTag("tab_simple_Clavier").assertIsSelected()
        assertFalse("still on the notes", shown("piano_roll"))
        // Once: the notes chosen since stay when the tab is left and shown again.
        tap("mode_notes")
        tap("tab_simple_Morceau")
        tap("tab_simple_Clavier")
        assertTrue("the notes chosen since are lost", shown("piano_roll"))
    }

    // V2-135 ---------------------------------------------------------------------------------------

    private fun sheetOf() {
        h.start { session.edit { song("jump_up") } }
        await("the Guide has read the song") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        h.vm.selectTrack(h.trackId("Lead"))
        tap("tab_Sons")
        compose.onNodeWithTag("track_${bass()}").performScrollTo().performTouchInput { longClick() }
        idle()
        tap("track_menu_sheet")
        await("the track's sheet") { shown("track_sheet_title") }
        h.vm.selectTrack(h.trackId("Lead"))
        tap("track_sheet_change_sound")
        await("the sounds") { shown("sound_chooser") }
    }

    @Test
    fun closingAnotherTracksSoundsGivesMyTrackBack() {
        sheetOf()
        assertEquals("the sounds are the Basse's", bass(), h.vm.selectedTrack.value)
        tap("sound_chooser_close")
        await("the sounds are closed") { !shown("sound_chooser") }
        assertEquals("my track is no longer the one chosen", h.trackId("Lead"), h.vm.selectedTrack.value)
    }

    /** A sound taken there goes on that track, and mine is still mine after. */
    @Test
    fun aSoundTakenThereGoesOnThatTrackAndMineIsGivenBack() {
        sheetOf()
        val basse = track(bass())
        val lead = track(h.trackId("Lead"))
        // The Clavier under the sheet has the same button for its own track.
        compose.onNode(hasTestTag("sound_chooser_title")).assertTextContains(basse.name, substring = true)
        val drawn = (hasTestTag("synth_sounds_random") or hasTestTag("plaits_sounds_random")) and hasAnyAncestor(hasTestTag("sound_chooser"))
        compose.onNode(drawn).performScrollTo().performClick()
        idle()
        if (shown("sound_chooser")) tap("sound_chooser_close")
        await("the sounds are closed") { !shown("sound_chooser") }
        assertNotEquals("the Basse has the sound drawn", listOf(basse.synth, basse.plaits), track(basse.id).let { listOf(it.synth, it.plaits) })
        assertEquals("the Lead's own sound moved", lead, track(lead.id))
        assertEquals(h.trackId("Lead"), h.vm.selectedTrack.value)
    }

    /** The Guide's panel open under it, the sounds asked from the track's own ⋮ are still that track's, not the Guide's step. */
    @Test
    fun closingAnotherTracksSoundsGivesMyTrackBackWithTheGuideOpen() {
        h.start { session.edit { song("jump_up") } }
        await("the Guide has read the song") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        tap("tab_Sons")
        tap("track_${h.trackId("Lead")}")
        if (!shown("guide_panel")) tap("guide_bar")
        await("the Guide's panel") { shown("guide_panel") }
        compose.onNodeWithTag("track_${bass()}").performScrollTo().performTouchInput { longClick() }
        idle()
        h.vm.selectTrack(h.trackId("Lead"))
        idle()
        tap("track_menu_sound")
        await("the sounds") { shown("sound_chooser") }
        assertEquals(bass(), h.vm.selectedTrack.value)
        tap("sound_chooser_close")
        await("the sounds are closed") { !shown("sound_chooser") }
        assertTrue("the Guide was not open under them", shown("guide_panel"))
        assertEquals("my track is no longer the one chosen", h.trackId("Lead"), h.vm.selectedTrack.value)
    }

    /** The witness: the Guide's own step keeps the track it chose, its card goes on with it. */
    @Test
    fun theGuidesOwnSoundsKeepItsTrack() {
        h.start(simple = true) { session.edit { song("jump_up").copy(name = "Mien") } }
        await("the Guide has read the song") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        tap("tab_simple_Clavier")
        h.vm.selectTrack(bass())
        idle()
        // As « Voir le réglage » of a card does, whichever card this song has first.
        @Suppress("UNCHECKED_CAST")
        val opens = h.vm.guide.javaClass.getDeclaredField("_opens").apply { isAccessible = true }.get(h.vm.guide)
            as kotlinx.coroutines.flow.MutableSharedFlow<com.pocketstudio.app.guide.GuideOpen>
        opens.tryEmit(com.pocketstudio.app.guide.GuideOpen("sounds.main", "song"))
        await("the sounds") { shown("sound_chooser") }
        val its = h.vm.selectedTrack.value
        assertNotEquals("the Guide asks for another track than mine", bass(), its)
        tap("sound_chooser_close")
        await("the sounds are closed") { !shown("sound_chooser") }
        assertEquals("the Guide lost its track", its, h.vm.selectedTrack.value)
    }

    // V2-057 ---------------------------------------------------------------------------------------

    @Test
    fun changingTheScaleOnTheKeysSaysTheNotesStay() {
        h.start(simple = true) { session.edit { song("jump_up") } }
        tap("tab_simple_Clavier")
        com.pocketstudio.app.settings.SettingsStore.update(compose.activity) { it.copy(keyLayout = com.pocketstudio.app.settings.KeyLayout.Scale) }
        idle()
        val before = notes()
        tap("key_scale_Minor")
        assertEquals("the notes did not move", before, notes())
        shot("scale.png")
        compose.onNodeWithTag("key_scale_keeps_notes").performScrollTo().assertIsDisplayed()
            .assertTextContains("Changer de gamme ne déplace pas les notes déjà posées.")
    }

    // V2-062 ---------------------------------------------------------------------------------------

    private fun aSungMelody(simple: Boolean, folded: Boolean) {
        h.start(simple = simple) { session.edit { song("jump_up") } }
        if (folded) {
            tap(if (simple) "tab_simple_Clavier" else "tab_Sons")
            if (!simple) tap("track_${h.trackId("Lead")}")
            tap("mode_notes")
            compose.onNode(hasText("Importer des notes", ignoreCase = true)).performScrollTo().performClick()
            idle()
            tap("mode_keyboard")
        }
        tap("top_record")
        shot("choice-$simple.png")
        compose.onNodeWithTag("record_choice_import").assertTextContains("Importer des notes", substring = true)
        tap("record_choice_import")
        assertFalse("the question stays", shown("record_choice"))
        shot("import-$simple-$folded.png")
        compose.onNodeWithTag("transcribe").assertIsDisplayed()
        // Its first button is under the thumb at once: nothing left to look for.
        compose.onNodeWithTag("transcribe_record").assertIsDisplayed()
        assertFalse("nothing records yet", h.vm.recording.value)
    }

    @Test fun theRecordQuestionLeadsToTheImportOfNotes() = aSungMelody(simple = false, folded = false)

    @Test fun theRecordQuestionLeadsToTheImportOfNotesInTheModeSimple() = aSungMelody(simple = true, folded = false)

    @Test fun theImportOfNotesFoldedBeforeOpensAgain() = aSungMelody(simple = true, folded = true)

    // V1-269 ---------------------------------------------------------------------------------------

    @Test
    fun aDrumSoundChosenInALivePadsMenuIsSaid() {
        h.start { session.edit { p -> song("jump_up").let { it.copy(drums = it.drums.withSample(0, PadSample("loop.wav", "Boucle")), live = it.live.with(0, LiveClip("other.wav", "Autre", 4))) } } }
        tap("tab_Live")
        tap("live_tab_Pads")
        await("the live pads") { shown("live_full_pad_0") }
        compose.onNodeWithTag("live_full_pad_0").performTouchInput { longClick() }
        idle()
        tap("live_chooser_settings")
        await("a live pad's settings") { shown("live_editor") }
        // Its own row scrolls sideways: the page is brought up by the line above it.
        compose.onNodeWithText("Ou le son d'un pad de batterie :").performScrollTo()
        idle()
        compose.onNodeWithTag("live_editor").assertExists()
        compose.onNodeWithText("1. Boucle").performClick()
        idle(4)
        shot("live.png")
        val pad = (0 until 16).first { h.vm.project.value.live.at(it)?.file == "loop.wav" }
        assertEquals("« Boucle » est sur le pad live ${pad + 1}.", h.vm.done.value?.toString())
        assertTrue("the word is not seen", compose.onNodeWithTag("done_bar").isDisplayed())
    }
}
