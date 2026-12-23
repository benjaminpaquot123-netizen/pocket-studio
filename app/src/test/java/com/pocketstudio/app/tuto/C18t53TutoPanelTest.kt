package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-53: the panel's own words (the end, « Copier », the tempo handed over, the strips counted, « Bravo »). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class C18t53TutoPanelTest {
    @get:Rule
    val compose = createComposeRule()

    private var lang by mutableStateOf(Lang.FR)
    private var font by mutableStateOf(1f)
    private var shown by mutableStateOf<TutoUi?>(null)
    private var roomDp by mutableStateOf(700)

    @After
    fun end() {
        TutoHints.reset()
        I18n.lang = Lang.FR
    }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
    private fun texts(): List<SemanticsNode> = compose.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.Text) and hasAnyAncestor(hasTestTag("tuto_panel")), useUnmergedTree = true).fetchSemanticsNodes()
    private fun said(n: SemanticsNode) = n.config[SemanticsProperties.Text].joinToString { it.text }
    private fun said(tag: String) = nodes(tag).flatMap { listOf(it) + it.children }.filter { it.config.contains(SemanticsProperties.Text) }.joinToString { said(it) }

    private fun ui(style: String, level: TutoLevel, pick: (com.pocketstudio.model.tuto.TutoStep) -> Boolean): TutoUi {
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val c = chapters.indexOfFirst { ch -> ch.steps.any(pick) }
        val i = chapters[c].steps.indexOfFirst(pick)
        return TutoUi(TutoProgress(style, level, current = chapters[c].steps[i].id), chapters, c, i)
    }

    private fun show(u: TutoUi) {
        val first = shown == null
        shown = u
        if (first) compose.setContent {
            val d = LocalDensity.current
            key(lang, font) {
                I18n.lang = lang
                CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                    PocketStudioTheme { shown?.let { TutoPanel(it, canShow = true, actions = TutoActions(), reducedMotion = true, ceiling = roomDp.dp - TUTO_SCREEN_LEAST, room = roomDp.dp) } }
                }
            }
        }
        compose.waitForIdle()
    }

    /** V1-264 « Il reste 45 étapes : la fin du tuto écrit combien, au lieu de « Presque fini ». » */
    @Test
    fun theEndSaysHowManyStepsAreLeft() {
        show(ui("techno", TutoLevel.Facile) { true }.copy(atEnd = true))
        val left = shown!!.left.size
        assertTrue("many steps left: $left", left > 40)
        val all = texts().map(::said)
        assertEquals("« Presque fini » said with $left steps left", emptyList<String>(), all.filter { "Presque fini" in it })
        assertTrue("$all", "Il te reste $left étapes" in all.first { "Facile" in it })
        assertTrue("$all", "Il te reste $left étapes" in said("tuto_left_count"))
    }

    /** V1-257 « Je pose les 4 notes : la consigne passe à « Copier ». » (the grid's or the roll's own button in sight, or not) */
    @Test
    fun theMotifWrittenTheWordsAskForCopy() {
        val u = ui("techno", TutoLevel.Facile) { it.check == "notes:bass" }.copy(need = TutoNeed.Copy("bass"))
        for (level in TutoLevel.entries) for (open in listOf(true, false)) for ((name, grid, roll) in listOf(
            Triple("Copier sur les mesures suivantes", false, false), Triple("Copier sur les mesures suivantes", true, false), Triple("Copier", false, true),
        )) {
            TutoHints.copyInSight = if (grid || roll) 1 else 0
            TutoHints.rollInSight = roll
            show(u.copy(progress = u.progress.copy(level = level), open = open))
            val all = texts().map(::said)
            // Folded, the panel's own button stands in the line's place when no screen's button is in sight.
            if (open || grid || roll) assertTrue("$level open=$open grid=$grid roll=$roll: $all", "À toi : touche « $name »." in all)
            else assertTrue("$all", all.any { "Copier sur les mesures suivantes" in it })
        }
    }

    /** V1-199 « « Montre-moi » finit sur le tempo : un message dit « À toi : règle-le maintenant ». » */
    @Test
    fun theTempoHandedOverNamesWhatToSet() {
        show(ui("house", TutoLevel.Facile) { it.check == "tempo" }.copy(demo = TutoDemoPhase.FADING))
        assertEquals("À toi : règle-le maintenant.", said("tuto_demo_caption"))
        show(ui("house", TutoLevel.Facile) { it.check == "tempo" }.copy(demo = TutoDemoPhase.FADING, open = false))
        assertTrue("folded: ${texts().map(::said)}", texts().any { said(it) == "À toi : règle-le maintenant." })
        show(ui("house", TutoLevel.Facile) { it.check.startsWith("lane:") }.copy(demo = TutoDemoPhase.FADING))
        assertEquals("another step's words stay", "Voilà ! À toi maintenant.", said("tuto_demo_caption"))
    }

    /** V1-267 « Je finis la première piste : la leçon écrit « 1 piste sur 2 ». » (the panel folded, as while one works) */
    @Test
    fun theStripsDoneAreCountedOnTheFoldedLine() {
        val u = ui("techno", TutoLevel.Pro) { it.check.startsWith("send:") }.copy(open = false, note = "1 piste sur 2")
        show(u)
        assertTrue("folded: ${texts().map(::said)}", said("tuto_folded_text").startsWith("1 piste sur 2"))
    }

    /** The lines of [n] half in sight: cut by what scrolls or by the panel's edge. */
    private fun halfLines(n: SemanticsNode): List<String> {
        val t = mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.firstOrNull() ?: return emptyList()
        val y = n.positionInRoot.y
        val seen = n.boundsInRoot
        if (seen.height <= 0f) return emptyList()
        return (0 until t.lineCount).filter { l ->
            val top = y + t.getLineTop(l); val bottom = y + t.getLineBottom(l)
            top < seen.bottom - 1.5f && bottom > seen.bottom + 1.5f
        }.map { l -> "« ${said(n).substring(t.getLineStart(l), t.getLineEnd(l)).trim()} » cut (${seen.bottom - y - t.getLineTop(l)} of ${t.getLineBottom(l) - t.getLineTop(l)} px)" }
    }

    /** V1-261 « Dans l'encadré du Bravo, la dernière ligne visible se lit en entier. » */
    @Test
    fun bravosLastLineInSightIsWhole() {
        val faults = LinkedHashSet<String>()
        var scrolled = 0
        val step = ui("techno", TutoLevel.Facile) { it.id == "make_intro" }
        val done = step.copy(progress = step.progress.copy(done = setOf(step.current.id)), bravo = true,
            made = "Partie « Intro » créée (copie du Groove) : sans Clap, Basse, Accords, Mélodie, Cymbale. Dedans : Kick, Charley, Charley ouvert, Rim, Rumble. Touche « Étape suivante » quand tu veux.",
            note = "« Pont » est en trop au début du morceau : touche son ⋮, puis « Retirer la partie du morceau ».")
        for (f in listOf(1f, 1.3f, 1.6f, 2f)) for (r in 340..700 step 30) {
            font = f; roomDp = r
            show(done)
            compose.waitForIdle()
            if (nodes("tuto_text_more").isNotEmpty()) scrolled++
            texts().flatMap(::halfLines).forEach { faults += "$f room $r: $it" }
        }
        assertTrue("« Bravo » is longer than its room somewhere", scrolled > 0)
        assertEquals("${faults.size} lines", emptyList<String>(), faults.take(6))
        assertFalse(faults.any())
    }
}
