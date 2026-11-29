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
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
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
 * Tour 9, lot « tuto-fix-0.22.1 » (T36, seat lotT/c: Spanish at 200 % on a phone): at chapters 8 and 12 the head had
 * shed its « Capítulo n/15 · Paso … » line for the room, and nothing said which chapter one was in. A short « n/15 »
 * stays beside the title whenever that line is shed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour9TutoHeadCountTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private var lang by mutableStateOf(Lang.FR)
    private var scale by mutableStateOf(1f)
    private var place by mutableStateOf(Triple("techno", 7, 0))

    private fun show() = compose.setContent {
        val d = LocalDensity.current
        key(lang, scale, place) {
            CompositionLocalProvider(
                LocalDensity provides Density(d.density, scale),
                LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                val (style, c, i) = place
                val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
                val step = chapters[c].steps[i]
                val done = chapters.take(c).flatMap { it.steps }.map { it.id }.toSet() + chapters[c].steps.take(i).map { it.id }
                val u = TutoUi(TutoProgress(style, TutoLevel.Facile, current = step.id, done = done), chapters, c, i)
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth().testTag("work"))
                        TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true)
                        Box(Modifier.fillMaxWidth().height(56.dp))
                    }
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun theChapterNumberStaysInTheHead() {
        val wrong = ArrayList<String>()
        var checked = 0
        show()
        for (l in listOf(Lang.ES, Lang.FR, Lang.DE, Lang.EN)) for (s in listOf(1.3f, 2f)) for (style in listOf("techno", "house")) {
            val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
            for (c in listOf(7, 11)) for (i in chapters[c].steps.indices) {
                I18n.lang = l
                lang = l
                scale = s
                place = Triple(style, c, i)
                compose.waitForIdle()
                checked++
                val count = "${c + 1}/${chapters.size}"
                val said = compose.onAllNodes(hasText(count, substring = true) and hasAnyAncestor(hasTestTag("tuto_panel")), useUnmergedTree = true)
                    .fetchSemanticsNodes()
                if (said.isEmpty()) wrong += "${l.code} ${(s * 100).toInt()} % $style ch. ${c + 1} step ${i + 1} (${chapters[c].steps[i].id}): no « $count »"
            }
        }
        assertTrue("${wrong.size} of $checked wrong:\n" + wrong.take(30).joinToString("\n"), wrong.isEmpty())
    }
}
