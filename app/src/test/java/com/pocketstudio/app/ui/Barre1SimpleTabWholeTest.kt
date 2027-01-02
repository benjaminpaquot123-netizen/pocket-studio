package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-1, SEA-30: in Simple the « Mon morceau » tab (and its neighbours) reads whole at 100 % and 130 % on a
 * small phone (nothing ellipsized, nothing cut, no word split). The project's title is kept by Tour11TopBarNameTest.
 */
@RunWith(RobolectricTestRunner::class)
class Barre1SimpleTabWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test @Config(qualifiers = "w320dp-h700dp-xhdpi", fontScale = 1f)
    fun smallPhoneAt100() = check()

    @Test @Config(qualifiers = "w320dp-h700dp-xhdpi", fontScale = 1.3f)
    fun smallPhoneAt130() = check()

    @Test @Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 1.3f)
    fun usualPhoneAt130() = check()

    private fun check() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    SpaceBar(SimpleTab.entries.map { t -> NavEntry(t.name, t.label, t.hint, t.icon, t == SimpleTab.Morceau) {} })
                }
            }
        }
        compose.waitForIdle()
        val problems = ArrayList<String>()
        for (t in SimpleTab.entries) {
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_${t.name}")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            var read = false
            for (n in nodes) {
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                val l = results.firstOrNull() ?: continue
                read = true
                val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
                if (l.hasVisualOverflow || l.isLineEllipsized(l.lineCount - 1)) problems += "« $text » cut"
                for (i in 0 until l.lineCount - 1) {
                    val end = l.getLineEnd(i)
                    if (end in 1 until text.length && text[end - 1] != ' ' && text[end] != ' ') problems += "« $text » split inside a word"
                }
            }
            if (!read) problems += "tab ${t.label} shows no name"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
