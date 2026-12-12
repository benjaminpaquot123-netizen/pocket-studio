package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 9, T37: the tuto's « Je le fais » read as « I do it myself » while the app does it; the button says where it
 * takes the user instead (« Y aller »), in French, English, German and Spanish, whole on a phone at 200 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour9TutoDoLabelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theDoButtonSaysWhereItTakesTheUserWholeAt200OnAPhone() = check(listOf(1f, 2f))

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun theDoButtonSaysWhereItTakesTheUserOnATablet() = check(listOf(1f, 1.3f))

    private fun check(scales: List<Float>) {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
        val places = chapters.indices.flatMap { c -> chapters[c].steps.indices.map { c to it } }
        val old = mapOf(Lang.FR to "Je le fais", Lang.EN to "I'll do it", Lang.DE to "Ich mach's", Lang.ES to "Lo hago yo")
        val new = mapOf(Lang.FR to "Y aller", Lang.EN to "Take me there", Lang.DE to "Bring mich hin", Lang.ES to "Llévame")
        var lang by mutableStateOf(Lang.FR)
        var scale by mutableStateOf(1f)
        var at by mutableStateOf(places.first())
        compose.setContent {
            val d = LocalDensity.current
            key(lang, scale, at) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    val (c, i) = at
                    val ui = TutoUi(TutoProgress("techno", TutoLevel.Facile, current = chapters[c].steps[i].id), chapters, c, i)
                    PocketStudioTheme { TutoPanel(ui, canShow = true, actions = TutoActions(), reducedMotion = true) }
                }
            }
        }
        val width = compose.onAllNodes(hasTestTag("tuto_panel"), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot.right
        val bad = ArrayList<String>()
        var seen = 0
        for (l in old.keys) for (s in scales) for (p in places) {
            I18n.lang = l
            lang = l
            scale = s
            at = p
            compose.waitForIdle()
            val button = compose.onAllNodes(hasTestTag("tuto_do")).fetchSemanticsNodes().firstOrNull() ?: continue
            seen++
            val where = "${l.code} ${(s * 100).toInt()} % ${chapters[p.first].steps[p.second].id}"
            val said = button.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }.trim()
            if (old.getValue(l) in said) bad += "$where: still « $said »"
            if (said != new.getValue(l)) bad += "$where: « $said », not « ${new.getValue(l)} »"
            val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag("tuto_do")), useUnmergedTree = true).fetchSemanticsNodes()
                .filter { it.config.getOrNull(SemanticsProperties.Text) != null }
            for (t in texts) {
                val layouts = ArrayList<TextLayoutResult>()
                t.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
                for (r in layouts) {
                    val str = r.layoutInput.text.text
                    // Cut: taller than its box, a line wider than it (+1 px of rounding), or a word broken across lines.
                    val wide = (0 until r.lineCount).any { r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1f }
                    val broken = (0 until r.lineCount - 1).any { val e = r.getLineEnd(it); e in 1 until str.length && str[e - 1] != ' ' && str[e] != ' ' }
                    if (r.didOverflowHeight || wide || broken) bad += "$where: « $said » cut (${r.lineCount} lines, ${r.size})"
                }
            }
            if (button.boundsInRoot.right > width + 0.5f) bad += "$where: the button goes past the panel"
            break
        }
        assertEquals("one step with the button per language and size", old.size * scales.size, seen)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
