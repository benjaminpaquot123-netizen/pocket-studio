package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-65: a tutorial screen shown again in each language and text size, and what is read on it. */
internal abstract class P65Screen {
    @get:Rule
    val compose = createComposeRule()

    private var lang by mutableStateOf(Lang.FR)
    private var font by mutableStateOf(1f)
    private var shown by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var turn by mutableStateOf(0)

    @After
    fun tidy() { TutoHints.reset(); I18n.lang = Lang.FR }

    protected fun show(l: Lang = Lang.FR, f: Float = 1f, content: @Composable () -> Unit) {
        val first = shown == null
        I18n.lang = l
        lang = l; font = f; shown = content; turn++
        if (first) compose.setContent {
            key(turn, lang, font) {
                val d = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(d.density, font),
                    LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) { PocketStudioTheme { Box(Modifier.fillMaxSize()) { shown!!() } } }
            }
        }
        compose.waitForIdle()
    }

    protected fun nodes(tag: String): List<SemanticsNode> = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
    protected fun SemanticsNode.words(): String = config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
    protected fun texts(): List<SemanticsNode> = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
    protected fun layouts(): List<TextLayoutResult> = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().flatMap { n ->
        mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }
    }

    protected fun ui(style: String, level: TutoLevel, pick: (TutoStep) -> Boolean): TutoUi {
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val c = chapters.indexOfFirst { it.steps.any(pick) }
        val i = chapters[c].steps.indexOfFirst(pick)
        return TutoUi(TutoProgress(style, level, current = chapters[c].steps[i].id), chapters, c, i)
    }
}

/** S-tuto2-2: « La ligne de la grille dit toujours quoi faire, jamais le seul nom du pad. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P65GridLineTest : P65Screen() {
    @Test
    fun theLineNeverSaysOnlyThePad() {
        val wrong = ArrayList<String>()
        val french = HashSet<String>()
        for (l in Lang.entries) for (f in listOf(1f, 2f)) {
            show(l, f) { Box(Modifier.width(296.dp)) { TutoGridLine(bar = 0, bars = 4, pad = "Kick", here = 0, elsewhere = null, go = {}, copy = null) } }
            val said = nodes("tuto_grid_status").single().words()
            val rest = said.removePrefix("Kick").removePrefix(" · ").trim()
            if (l == Lang.FR) french += rest
            if (rest.isEmpty() || (l != Lang.FR && rest in french)) wrong += "$l at $f: « $said »"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    private fun steps(): List<Pair<String, TutoStep>> = TutoCourse.STYLES.flatMap { s -> TutoLevel.entries.flatMap { l -> TutoCourse.of(s)!!.chaptersFor(l).flatMap { c -> c.steps.map { s to it } } } }

    /**
     * Fresh review of the lot: « lofi » Pro, snare_late, asks a long press on each hit of the snare, and « disco », fill, one on
     * the last hit. These steps have no dotted cell: the line right over the hits said « Rien à toucher ici ».
     */
    @Test
    fun theLineNeverDeniesTheHitsTheStepAsksFor() {
        val onHits = steps().filter { (_, step) -> step.spot == "rhythm.pattern" && Regex("^(offset:|triplet:|fill)").containsMatchIn(step.check) }
        assertTrue("steps on hits without a dotted cell: ${onHits.size}", onHits.size >= 10)
        val wrong = ArrayList<String>()
        for (pad in listOf("Caisse", "Charley")) {
            show { Box(Modifier.width(296.dp)) { TutoGridLine(bar = 0, bars = 4, pad = pad, here = 0, elsewhere = null, go = {}, copy = null) } }
            val said = nodes("tuto_grid_status").single().words()
            if (said != "$pad · Suis la consigne du tuto.") wrong += "« $said », with ${onHits.first().first} ${onHits.first().second.id} asking for a touch there"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** Second fresh review: the Japanese line said « go on to the instruction », as if the step were elsewhere. */
    @Test
    fun theJapaneseLineSaysToFollowTheStep() {
        I18n.lang = Lang.JA
        val said = I18n.t("Suis la consigne du tuto.")
        assertTrue(said, "指示に従" in said && "進" !in said)
    }

    /** The German catalogue says « der Clap » nearly everywhere (two sentences of tuto_rep3.json aside): the lot's sentences say it too. */
    @Test
    fun theGermanClapKeepsItsGender() {
        val keys = steps().map { it.second.text }.filter { "clap" in it && Regex("^Écoute (la Montée|le Drop 2)").containsMatchIn(it) }.toSet()
        assertTrue("sentences with a clap: ${keys.size}", keys.isNotEmpty())
        I18n.lang = Lang.DE
        val wrong = keys.map { I18n.t(it) }.filter { Regex("\\bdie Clap\\b").containsMatchIn(it) }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
