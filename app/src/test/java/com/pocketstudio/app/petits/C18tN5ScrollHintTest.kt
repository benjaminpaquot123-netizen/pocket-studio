package com.pocketstudio.app.petits

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ScrollHintBox
import com.pocketstudio.ui.rememberScrollHint
import com.pocketstudio.ui.scrollHintItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-N5, V1-268: « Le compte des restants correspond au « 1/11 » affiché. » One thing in view out of eleven: ten remain. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tN5ScrollHintTest {
    @get:Rule
    val compose = createComposeRule()

    private fun words(): String? = compose.onAllNodesWithTag("scroll_hint_words", useUnmergedTree = true).fetchSemanticsNodes(false)
        .firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }

    @Test
    fun theChipSaysWhatRemainsOutOfEleven() {
        val scroll = ScrollState(0)
        compose.setContent {
            PocketStudioTheme {
                val hint = rememberScrollHint(scroll)
                ScrollHintBox(hint, Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                        repeat(11) { Box(Modifier.fillMaxWidth().height(600.dp).scrollHintItem(hint)) }
                    }
                }
            }
        }
        compose.waitForIdle()
        for (shown in 1..11) {
            val top = with(compose.density) { 600.dp.roundToPx() } * (shown - 1)
            compose.runOnIdle { runBlocking { scroll.scrollTo(top) } }
            compose.waitForIdle()
            assertEquals("$shown/11", when (val left = 11 - shown) { 0 -> null; 1 -> "↓ 1 autre"; else -> "↓ $left autres" }, words())
        }
    }
}
