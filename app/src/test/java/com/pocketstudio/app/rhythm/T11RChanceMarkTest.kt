package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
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
 * Tour 11, lot R, A4-L2 (« "50 %" tient sur une ligne dans une case de pas », « se lit et dit ce qu'il règle »): on a
 * 360 dp phone at 130 %, a hit that plays one time in two shows « 50 % » on one line inside its cell, and the cell
 * says it is its chance to play.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RChanceMarkTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private fun check(lang: Lang, word: String) {
        RuntimeEnvironment.setFontScale(1.3f)
        I18n.lang = lang
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.selectPad(1)
        if (vm.project.value.drums.lanes[1].hits[2] == null) vm.toggleStep(2)
        vm.setHitChance(2, 50)
        assertTrue("the hit plays one time in two", vm.project.value.drums.lanes[1].hits[2]?.chance == 50)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                RhythmScreen(p, t, { LiveUi() }, canUndo = true, canRedo = false, actions = RhythmActions())
            }
        }
        compose.onNodeWithTag("step_2").performScrollTo()
        compose.waitForIdle()
        val cell = compose.onNodeWithTag("step_2").fetchSemanticsNode()
        val mark = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag("step_2")),
            useUnmergedTree = true,
        ).fetchSemanticsNodes().mapNotNull { n ->
            val layouts = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            layouts.firstOrNull()?.takeIf { it.layoutInput.text.text.contains("50") }?.let { n to it }
        }.single()
        val (node, r) = mark
        val b = node.boundsInRoot
        val inCell = b.left >= cell.boundsInRoot.left - 0.5f && b.right <= cell.boundsInRoot.right + 0.5f
        println("MARK ${lang.code} « ${r.layoutInput.text.text} » lines=${r.lineCount} $b in ${cell.boundsInRoot}")
        assertTrue("${lang.code}: « ${r.layoutInput.text.text} » on ${r.lineCount} lines", r.lineCount == 1 && !r.isLineEllipsized(0))
        assertTrue("${lang.code}: the mark spills out of its cell: $b in ${cell.boundsInRoot}", inCell)
        val said = cell.config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
        assertTrue("${lang.code}: the cell does not say what 50 % sets: « $said »", said.contains(word, ignoreCase = true) && said.contains("50"))
    }

    @Test fun frenchAt130() = check(Lang.FR, "chance")

    @Test fun dutchAt130() = check(Lang.NL, "kans")
}
