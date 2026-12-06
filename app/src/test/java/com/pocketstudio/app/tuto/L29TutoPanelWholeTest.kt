package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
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
 * L29-TUTO-3, TUTOB-29 (tours 9/10 seats: the step's words, « Je le fais », « Créer la partie … » and « Lire la suite »
 * cut on the Rythme, Clavier, Morceau and Structure screens): « Quand je lis le panneau du tuto, je vois chaque phrase et
 * chaque bouton en entier. » Every step of three courses, Facile and Pro, its first button as played, in French and in
 * German (the longest words), at 130 %: nothing in the panel ends cut.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L29TutoPanelWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private var ui by mutableStateOf<TutoUi?>(null)
    private var lang by mutableStateOf(Lang.FR)
    private val scale = 1.3f

    private fun show() = compose.setContent {
        val d = LocalDensity.current
        val u = ui ?: return@setContent
        key(lang, u) {
            CompositionLocalProvider(
                LocalDensity provides Density(d.density, scale),
                LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth().testTag("work"))
                        TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true, ceiling = 420.dp)
                        Box(Modifier.fillMaxWidth().height(56.dp))
                    }
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun everyStepsWordsAndButtonsAreWhole() {
        val wrong = ArrayList<String>()
        var seen = 0
        ui = TutoUi(TutoProgress("techno", TutoLevel.Facile), TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile), 0, 0)
        show()
        val density = compose.onAllNodes(hasTestTag("work")).fetchSemanticsNodes().first().layoutInfo.density.density
        for (style in listOf("techno", "acid_techno", "house")) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            var p = target.blank()
            for ((c, chapter) in chapters.withIndex()) for ((i, s) in chapter.steps.withIndex()) {
                val need: TutoNeed? = TutoChecks.need(s, p, target)
                for (l in listOf(Lang.FR, Lang.DE)) {
                    I18n.lang = l
                    lang = l
                    ui = TutoUi(TutoProgress(style, level, current = s.id), chapters, c, i, need = need)
                    compose.waitForIdle()
                    seen++
                    val inPanel = compose.onAllNodes(hasAnyAncestor(hasTestTag("tuto_panel")), useUnmergedTree = true).fetchSemanticsNodes()
                        .flatMap { n -> n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }.orEmpty().map { it.text } }
                        .toSet()
                    LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT))
                        .filter { f -> inPanel.any { t -> t.isNotBlank() && (f.what.contains(t.take(20)) || t.contains(f.what.take(20))) } }
                        .forEach { wrong += "$style ${level.name} ${s.id} ${l.code}: $it" }
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
        }
        assertTrue("only $seen panels read", seen > 200)
        assertTrue("${wrong.size} cut:\n" + wrong.distinct().take(40).joinToString("\n"), wrong.isEmpty())
    }
}
