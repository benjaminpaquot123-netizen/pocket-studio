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
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-N3, V1-126: the figure that counts in is named, « Décompte », in both shapes of the take's bar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tN3DecompteTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private var font by mutableStateOf(1f)
    private var lang by mutableStateOf(Lang.FR)
    private var take by mutableStateOf<NoteTakeUi?>(null)

    private fun show() = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
            PocketStudioTheme {
                key(font, lang) {
                    Column(Modifier.width(336.dp)) { RecordBar(RecordBarUi(take, "Enregistrer", counter = { "Couplet · mes. 1/4" }), RecordBarActions()) }
                }
            }
        }
    }

    /** As a title of its own, on one line: the sentence under it holds the word too. */
    private fun named() = compose.onAllNodes(hasText(tr("Décompte")) or hasText(tr("Décompte") + " · " + tr("Prêt ?")), useUnmergedTree = true)
        .fetchSemanticsNodes().count { node ->
            val lines = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
            node.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!(lines)
            lines.single().lineCount == 1
        }

    private fun check(size: Float) {
        show()
        val wrong = ArrayList<String>()
        for (l in Lang.entries) {
            take = null
            I18n.lang = l
            lang = l
            font = size
            compose.waitForIdle()
            for (left in listOf(4, 1)) {
                take = NoteTakeUi(TakeSource.KEYS, TakePhase.COUNT_IN, beatsLeft = left)
                compose.waitForIdle()
                compose.onNodeWithTag("record_count", useUnmergedTree = true).assertIsDisplayed()
                if (named() != 1) wrong += "$l, figure $left: « ${tr("Décompte")} » is there ${named()} times"
            }
            take = NoteTakeUi(TakeSource.KEYS, TakePhase.RECORDING)
            compose.waitForIdle()
            if (named() != 0) wrong += "$l: still named during the take"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun theCountInIsNamedBesideItsFigure() = check(1f)

    @Test
    fun theCountInIsNamedBesideItsFigureInBigText() = check(1.3f)

    @Test
    fun theCountInIsNamedUnderItsFigureInHugeText() = check(2f)
}
