package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.TrackColors
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-55, the voice tracks: C18-morceau-19, -22, -35, V1-205, V1-231. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t55AudioTracksTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun clip(file: String, take: Int, start: Int = 0, song: Boolean = false, seconds: Double = 8.0, name: String = "Prise 12:00") =
        AudioClip(file, name, seconds = seconds, take = take, start = start, song = song)

    private fun show(ui: () -> AudioTracksUi, actions: AudioTracksActions = AudioTracksActions()) {
        compose.setContent { PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui(), actions) } } }
        compose.waitForIdle()
    }

    private fun texts(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = false).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()

    private fun text(tag: String) = texts(tag).joinToString("")

    private fun songUi(track: AudioTrack) = AudioTracksUi(listOf(track), songBars = 16, songParts = listOf("A"), partStarts = listOf(0))

    /** C18-morceau-19: the take moved from bar 1 to bar 9: « Refaire » offers bars of the take, not bars 1 to 4 where it no longer is. */
    @Test
    fun redoingAPassageFollowsAMovedTake() {
        val track = mutableStateOf(AudioTrack(0, "Voix", clip = clip("a.wav", 1, song = true)))
        val asked = mutableListOf<Pair<Int, Int>>()
        show({ songUi(track.value) }, AudioTracksActions(punch = { _, from, to -> asked += from to to }))
        compose.onNodeWithTag("audio_punch_0").performScrollTo()
        assertEquals("1", text("audio_punch_from_0"))
        compose.runOnIdle { track.value = AudioTrack(0, "Voix", clip = clip("a.wav", 1, start = 8 * 16, song = true)) }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the take plays bars 9 to 12, « Refaire » asked for bars $asked", asked.isNotEmpty() && asked.all { (from, to) -> from in 9..12 && to in 9..12 })
    }

    /** C18-morceau-22: 120 against 119.5 read « 120 … 120 » . */
    @Test
    fun theTempoWarningNeverSaysTheSameTempoTwice() {
        val take = clip("a.wav", 1).copy(bpm = 120.0)
        show({ AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = take)), tempoBpm = 119.5) })
        compose.onNodeWithTag("audio_tempo_0").performScrollTo()
        val said = Regex("""([0-9]+(?:[.,][0-9]+)?) BPM""").findAll(text("audio_tempo_0")).map { it.groupValues[1] }.toList()
        assertEquals(listOf("120", "119,5"), said)
        assertTrue(text("audio_realign_0"), "119,5 BPM" in text("audio_realign_0"))
    }

    /** C18-morceau-35: TalkBack reads which colour it is, and which one the track has. */
    @Test
    fun everyColourHasAName() {
        for (lang in listOf(Lang.FR, Lang.EN)) assertEquals("no colour twice", TrackColors.size, namesIn(lang).toSet().size)
    }

    private val opened = mutableStateOf(Lang.FR)
    private var shown = false

    private fun namesIn(lang: Lang): List<String> {
        I18n.lang = lang
        opened.value = lang
        if (!shown) {
            shown = true
            compose.setContent { PocketStudioTheme { androidx.compose.runtime.key(opened.value) { AudioTracksScreen(AudioTracksUi(listOf(AudioTrack(0, "Voix"))), AudioTracksActions()) } } }
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription(com.pocketstudio.model.i18n.tr("Options de %s", com.pocketstudio.model.DefaultNames.shown("Voix"))).performScrollTo().performClick()
        compose.onNodeWithText(com.pocketstudio.model.i18n.tr("Couleur")).performClick()
        compose.waitForIdle()
        val discs = compose.onAllNodes(hasClickAction() and hasAnyAncestor(isDialog())).fetchSemanticsNodes().filter { SemanticsProperties.Text !in it.config }
        assertEquals("one disc per colour", TrackColors.size, discs.size)
        assertEquals("the track's own colour is said", 1, discs.count { it.config.getOrNull(SemanticsProperties.Selected) == true })
        return discs.map { it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty() }.also { assertFalse("a colour without a name: $it", it.any(String::isBlank)) }
    }

    /** V1-231: after a second take, the list says which one is the new one, and when each was sung. */
    @Test
    fun theListSaysWhichTakeIsNewAndItsTime() {
        val first = clip("a.wav", 1, name = "Prise 21:02")
        val second = clip("b.wav", 2, name = "Prise 21:14")
        // The older one is playing: « new » is about the take, not about what is chosen.
        show({ AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = first, previous = second))) })
        val old = texts("audio_take_0_1")
        val new = texts("audio_take_0_2")
        assertTrue("$old", old.any { "21:02" in it })
        assertTrue("$new", new.any { "21:14" in it && "la plus récente" in it })
        assertFalse("$old", old.any { "récente" in it })
    }

    /** V1-205: the bar between − and + is touched and typed. */
    @Test
    fun aBarIsTypedOnTheKeyboard() {
        val asked = mutableListOf<Pair<Int, Int>>()
        val moved = mutableListOf<Int>()
        // Sixteen bars of 2 s.
        val track = AudioTrack(0, "Voix", clip = clip("a.wav", 1, song = true, seconds = 32.0))
        show({ songUi(track) }, AudioTracksActions(punch = { _, from, to -> asked += from to to }, setStart = { _, bar -> moved += bar }))
        type("audio_punch_from_0", "7")
        assertEquals("7", text("audio_punch_from_0"))
        assertEquals("the end never stays before the start", "7", text("audio_punch_to_0"))
        type("audio_punch_to_0", "12")
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        assertEquals(listOf(7 to 12), asked)
        type("audio_song_bar_0", "9")
        assertEquals(listOf(9), moved)
    }

    /** V1-205: a bar the take does not have cannot be chosen, and the bars it has are said. */
    @Test
    fun aBarOutsideTheTakeIsRefused() {
        show({ songUi(AudioTrack(0, "Voix", clip = clip("a.wav", 1, song = true))) })
        written("audio_punch_from_0", "40") {
            assertTrue("« OK » is off", SemanticsProperties.Disabled in node("audio_bar_ok").config)
            assertTrue("the bars it has are said", compose.onAllNodes(hasText("De 1 à 4"), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
        }
    }

    private fun type(tag: String, value: String) {
        written(tag, value) {
            assertFalse("« OK » is on", SemanticsProperties.Disabled in node("audio_bar_ok").config)
            compose.runOnUiThread { node("audio_bar_ok").config[SemanticsActions.OnClick].action!!() }
            frames()
        }
        compose.waitForIdle()
        compose.onNodeWithTag("audio_bar_field").assertDoesNotExist()
    }

    /**
     * Touches [tag], writes [value] in the window that opens, then [check]. A field in a Compose dialog never lets
     * Robolectric rest (Zone3DialogDiagTest, Tour3RenameIdleTest): frames go by instead of that rest.
     */
    private fun written(tag: String, value: String, check: () -> Unit) {
        compose.onNodeWithTag(tag).performScrollTo().assertHasClickAction()
        compose.runWithoutImplicitWait {
            compose.runOnUiThread { node(tag).config[SemanticsActions.OnClick].action!!() }
            frames()
            compose.runOnUiThread { node("audio_bar_field").config[SemanticsActions.SetText].action!!(androidx.compose.ui.text.AnnotatedString(value)) }
            frames()
            check()
        }
    }

    private fun node(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull() ?: error("$tag absent")

    private fun frames() = repeat(20) {
        compose.mainClock.advanceTimeByFrame()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    }
}
