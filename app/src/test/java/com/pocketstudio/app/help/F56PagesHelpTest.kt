package com.pocketstudio.app.help

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F56, DIALOG-137: « Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois. »
 * Every button the help names between « » is on Pad Live's screen (a 360 dp phone, a pack chosen), or the
 * help says where it comes up (« Annuler » shows under the pads, only after a pack).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1600dp-xxhdpi")
class F56PagesHelpTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private val pads: LivePads = PadLive.placed(
        LivePads(), 0,
        LiveStarter.PADS.mapIndexed { i, p -> LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )

    private fun shownTexts(): List<String> {
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4),
                    PadLiveActions(), clockOf = { 0 }, record = {}, still = true,
                )
            }
        }
        compose.waitForIdle()
        return compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }, useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    }

    @Test
    fun theHelpNamesOnlyButtonsOnTheScreen() {
        val texts = shownTexts()
        val help = ScreenHelp.PADLIVE_PAGES.text
        val sentences = help.split(Regex("""(?<=[.;:])\s+"""))
        val wrong = Regex("""«\s*([^»]+?)\s*»""").findAll(help).map { it.groupValues[1] }.filter { name ->
            val seen = texts.any { name in it }
            val placed = sentences.any { s -> "« $name »" in s && "sous les pads" in s }
            !seen && !placed
        }.toList()
        assertTrue("the help names buttons not on the screen: $wrong (on screen: $texts)\n$help", wrong.isEmpty())
        // The pack's button shows the style's name and ▾ (« Pack » is gone at 360 dp): the help says so.
        assertTrue("the help does not say the pack's button is the style's name with ▾:\n$help", "▾" in help)
    }

    @Test
    fun inPolishTooThePackButtonIsTheArrow() {
        I18n.lang = Lang.PL
        val help = ScreenHelp.PADLIVE_PAGES.text
        assertTrue("pl: the help does not show the pack's ▾:\n$help", "▾" in help)
    }
}
