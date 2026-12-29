package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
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
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * T18-18, the Notes page in the whole app, on a phone held upright.
 * V2-134: « Je touche « Notes » : je vois assez de grille pour poser une note sans défiler. »
 * V2-027: « Je suis en bas des réglages du son : je reviens en haut de la page en deux gestes au plus. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class T1818NotesPageTest {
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

    private fun idle(times: Int = 12) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60))
        // The page's own waits (120 ms before the grid comes up) are on Compose's clock: it moves only when told to.
        compose.mainClock.advanceTimeBy(60)
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun shot(name: String) {
        val dir = System.getenv("T1818_SHOTS") ?: return
        java.io.File(dir, name).outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun toNotes(simple: Boolean) {
        h.start(simple = simple) { session.edit { song("jump_up") } }
        compose.onNodeWithTag(if (simple) "tab_simple_Clavier" else "tab_Sons").performClick()
        idle()
        if (!simple) compose.onNodeWithTag("track_${h.trackId("Lead")}").performScrollTo().performClick()
        idle()
        compose.onNodeWithTag("mode_notes").performClick()
        idle()
    }

    /** Every note of the song's instruments, the part shown included. */
    private fun notes() = h.vm.project.value.instrumentTracks.map { it.id to it.notes.notes }

    private fun noteFits(name: String, simple: Boolean) {
        toNotes(simple)
        shot("notes-$name.png")
        val grid = compose.onNodeWithTag("piano_roll").fetchSemanticsNode()
        val high = with(compose.density) { grid.boundsInRoot.height.toDp() }
        println("T1818 $name: ${high.value} dp of grid in sight")
        val page = with(compose.density) { compose.onNodeWithTag("synth").fetchSemanticsNode().boundsInRoot.height.toDp() }
        // Enough: ten rows of notes on a common phone, at least half of the page on a short one.
        assertTrue("$name: only $high of grid in sight, in a page of $page", high >= minOf(200.dp, page / 2))
        if (name.startsWith("land")) assertTrue("$name: no way back to the tools", shown("synth_to_top"))
        val before = notes()
        // The middle of what is seen of the grid, with the tool given.
        val at = grid.boundsInRoot.size.let { Offset(it.width / 2, it.height / 2) }
        compose.onNodeWithTag("piano_roll").performTouchInput { click(Offset(at.x, at.y)) }
        idle()
        assertTrue("$name: the touch on the grid writes nothing", notes() != before)
    }

    @Test fun theGridTakesANoteAtOnce() = noteFits("full", simple = false)

    @Test fun theGridTakesANoteAtOnceInTheModeSimple() = noteFits("simple", simple = true)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun theGridTakesANoteAtOnceOnASmallPhone() = noteFits("small", simple = false)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun theGridTakesANoteAtOnceOnASmallPhoneInTheModeSimple() = noteFits("small-simple", simple = true)

    @Test @Config(qualifiers = "w890dp-h400dp-land")
    fun theGridTakesANoteAtOnceLyingDown() = noteFits("land", simple = false)

    @Test @Config(qualifiers = "w640dp-h360dp-land")
    fun theGridTakesANoteAtOnceOnASmallPhoneLyingDown() = noteFits("land-small", simple = false)

    @Test @Config(qualifiers = "w640dp-h360dp-land")
    fun theGridTakesANoteAtOnceOnASmallPhoneLyingDownInTheModeSimple() = noteFits("land-small-simple", simple = true)

    /** Lying down, the page is short: the foot does not take its room besides the keyboard that follows. */
    @Test @Config(qualifiers = "w890dp-h400dp-land")
    fun theFootLeavesTheSettingsTheirRoomLyingDown() {
        toNotes(simple = false)
        compose.onNodeWithTag("synth_to_sound").performScrollTo().performClick()
        idle()
        shot("land-settings.png")
        val open = shown("float_keyboard_fold")
        println("T1818 lying down: keyboard open $open, foot ${shown("synth_to_top")}")
        assertTrue("the foot stands on top of the keyboard that follows", !(open && shown("synth_to_top")))
        if (open) compose.onNodeWithTag("float_keyboard_fold").performClick()
        idle()
        assertTrue("the keyboard folded, no way back up", shown("synth_to_top"))
        compose.onNodeWithTag("synth_to_top").performClick()
        idle()
        assertTrue("the page's top is there", atTop())
    }

    private fun drag(from: Float, to: Float) {
        compose.onRoot().performTouchInput { swipe(Offset(centerX, height * from), Offset(centerX, height * to), durationMillis = 180) }
        idle()
    }

    /** The page's top: the switch « Clavier | Notes » is on the screen. */
    private fun atTop() = compose.onNodeWithTag("mode_notes").isDisplayed()

    private fun topInTwo(name: String, simple: Boolean = false) {
        toNotes(simple)
        var down = 0
        var last = Float.NaN
        while (down < 40) {
            // By the page's edge, above the foot, past the grid's own drags: how one gets there does not matter here.
            compose.onRoot().performTouchInput { swipe(Offset(4f, height * 0.65f), Offset(4f, height * 0.3f), durationMillis = 180) }
            idle()
            down++
            val y = compose.onNodeWithTag("synth_to_sound").fetchSemanticsNode().positionInRoot.y
            if (y == last) break
            last = y
        }
        shot("bottom-$name.png")
        assertTrue("$name: not at the bottom, the page's top is still there", !atTop())
        var gestures = 0
        while (!atTop() && gestures < 12) {
            if (shown("synth_to_top")) compose.onNodeWithTag("synth_to_top").performClick() else drag(0.35f, 0.8f)
            idle()
            gestures++
        }
        shot("top-$name.png")
        println("T1818 $name: back at the top in $gestures gestures")
        assertTrue("$name: $gestures gestures to the page's top", atTop() && gestures <= 2)
    }

    @Test fun fromTheSoundsSettingsTheTopIsTwoGesturesAway() = topInTwo("full")

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun fromTheSoundsSettingsTheTopIsTwoGesturesAwayOnASmallPhone() = topInTwo("small")

    /** One foot at a time: down to « Gamme et accords » from the grid, up to the top from the settings, none at the top's own place. */
    @Test
    fun theFootSaysOneWayAtATime() {
        toNotes(simple = false)
        assertEquals("down, then up", listOf(true, false), listOf(shown("synth_to_harmony"), shown("synth_to_top")))
        compose.onNodeWithTag("synth_to_harmony").performClick()
        idle()
        assertEquals("at « Gamme et accords »", listOf(false, true), listOf(shown("synth_to_harmony"), shown("synth_to_top")))
        compose.onNodeWithTag("synth_to_top").performClick()
        idle()
        assertTrue("the page's top is there", atTop())
        assertTrue("nothing left to go up to", !shown("synth_to_top"))
    }
}
