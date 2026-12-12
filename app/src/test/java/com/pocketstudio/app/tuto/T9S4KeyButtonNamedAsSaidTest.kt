package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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
 * Tour 9, series 4, N11 (ch. 1, seats b, c, e, f): the key step said « “Y aller” / “Take me there” opens the key sheet »
 * but its button read only « Tonalité du morceau ». Acceptance: « Je trouve le bouton que la consigne me nomme. » On every
 * key step, the button the words name is on the screen, with its words, and it still says where it goes.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T9S4KeyButtonNamedAsSaidTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    @Test
    fun theKeyButtonCarriesTheWordsTheStepNames() {
        val keys = ArrayList<Triple<String, TutoLevel, String>>()
        for (style in listOf("house", "techno", "dnb", "boom_bap")) for (level in TutoLevel.entries) {
            val course = TutoCourse.of(style) ?: continue
            course.chaptersFor(level).flatMap { it.steps }.filter { it.spot == TutoController.KEY_SPOT }.forEach { keys += Triple(style, level, it.id) }
        }
        assertTrue("too few key steps: $keys", keys.size >= 4)
        var at by mutableStateOf(keys.first())
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            key(at, lang) {
                val (style, level, id) = at
                val chapters = TutoCourse.of(style)!!.chaptersFor(level)
                val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == id } }
                val shown = TutoUi(TutoProgress(style, level, current = id), chapters, c, chapters[c].steps.indexOfFirst { it.id == id }, open = true)
                PocketStudioTheme { TutoPanel(shown, canShow = true, actions = TutoActions(), reducedMotion = true) }
            }
        }
        val bad = ArrayList<String>()
        for (k in keys) for (l in listOf(Lang.FR, Lang.EN, Lang.DE, Lang.PL)) {
            I18n.lang = l
            lang = l
            at = k
            compose.waitForIdle()
            val where = "${k.first} ${k.second.name} ${k.third} ${l.code}"
            val button = compose.onAllNodes(hasTestTag("tuto_do")).fetchSemanticsNodes().firstOrNull()
            if (button == null) { bad += "$where: no button"; continue }
            val said = button.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
            if (!said.contains(tr("Y aller"))) bad += "$where: the button says « $said », not « ${tr("Y aller")} »"
            if (!said.contains(tr("Tonalité du morceau"))) bad += "$where: the button says « $said », not where it goes"
        }
        assertTrue("${bad.size}:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }
}
