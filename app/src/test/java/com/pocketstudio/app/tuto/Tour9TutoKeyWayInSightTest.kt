package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
 * Tour 9, T26 (Pro, the key step): the key's sheet opened only from « Je le fais », a button that does not say where it
 * goes; nothing on the screen led to the key. Acceptance: « à l'étape de la tonalité, je vois un bouton « Tonalité du
 * morceau » qui m'y mène », in sight whole, in four languages, at 100 %, 130 % and 200 %, on a tablet too.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Tour9TutoKeyWayInSightTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    @Test
    fun theKeyStepSaysTheWayToTheKey() = played()

    @Test
    @Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
    fun theKeyStepSaysTheWayToTheKeyAt130() = played()

    @Test
    @Config(qualifiers = "w360dp-h780dp", fontScale = 2f)
    fun theKeyStepSaysTheWayToTheKeyAt200() = played()

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun theKeyStepSaysTheWayToTheKeyOnATablet() = played()

    private fun played() {
        val keys = ArrayList<Triple<String, TutoLevel, String>>()
        for (style in listOf("techno", "jump_up", "dnb", "jungle", "phonk", "acid_techno")) for (level in TutoLevel.entries) {
            val course = TutoCourse.of(style) ?: continue
            course.chaptersFor(level).flatMap { it.steps }.filter { it.spot == TutoController.KEY_SPOT }.forEach { keys += Triple(style, level, it.id) }
        }
        assertTrue("too few key steps: $keys", keys.count { it.second == TutoLevel.Pro } >= 3)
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
        for (k in keys) for (l in listOf(Lang.FR, Lang.EN, Lang.ES, Lang.DE)) {
            I18n.lang = l
            lang = l
            at = k
            compose.waitForIdle()
            val where = "${k.first} ${k.second.name} ${k.third} ${l.code}"
            val way = compose.onAllNodes(hasTestTag("tuto_key_chip"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
            if (way == null) { bad += "$where: no way to the key"; continue }
            val said = way.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString("") { it.text }
            if (said != tr("Tonalité du morceau")) bad += "$where: says « $said »"
            if (way.boundsInRoot.height < way.size.height - 1f) bad += "$where: ${way.boundsInRoot.height.toInt()} of ${way.size.height} px seen"
        }
        assertTrue("${bad.size}:\n" + bad.take(40).joinToString("\n"), bad.isEmpty())
    }
}
