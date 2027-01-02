package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-TUTO-7, 1: Mode complet, the interface at 130 %, the phone's letters at 200 %: « Même avec la ligne du tempo affichée, j'atteins
 * « Enregistrer » et il marche. », and the line's « Annuler » stays under the finger.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepTuto7AudioTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun tap(tag: String) {
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun places() = listOf("top_project_line", "top_bar", "play_strip", "sons_Rythme", "remix_back", "audio_page_0", "audio_record_0", "space_bar", "thumb_bar", "notice", "tempo_said", "tempo_banner", "tempo_banner_undo")
        .joinToString { t -> t + " " + compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot } }

    private fun voicePage(lang: Lang, songs: Boolean = false) {
        RuntimeEnvironment.setFontScale(2f)
        if (songs) h.start(simple = false, scale = 1.3f, lang = lang, build = { songWithTracks() }) else h.start(simple = false, scale = 1.3f, lang = lang)
        tap("top_record")
        tap("record_choice_mic")
        tap("record_place_go")
        assertNotNull("the message shows", h.vm.notice.value)
    }

    private fun close() {
        tap("notice_close")
        assertNull("the message is closed", h.vm.notice.value)
    }

    private fun recordIsReached() {
        // « Sauvegardé » comes a moment after the change and makes the top bar a line taller.
        repeat(3) { compose.mainClock.advanceTimeBy(1_000); org.robolectric.shadows.ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS); compose.waitForIdle() }
        compose.onNodeWithTag("audio_record_0").performScrollTo()
        val n = compose.onNodeWithTag("audio_record_0").fetchSemanticsNode()
        val least = minOf(n.size.height.toFloat(), 48f * compose.density.density)
        assertTrue("« Enregistrer » shows ${n.boundsInRoot.height} px of ${n.size.height}, $least at least: ${places()}", n.boundsInRoot.height >= least - 1f)
        val said = h.vm.notice.value
        compose.onNodeWithTag("audio_record_0").performClick()
        compose.waitForIdle()
        assertTrue("the touch reached « Enregistrer »", h.vm.notice.value != null && h.vm.notice.value != said)
        compose.onNodeWithTag("notice").assertIsDisplayed()
    }

    /** The song's sound set the tempo: « Tempo calé sur… · Annuler » shows, and stays while the page is used. */
    private fun tempoLine(lang: Lang) {
        voicePage(lang, songs = true)
        close()
        h.vm._tempoSet.value = RhythmViewModel.TempoSet("Song", 128.0, 120.0)
        compose.waitForIdle()
        compose.onNodeWithTag("tempo_banner").assertIsDisplayed()
    }

    private fun recordUnderTheTempoLine(lang: Lang) {
        tempoLine(lang)
        recordIsReached()
        assertNotNull("the tempo's line is still there", h.vm.tempoSet.value)
        compose.onNodeWithTag("tempo_banner").assertIsDisplayed()
    }

    @Test fun recordUnderTheTempoLineInFrench() = recordUnderTheTempoLine(Lang.FR)
    @Test fun recordUnderTheTempoLineInGerman() = recordUnderTheTempoLine(Lang.DE)
    @Test fun recordUnderTheTempoLineInDutch() = recordUnderTheTempoLine(Lang.NL)

    @Test
    fun theTemposUndoIsAWholeButton() {
        tempoLine(Lang.FR)
        val n = compose.onNodeWithTag("tempo_banner_undo", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("« Annuler » cut: ${n.boundsInRoot} of ${n.size}", n.boundsInRoot.height >= n.size.height - 1f && n.boundsInRoot.width >= n.size.width - 1f)
        compose.onNodeWithTag("tempo_banner_undo", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertNull("« Annuler » of the tempo was reached", h.vm.tempoSet.value)
    }
}
