package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Audit ultra round 12, T12-18 (the rest, after GUIDE-4): « Sur la grille des notes, même en police 130 %, je vois toute
 * la grille au-dessus de la barre du Guide ». The roll's height follows the box the page has (it was 380 dp on any phone).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T12GridAboveGuideTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun gridWhole(lang: Lang, scale: Float) {
        h.start(simple = true, scale = scale, lang = lang)
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached { !h.vm.guide.ui.value.loading })
        shell.idle(300)
        shell.tap("tab_simple_Clavier")
        shell.idle(600)
        shell.tap("mode_notes")
        assertTrue("the notes' grid shows", shell.reached(5_000) { shell.has("roll_view") })
        shell.idle(600)
        compose.onNodeWithTag("roll_view", useUnmergedTree = true).performScrollTo()
        shell.idle(600)
        assertTrue("the Guide is on screen", shell.has("guide_bar"))
        val bar: Rect? = listOfNotNull(shell.bounds("guide_panel") ?: shell.bounds("guide_bar"), shell.bounds("thumb_bar")).minByOrNull { it.top }
        val cut = shell.nodes().filter { Tour6Shell.tagOf(it) == "roll_view" }.filter { n ->
            val whole = Tour6Shell.whole(n)
            n.boundsInRoot.height < whole.height - 1f || (bar != null && whole.bottom > bar.top + 1f)
        }.map { Tour6Shell.name(it) + " laid out at " + Tour6Shell.whole(it) + ", the Guide from " + bar?.top }
        assertTrue("the notes' grid cut or under the Guide ($lang, ${scale * 100} %):\n" + cut.joinToString("\n"), cut.isEmpty())
    }

    @Test fun gridWholeAt130() = gridWhole(Lang.FR, 1.3f)
    @Test fun gridWholeInItalianAt130() = gridWhole(Lang.IT, 1.3f)
    @Test fun gridWholeInDutchAt130() = gridWhole(Lang.NL, 1.3f)
}
