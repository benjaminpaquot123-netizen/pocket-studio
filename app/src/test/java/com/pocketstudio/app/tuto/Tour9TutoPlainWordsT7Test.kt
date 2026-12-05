package com.pocketstudio.app.tuto

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.PlainWords
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (T7): in the Mode simple, « kit », « vélocité », « LUFS » and « streaming » stood bare
 * under the steps (no plain line), and the plain lines folded for room never came back once « Lire la suite » unfolded
 * the whole instruction. « Chaque mot du métier d'une étape a sa ligne simple, et Lire la suite la montre. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour9TutoPlainWordsT7Test {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(simpleMode = false) }
    }

    @Test
    fun theFourWordsHaveTheirPlainLineInEveryLanguage() {
        val used = listOf(
            "Le kit du style est sur tes pads." to "Kit",
            "Baisse la vélocité des charleys." to "Vélocité",
            "Vise −14 LUFS." to "LUFS",
            "Comme la musique en streaming." to "Streaming",
        )
        val missing = used.filter { (text, word) -> PlainWords.of(text).none { it.startsWith("$word :") } }.map { it.second }
        val lines = PlainWords.of(used.joinToString(" ") { it.first }).filter { l -> used.any { l.startsWith(it.second + " :") } }
        val untranslated = lines.flatMap { line -> (Lang.entries - Lang.FR).filter { I18n.table(it)[line] == null }.map { "${it.code}: $line" } }
        assertTrue("no plain line for: $missing\n" + untranslated.joinToString("\n"), missing.isEmpty() && untranslated.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun readMoreBringsTheFoldedPlainLinesBack() {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(simpleMode = true) }
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        val places = chapters.flatMapIndexed { c, ch -> ch.steps.indices.filter { ch.steps[it].id != "ready" }.map { c to it } }
        var at by mutableStateOf(places.first())
        compose.setContent {
            val d = LocalDensity.current
            key(at) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) {
                    val (c, i) = at
                    val shown = TutoUi(TutoProgress(style, TutoLevel.Facile, current = chapters[c].steps[i].id), chapters, c, i)
                    PocketStudioTheme {
                        // No kit card: since T15 it shows on its first step only; under it the lines stay folded (TutoBigFontTest).
                        TutoPanel(shown, canShow = true, actions = TutoActions(), reducedMotion = true, map = tutoMap(style))
                    }
                }
            }
        }
        fun node(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
        val wrong = ArrayList<String>()
        var folded = 0
        for (p in places) {
            at = p
            compose.waitForIdle()
            val step = chapters[p.first].steps[p.second]
            if (PlainWords.of(step.text).isEmpty()) continue
            val more = node("tuto_text_more")?.takeIf { it.boundsInRoot.height > 0f } ?: continue
            if (node("wizard_plain_words") != null) continue
            folded++
            compose.onAllNodes(hasTestTag("tuto_text_more"), useUnmergedTree = true)[0].performClick()
            compose.waitForIdle()
            val ex = node("wizard_plain_words")
            if (node("tuto_text_less") == null) { wrong += "${step.id}: « Lire la suite » touched, nothing unfolded"; continue }
            if (ex == null || ex.size.height == 0) wrong += "${step.id}: « Lire la suite » touched (${more.boundsInRoot}), the plain lines stay folded"
        }
        assertTrue("T7:\n" + wrong.joinToString("\n"), wrong.isEmpty())
        assertTrue("no step with its plain lines folded: nothing tested", folded > 0)
    }
}
