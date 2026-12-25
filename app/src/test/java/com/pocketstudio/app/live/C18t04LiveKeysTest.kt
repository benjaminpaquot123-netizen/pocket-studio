package com.pocketstudio.app.live

import android.app.Application
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot C18T-04, Live › Notes: C18-live-26 (the keys follow the track), C18-live-109 (their numbers), V1-151 (the piano's keys). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t04LiveKeysTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val density get() = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** « Dès que je change de piste, toutes les touches jouent la nouvelle. » (and the key let go is the one that played). */
    private fun followsTheTrack(piano: Boolean) {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        while (vm.project.value.instrumentTracks.size < 2) vm.addTrack()
        val (a, b) = vm.project.value.instrumentTracks.map { it.id }
        val heard = ArrayList<String>()
        val actions = LiveActions(noteOn = { id, pitch, _ -> heard += "on $id $pitch" }, noteOff = { id, pitch -> heard += "off $id $pitch" })
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true), actions, initialTab = LivePanelTab.Notes)
            }
        }
        if (piano) choose("live_notes_piano")
        choose("live_notes_track_$a")
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); up() }
        compose.waitForIdle()
        choose("live_notes_track_$b")
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); up() }
        compose.waitForIdle()
        // Held while the track changes: let go on the track that plays it, no note left sounding.
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); advanceEventTime(150) }
        compose.waitForIdle()
        choose("live_notes_track_$a")
        compose.onNodeWithTag("live_note_60").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("the track lit plays", listOf("on $a 60", "off $a 60", "on $b 60", "off $b 60", "on $b 60", "off $b 60"), heard)
    }

    @Test
    fun theScaleKeysFollowTheTrackChosen() = followsTheTrack(piano = false)

    @Test
    fun thePianoKeysFollowTheTrackChosen() = followsTheTrack(piano = true)

    private fun show() = compose.setContent {
        PocketStudioTheme { LiveScreen(LiveScreenUi(acidTechnoSong(), LiveState.on(0), clock = 0, playing = true), LiveActions(), initialTab = LivePanelTab.Notes) }
    }

    private fun paleInNotes(): List<String> {
        show()
        compose.waitForIdle()
        return LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CONTRAST)).map { it.toString() }
    }

    /** « Je lis nettement le numéro de chaque touche. » */
    @Test
    fun theKeysNumbersAreReadable() = assertEquals(emptyList<String>(), paleInNotes().filter { Regex("« [1-8] »").containsMatchIn(it) })

    /** Witness: the names on the same keys. */
    @Test
    fun theKeysNamesAreReadable() = assertEquals(emptyList<String>(), paleInNotes().filter { Regex("« (Do|Ré|Mi|Fa|Sol|La|Si).? »").containsMatchIn(it) })

    /** « Dans le Live, les touches blanches restent faciles à toucher et « Do » se lit en entier. » */
    private fun whiteKeysAreWide(whites: List<Int>) {
        show()
        choose("live_notes_piano")
        whites.forEach { n ->
            val w = compose.onNodeWithTag("live_note_$n").fetchSemanticsNode().size.width / density
            assertTrue("key $n is $w dp wide", w >= 38f)
        }
        val c = compose.onNode(hasText("Do") and hasAnyAncestor(hasTestTag("live_note_60")), useUnmergedTree = true).fetchSemanticsNode()
        val l = ArrayList<TextLayoutResult>().also { c.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
        assertTrue("« Do » is cut: ${l.getLineRight(0)} px in ${l.size.width}", l.getLineRight(0) <= l.size.width + 1f && !l.isLineEllipsized(0))
        assertTrue("« Do » is shrunk to ${l.layoutInput.style.fontSize}", l.layoutInput.style.fontSize.value >= 11f)
    }

    private val octave = listOf(60, 62, 64, 65, 67, 69, 71)

    @Test
    fun thePianoOfASmallPhoneHasWideKeys() = whiteKeysAreWide(octave)

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 1.3f)
    fun thePianoOfASmallPhoneHasWideKeysInBigLetters() = whiteKeysAreWide(octave)

    /** « Do » se lit en entier: the black keys stop above the names, however little height the panel leaves. */
    private fun noBlackKeyOverTheNames() {
        show()
        choose("live_notes_piano")
        val blacks = listOf(61, 63, 66, 68, 70).map { compose.onNodeWithTag("live_note_$it").fetchSemanticsNode().boundsInRoot }
        for ((n, name) in octave.zip(listOf("Do", "Ré", "Mi", "Fa", "Sol", "La", "Si"))) {
            val word = compose.onNode(hasText(name) and hasAnyAncestor(hasTestTag("live_note_$n")), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue("$name is shown ($word)", word.height > 0f)
            assertTrue("$name ($word) under a black key $blacks", blacks.none { it.overlaps(word) })
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theNamesShowUnderTheBlackKeys() = noBlackKeyOverTheNames()

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi", fontScale = 1.3f)
    fun theNamesShowUnderTheBlackKeysInBigLetters() = noBlackKeyOverTheNames()

    /**
     * « Sur un petit écran en grandes lettres, j'atteins toutes les touches, je lis leur nom, et mon doigt qui glisse joue » :
     * a finger that slides on a key holds its note to the end (the settings above scroll, never the keys), and every
     * setting of the keyboard is reached.
     */
    private fun everyKeyPlaysUnderASlidingFinger(big: Boolean) {
        val song = acidTechnoSong().let { it.copy(harmony = it.harmony.copy(lock = false)) } // (a locked key is silent on purpose)
        val heard = ArrayList<String>()
        val actions = LiveActions(noteOn = { _, pitch, _ -> heard += "on $pitch" }, noteOff = { _, pitch -> heard += "off $pitch" })
        compose.setContent {
            PocketStudioTheme { LiveScreen(LiveScreenUi(song, LiveState.on(0), clock = 0, playing = true), actions, initialTab = LivePanelTab.Notes) }
        }
        for (tag in listOf("live_notes_scale", "live_notes_piano")) {
            compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
            compose.waitForIdle()
            val keys = compose.onNodeWithTag("live_notes_keys").fetchSemanticsNode().boundsInRoot.height / density
            assertTrue("the keys are $keys dp high", keys >= 80f)
            for (n in octave) {
                val key = compose.onAllNodesWithTag("live_note_$n").fetchSemanticsNodes().firstOrNull() ?: continue
                heard.clear()
                val h = key.size.height.toFloat()
                compose.onNodeWithTag("live_note_$n").performTouchInput {
                    down(Offset(width / 4f, h * 0.9f))
                    repeat(6) { advanceEventTime(30); moveBy(Offset(0f, -h * 0.12f)) }
                }
                compose.waitForIdle()
                assertEquals("$tag: the finger slides, the note holds", listOf("on $n"), heard)
                compose.onNodeWithTag("live_note_$n").performTouchInput { up() }
                compose.waitForIdle()
                assertEquals("$tag: let go", listOf("on $n", "off $n"), heard)
            }
        }
        if (big) assertTrue("the grid keeps the screen's upper part", compose.onNodeWithTag("live_notes").fetchSemanticsNode().boundsInRoot.top / density > 300f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun aSlidingFingerHoldsItsNote() = everyKeyPlaysUnderASlidingFinger(big = false)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi", fontScale = 1.3f)
    fun aSlidingFingerHoldsItsNoteInBigLetters() = everyKeyPlaysUnderASlidingFinger(big = true)

    /** Witness: a tablet has the room, it keeps its two octaves. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun aTabletKeepsTwoOctaves() = whiteKeysAreWide(octave + octave.map { it + 12 })
}
