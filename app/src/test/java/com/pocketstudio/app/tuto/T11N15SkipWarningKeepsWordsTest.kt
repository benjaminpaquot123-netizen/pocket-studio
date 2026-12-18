package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasTestTag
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
 * Tour 11, N15: the warning of a first « Suivant » on a step left undone does not take the instruction's place: both
 * are in sight in the panel (360 dp, 100 % and 200 %), the instruction's first line inside the panel.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11N15SkipWarningKeepsWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    @Test
    fun warningAndInstructionBothInSight() {
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        val starts = chapters.indices.flatMap { c -> chapters[c].steps.indices.map { c to it } }.filter { (c, i) -> chapters[c].steps[i].check != "manual" }
        val warning = "Le morceau n'aura pas ce que cette étape apporte. Touche encore « Suivant » pour la passer quand même."
        var scale by mutableStateOf(1f)
        var at by mutableStateOf(starts.first())
        compose.setContent {
            val d = LocalDensity.current
            key(scale, at) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    val (c, i) = at
                    val shown = TutoUi(TutoProgress(style, TutoLevel.Facile, current = chapters[c].steps[i].id), chapters, c, i, open = true, made = warning)
                    PocketStudioTheme { TutoPanel(shown, canShow = true, actions = TutoActions(), reducedMotion = true) }
                }
            }
        }
        val faults = ArrayList<String>()
        var seen = 0
        for (s in listOf(1f, 2f)) for (a in starts) {
            scale = s; at = a
            compose.waitForIdle()
            val where = "${(s * 100).toInt()} % ch${a.first + 1}/${chapters[a.first].steps[a.second].id}"
            val made = nodes("tuto_made").firstOrNull()
            val text = nodes("tuto_text").firstOrNull()
            val panel = nodes("tuto_panel").firstOrNull() ?: continue
            if (text == null && nodes("tuto_already").isNotEmpty()) continue
            seen++
            if (made == null) { faults += "$where: warning not shown"; continue }
            if (text == null) { faults += "$where: instruction gone"; continue }
            if (text.boundsInRoot.top >= panel.boundsInRoot.bottom - 8f) faults += "$where: instruction pushed out of the panel"
        }
        assertTrue("no step measured", seen > 0)
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
