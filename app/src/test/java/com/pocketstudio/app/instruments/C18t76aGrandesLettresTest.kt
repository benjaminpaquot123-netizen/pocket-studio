package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-76A: on a small phone in big letters, the real instruments' new lines cut no word in two. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], fontScale = 2f, qualifiers = "w360dp-h1900dp-320dpi")
class C18t76aGrandesLettresTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(state: RealState) {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.padding(12.dp)) {
                    NeonCard {
                        RealInstruments(RealInstrumentsUi(listOf(RealInstrumentItem(MultiInstruments.KNOWN[0], state, false)), retry = {}))
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    /** The words a line break cuts in two. */
    private fun cut(node: SemanticsNodeInteraction): List<String> {
        val out = mutableListOf<TextLayoutResult>()
        node.fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!(out)
        val l = out.single()
        val s = l.layoutInput.text.text
        return (0 until l.lineCount - 1).map { l.getLineEnd(it) }.filter { s[it - 1].isLetter() && s[it].isLetter() }.map { s.substring(0, it) }
    }

    @Test
    fun theOfflineLineCutsNoWord() {
        show(RealState.Offline)
        assertEquals(emptyList<String>(), cut(compose.onNodeWithText("Il faut une connexion", substring = true, useUnmergedTree = true)))
    }

    @Test
    fun theDownloadUnderWayCutsNoWord() {
        show(RealState.Downloading(0.42f))
        assertEquals(emptyList<String>(), cut(compose.onNodeWithText("42 %", substring = true, useUnmergedTree = true)))
    }
}
