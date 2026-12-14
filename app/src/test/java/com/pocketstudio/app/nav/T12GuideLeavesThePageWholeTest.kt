package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Audit ultra round 12, T12-18 (fr, « Guida », « Gids », 130 %): « Je vois tout l'écran au-dessus de la barre du Guide :
 * grille des notes entière, boutons des pads entiers ». Testers saw the pads cut by the Guide's bar at 130 % and the notes'
 * grid laid out under it. Read here as a finger meets them: each pad whole in view and above the bar, the grid as well.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T12GuideLeavesThePageWholeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun start(lang: Lang, scale: Float) {
        h.start(simple = true, scale = scale, lang = lang)
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached { !h.vm.guide.ui.value.loading })
        shell.idle(300)
    }

    /** What of [tag]'s nodes is cut (in view less than laid out) or laid out under the Guide's bar. */
    private fun cutOrUnder(prefix: String): List<String> {
        // The Guide's line, or the thumb's bar when the Guide is folded in it as a pill.
        val bar: Rect? = listOfNotNull(shell.bounds("guide_panel") ?: shell.bounds("guide_bar"), shell.bounds("thumb_bar")).minByOrNull { it.top }
        return shell.nodes().filter { Tour6Shell.tagOf(it)?.let { t -> t == prefix || Regex(Regex.escape(prefix) + "_\\d+").matches(t) } == true }
            .filter { n ->
                val whole = Tour6Shell.whole(n)
                n.boundsInRoot.height < whole.height - 1f || (bar != null && whole.bottom > bar.top + 1f)
            }
            .map { Tour6Shell.name(it) + " laid out at " + Tour6Shell.whole(it) + ", the Guide from " + bar?.top }
    }

    private fun padsWhole(lang: Lang, scale: Float) {
        start(lang, scale)
        shell.tap("tab_simple_Rythme")
        assertTrue("the pads show", shell.reached(5_000) { shell.has("pad_0") })
        shell.idle(600)
        assertTrue("the Guide is on screen", shell.has("guide_bar"))
        val cut = cutOrUnder("pad")
        assertTrue("pads cut or under the Guide ($lang, ${scale * 100} %):\n" + cut.joinToString("\n"), cut.isEmpty())
    }

    private fun gridWhole(lang: Lang, scale: Float) {
        start(lang, scale)
        shell.tap("tab_simple_Clavier")
        shell.idle(600)
        shell.tap("mode_notes")
        assertTrue("the notes' grid shows", shell.reached(5_000) { shell.has("roll_view") })
        shell.idle(600)
        // The page brought to the grid, as a finger would scroll it there.
        compose.onNodeWithTag("roll_view", useUnmergedTree = true).performScrollTo()
        shell.idle(600)
        assertTrue("the Guide is on screen", shell.has("guide_bar"))
        val cut = cutOrUnder("roll_view")
        assertTrue("the notes' grid cut or under the Guide ($lang, ${scale * 100} %):\n" + cut.joinToString("\n"), cut.isEmpty())
    }

    @Test fun padsWholeAt130() = padsWhole(Lang.FR, 1.3f)
    @Test fun padsWholeInItalianAt130() = padsWhole(Lang.IT, 1.3f)
    @Test fun padsWholeInDutchAt130() = padsWhole(Lang.NL, 1.3f)
    @Test fun gridWhole() = gridWhole(Lang.FR, 1f)
    @Test fun gridWholeInItalian() = gridWhole(Lang.IT, 1f)
    @Test fun gridWholeInDutch() = gridWhole(Lang.NL, 1f)
    // At 130 % the grid's own height (SynthScreen.kt's rollHeight, 380 dp on a phone) is taller than the page's box with
    // no thumb's bar at all: out of this lot's files, sent back to the chef (GUIDE-4, « bloqué » part).
}
