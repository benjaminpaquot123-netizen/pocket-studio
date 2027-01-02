package com.pocketstudio.app.remix

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongCuts
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** Lot C18T-33: the way back from the workshop, « Retirer du morceau » near the top, the model's button, the names, the news. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t33RetourTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    @After
    fun reset() = SeparationJob.set(SeparationState.Idle)

    private fun show(content: @Composable () -> Unit) = compose.setContent { PocketStudioTheme { content() } }

    /** V1-036. */
    @Test
    fun backFromTheWorkshopTheCutIsThereWithItsTicksAndItsUndo() {
        val shelf = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(shelf.store, "a", "Chanson A", 3)
        val board = object : StemBoardActions by shelf {
            var kept: SongCuts = shelf.store.cutsOf("a")!!
            override fun savedCuts(setId: String, frames: Long) = kept
            override fun saveCuts(cuts: SongCuts) {
                kept = cuts
                shelf.store.sync(cuts, "Chanson A", WorkshopTestKit.FRAMES)
            }
        }
        CutVisits.keep(board, "a", AutoCut.Phrases, VOCALS_STEM)
        val peaks = StemPeakSource { StemPeaks.of(WorkshopTestKit.FRAMES, 1) { _, count -> FloatArray(count) { 0.3f } } }
        val ui = StemBoardUi("a", "Chanson A", WorkshopTestKit.FRAMES, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        show { RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set), remix = Remix("a", "Chanson A", 120.0, 0.0), board = ui), RemixActions(board = board)) }
        compose.onNodeWithTag("remix_cut_thumb").performClick()
        // One tick changed by hand, so the ticks below are the user's and not the ones a cut starts with.
        compose.onNodeWithTag("cut_piece_2").performScrollTo().performClick()
        compose.onNodeWithTag("cut_wave").performTouchInput { click(Offset(width * 0.05f, height * 0.6f)) }
        compose.onNodeWithTag("cut_here").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("cut_undo").assertIsEnabled()
        val ticks = ticks()
        assertTrue("one piece ticked, one not: $ticks", true in ticks && false in ticks)
        compose.onNodeWithTag("cut_shelved_see").performClick()
        compose.onNodeWithTag("workshop").assertExists()
        compose.onNodeWithTag("workshop_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("workshop").assertDoesNotExist()
        compose.onNodeWithTag("cut_screen").assertExists()
        assertEquals("the ticks as they were left", ticks, ticks())
        compose.onNodeWithTag("cut_undo").assertIsEnabled()
        // The cut left in its turn: the Remix page, never the workshop again.
        compose.onNodeWithTag("cut_close").performClick()
        compose.onNodeWithTag("workshop").assertDoesNotExist()
        compose.onNodeWithTag("remix_project").assertExists()
    }

    /** Every piece in the list, ticked or not. */
    private fun ticks(): List<Boolean> = (0 until 12).mapNotNull { i ->
        compose.onAllNodesWithTag("cut_piece_$i").fetchSemanticsNodes().firstOrNull()
            ?.config?.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ToggleableState)?.let { it == androidx.compose.ui.state.ToggleableState.On }
    }

    /** V1-103: under one screen from the top of the song's card. */
    @Test
    fun takeOutOfTheProjectIsOneScrollAwayAtMost() {
        show { RemixScreen(RemixUi(true, SeparationState.Idle, emptyList(), remix = Remix("a", "Chanson A", 120.0, 0.0)), RemixActions()) }
        val top = compose.onNodeWithTag("remix_song_title").getUnclippedBoundsInRoot().top
        val out = compose.onNodeWithTag("remix_clear").getUnclippedBoundsInRoot().bottom
        assertTrue("« Retirer du morceau » ends ${out - top} under the song's title", (out - top).value < 600f)
    }

    /** V1-082: wherever the finger lands on the orange, it is the orange button. */
    @Test
    fun theModelsButtonIsWholeUnderTheFinger() = theModelsButtonIsWhole()

    /** V1-082, as the seat found it: letters at 200 %. */
    @Test
    fun theModelsButtonIsWholeUnderTheFingerInLargeText() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
        theModelsButtonIsWhole()
    }

    private fun theModelsButtonIsWhole() {
        var picks = 0
        show { RemixScreen(RemixUi(false, SeparationState.Idle, emptyList(), home = true), RemixActions(pickSong = { picks++ })) }
        var asked = 0
        for (across in listOf(0.1f, 0.5f, 0.8f, 0.9f, 0.95f)) for (down in listOf(0.1f, 0.5f, 0.9f, 0.97f)) {
            compose.onNodeWithTag("remix_pick").performScrollTo().performClick()
            var onOrange = false
            compose.onNodeWithTag("remix_model_ask_ok").performTouchInput {
                // The orange has round ends: outside them the finger is on the window, not on the button.
                val round = minOf(width, height) / 2f
                val x = width * across
                val y = height * down
                val fromX = maxOf(round - x, x - (width - round), 0f)
                val fromY = maxOf(round - y, y - (height - round), 0f)
                onOrange = kotlin.math.hypot(fromX, fromY) < round - 1f
                if (onOrange) click(Offset(x, y))
            }
            compose.waitForIdle()
            if (onOrange) asked++ else compose.onNodeWithTag("remix_model_ask_later").performClick()
            assertEquals("touched at $across × $down of the button", asked, picks)
        }
        assertTrue("the middle and the bottom right are orange: $asked", asked >= 12)
        compose.onNodeWithTag("remix_pick").performScrollTo().performClick()
        compose.onNodeWithTag("remix_model_ask_later").assertIsDisplayed().performClick()
        compose.onNodeWithTag("remix_model_ask").assertDoesNotExist()
        assertEquals("« Plus tard » asks for nothing", asked, picks)
    }

    private fun nameGiven(file: String): String? {
        val app = ApplicationProvider.getApplicationContext<Application>()
        RemixViewModel(app).separate(Uri.parse("file:///sounds/" + Uri.encode(file)))
        val asked = generateSequence { shadowOf(app).nextStartedService }.lastOrNull { it.action?.contains("SEPARATE", ignoreCase = true) == true }
        assertNotNull("the separation was asked for", asked)
        return asked!!.extras!!.keySet().mapNotNull { asked.extras!!.getString(it) }.single()
    }

    /** C18-rythme-93, the rest of it on the Remix page. */
    @Test
    fun aSongsNameWithADotAndNoEndingIsKeptWhole() {
        assertEquals("v1.2 kick", nameGiven("v1.2 kick"))
        assertEquals("Kick lourd", nameGiven("Kick lourd.wav"))
    }

    /** Rest of V1-105: the song seen ready on the Remix page of an open project is no news on the home. */
    @Test
    fun aSongSeenReadyHereIsNotNewsOnTheHome() {
        val done = SeparationState.Done(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        var news: SeparationState.Done? = null
        show {
            RemixScreen(RemixUi(true, done, listOf(done.set)), RemixActions())
            news = SeparationProgressLink.ready(done)
        }
        compose.waitForIdle()
        assertEquals("the home still says it is ready", null, news)
    }

    /** The Remix page of the home has no workshop door: its bin still says the pieces go too. */
    @Test
    fun deletingASongFromTheHomeSaysItsPiecesGoToo() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        WorkshopTestKit.seed(CutShelfStore.of(app), "a", "Chanson A", 3)
        try {
            show { RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set), home = true), RemixActions()) }
            compose.onNodeWithTag("delete_a").performScrollTo().performClick()
            // Read on the phone, behind.
            compose.waitUntil(5_000) { compose.onAllNodesWithText("Ses bouts de l'atelier partiront avec elle : 3.").fetchSemanticsNodes().isNotEmpty() }
        } finally {
            CutShelfStore.of(app).removeSong("a")
        }
    }

    /** A long title is not cut short on its way to the separation. */
    @Test
    fun aLongSongTitleIsKeptWhole() {
        val title = "Une tres longue chanson avec son titre entier et la version de fin"
        assertEquals(title, nameGiven("$title.mp3"))
    }
}
