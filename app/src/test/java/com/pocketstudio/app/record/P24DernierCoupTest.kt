package com.pocketstudio.app.record

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.splitsAWord
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-24, V2-358: « Pendant une prise, je lis sous ↶ ce qu'il enlève : le dernier coup. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P24DernierCoupTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private var font by mutableStateOf(1f)
    private var lang by mutableStateOf(Lang.FR)
    private var bar by mutableStateOf(RecordBarUi(null, "Enregistrer"))
    private var undone = 0

    private fun show() = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
            PocketStudioTheme { key(font, lang) { Column(Modifier.width(336.dp)) { RecordBar(bar, RecordBarActions(undoLast = { undone++ })) } } }
        }
    }

    private fun take(source: TakeSource, notes: Int = 0, hits: Int = 0) =
        RecordBarUi(NoteTakeUi(source, TakePhase.RECORDING, notes = notes, hits = hits), "Enregistrer", canUndoLast = notes + hits > 0, counter = { "Couplet · mes. 1/4" })

    private fun check(size: Float) {
        font = size
        show()
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for ((source, french) in listOf(TakeSource.PADS to "Dernier coup", TakeSource.KEYS to "Dernière note")) {
            I18n.lang = l
            lang = l
            bar = if (source == TakeSource.PADS) take(source, hits = 12) else take(source, notes = 12)
            compose.waitForIdle()
            val word = tr(french)
            if (l != Lang.FR && word == french) wrong += "$l: « $french » not translated"
            val nodes = compose.onAllNodes(hasText(word), useUnmergedTree = true).fetchSemanticsNodes()
            if (nodes.size != 1) { wrong += "$l, $source: « $word » there ${nodes.size} times"; continue }
            val laid = ArrayList<TextLayoutResult>().also { nodes[0].config[SemanticsActions.GetTextLayoutResult].action!!(it) }.single()
            val button = compose.onNodeWithTag("record_undo_last", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            if (laid.multiParagraph.didExceedMaxLines || laid.multiParagraph.height > laid.size.height + 1f || splitsAWord(laid, word) ||
                laid.isLineEllipsized(laid.lineCount - 1) || laid.getLineEnd(laid.lineCount - 1) < word.length) wrong += "$l, $source: « $word » is cut"
            if (nodes[0].boundsInRoot.let { it.left < button.left - 1 || it.right > button.right + 1 || it.bottom > button.bottom + 1 }) wrong += "$l, $source: « $word » leaves its button"
            val stop = compose.onNodeWithTag("record_stop", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            if (button.overlaps(stop)) wrong += "$l, $source: under « Arrêter »"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun theArrowSaysWhatItTakesAway() = check(1f)

    @Test
    fun theArrowSaysWhatItTakesAwayInBigText() = check(1.3f)

    @Test
    fun theArrowSaysWhatItTakesAwayInHugeText() = check(2f)

    /** TalkBack says the same thing as the words: a hit on the pads, a note on the keyboard. */
    @Test
    fun theArrowIsReadAloudWithWhatItTakesAway() {
        show()
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for ((source, french) in listOf(TakeSource.PADS to "Annuler le dernier coup joué", TakeSource.KEYS to "Annuler la dernière note jouée")) {
            I18n.lang = l
            lang = l
            bar = if (source == TakeSource.PADS) take(source, hits = 2) else take(source, notes = 2)
            compose.waitForIdle()
            val said = compose.onNodeWithTag("record_undo_last").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()
            if (said != tr(french) || l != Lang.FR && said == french) wrong += "$l, $source: « $said »"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun control_aTouchTakesTheLastOneAway() {
        show()
        bar = take(TakeSource.PADS, hits = 3)
        compose.waitForIdle()
        compose.onNodeWithTag("record_undo_last").performClick()
        assertEquals(1, undone)
    }
}
