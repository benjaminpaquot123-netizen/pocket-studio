package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 11, lot R, mo30-C9 (« Le texte du "Coup 9" tient dans sa feuille », « la feuille descend jusqu'en bas »): on a
 * 360 dp phone at 130 %, a rolled hit's whole sheet is in sight (none of it cut at its edge or below it), short of the
 * screen's bottom.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RHitSheetFitsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private fun check(lang: Lang) {
        RuntimeEnvironment.setFontScale(1.3f)
        I18n.lang = lang
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.selectPad(1)
        if (vm.project.value.drums.lanes[1].hits[8] == null) vm.toggleStep(8)
        vm.setRoll(8, 4, 0)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                RhythmScreen(
                    p, t, { LiveUi() }, canUndo = true, canRedo = false,
                    actions = RhythmActions(toggleStep = vm::toggleStep, selectPad = vm::selectPad, setRoll = vm::setRoll),
                )
            }
        }
        compose.onNodeWithTag("step_8").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        val sheet = compose.onNodeWithTag("roll_menu", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val texts = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag("roll_menu")),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        val bad = mutableListOf<String>()
        for (n in texts) {
            val layouts = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val r = layouts.firstOrNull() ?: continue
            val text = r.layoutInput.text.text
            val b = n.boundsInRoot
            val cut = (0 until r.lineCount).any { r.isLineEllipsized(it) } || r.didOverflowHeight
            val out = b.left < sheet.left - 0.5f || b.right > sheet.right + 0.5f || b.bottom > sheet.bottom + 0.5f || b.top < sheet.top - 0.5f
                        if (cut || out) bad += "« $text » cut=$cut out=$out $b in $sheet"
        }
        val range = compose.onAllNodes(SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) and
                (hasTestTag("roll_menu") or hasAnyAncestor(hasTestTag("roll_menu"))), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.config[androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange].maxValue() }
        println("SHEET ${lang.code} $sheet texts=${texts.size} hidden=$range")
        assertTrue("${lang.code}: texts cut in the Coup 9 sheet: $bad", bad.isEmpty())
        // The whole sheet in sight: nothing left below its edge to scroll to, and it stops short of the screen's bottom.
        assertTrue("${lang.code}: the sheet hides $range px below its edge", range.all { it == 0f })
        val screen = app.resources.displayMetrics.heightPixels.toFloat()
        assertTrue("${lang.code}: the sheet goes down to the screen's bottom: $sheet on $screen", sheet.bottom < screen - 16f * app.resources.displayMetrics.density)
    }

    @Test fun frenchAt130() = check(Lang.FR)

    @Test fun dutchAt130() = check(Lang.NL)
}
