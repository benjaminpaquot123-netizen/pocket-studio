package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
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
 * FIX-T144 (CI 1013, BenchTutoAmeneeKitOfferTest fr pro: « le tuto n'est jamais venu »): a step done, its head shed
 * (big font, the cells kept in sight), the action row held only « Étape suivante → »: « Chapitres » stood nowhere,
 * and the user could not reach the list. The way to the chapters stays, whole and touchable, on a step done too.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
class T14Tuto4ChaptersOnStepDoneTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    @Test
    fun chaptersStayReachableOnAStepDoneWithTheHeadShed() {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro)
        val step = chapters[3].steps[0]
        val ui = TutoUi(TutoProgress("techno", TutoLevel.Pro, done = setOf(step.id), current = step.id), chapters, 3, 0)
        var lang by mutableStateOf(Lang.FR)
        var scale by mutableStateOf(1f)
        var mine by mutableStateOf(false)
        compose.setContent {
            val d = LocalDensity.current
            key(lang, scale, mine) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme { Column { ActionBar(ui, true, TutoActions(), mine, false, false, headGone = true) } }
                }
            }
        }
        val wrong = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.DE, Lang.AR, Lang.JA)) for (s in listOf(1f, 1.3f, 2f)) for (m in listOf(false, true)) {
            I18n.lang = l
            lang = l
            scale = s
            mine = m
            compose.waitForIdle()
            val where = "${l.code} ${(s * 100).toInt()} %${if (m) " mine" else ""}"
            val nodes = compose.onAllNodes(androidx.compose.ui.test.hasTestTag("tuto_chapters")).fetchSemanticsNodes()
            if (nodes.isEmpty()) { wrong += "$where: no way to the chapters"; continue }
            val n = nodes.first()
            if (n.config.getOrNull(SemanticsActions.OnClick) == null) wrong += "$where: chapters not touchable"
            val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
            val b = n.boundsInRoot
            if (b.width < 1f || b.left < root.left - 1f || b.right > root.right + 1f) wrong += "$where: chapters cut ($b in $root)"
            val next = compose.onAllNodes(androidx.compose.ui.test.hasTestTag("tuto_next_big")).fetchSemanticsNodes()
            if (next.isEmpty()) wrong += "$where: no « Étape suivante »"
            else if (next.first().boundsInRoot.right > root.right + 1f) wrong += "$where: « Étape suivante » cut"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
