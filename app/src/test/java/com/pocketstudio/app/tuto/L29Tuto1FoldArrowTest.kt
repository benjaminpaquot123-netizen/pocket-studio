package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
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
 * L29, TUTOA-35 (seat t9-29, hi 200 %, Clavier): squeezed over the cells, the card showed only an arrow ⌃ « Déplier »;
 * touched to free the piano, it opened the card whole. Acceptance: « Quand je touche la flèche de la carte, elle se replie
 * et libère le piano. » Squeezed, the card offers its ⌄ « Replier » too, and that one folds it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class L29Tuto1FoldArrowTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private data class Look(val lang: Lang, val scale: Float)

    @Test
    fun squeezedCardFoldsFromItsArrow() {
        val looks = listOf(Lang.FR, Lang.JA, Lang.HI).flatMap { l -> listOf(1.3f, 2f).map { Look(l, it) } }
        var look by mutableStateOf(looks.first())
        val toggles = intArrayOf(0)
        compose.setContent {
            val d = LocalDensity.current
            key(look) {
                I18n.lang = look.lang
                TutoHints.gridInSight = true
                TutoHints.cells = 0 to setOf(0, 4)
                CompositionLocalProvider(LocalDensity provides Density(d.density, look.scale)) {
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.entries.first())
                    val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "clap_do" || it.id == "clap_2" } }
                    val i = chapters[c].steps.indexOfFirst { it.id == "clap_do" || it.id == "clap_2" }
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", TutoLevel.entries.first(), current = chapters[c].steps[i].id), chapters, c, i, open = true),
                            canShow = true, actions = TutoActions(toggle = { toggles[0]++ }), reducedMotion = true,
                            ceiling = 464.dp - TUTO_SCREEN_LEAST * look.scale.coerceIn(1f, 2f), room = 464.dp)
                    }
                }
            }
        }
        var squeezed = 0
        val wrong = ArrayList<String>()
        for (lk in looks) {
            look = lk
            compose.waitForIdle()
            if (compose.onAllNodes(hasTestTag("tuto_compact"), useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) continue
            squeezed++
            val where = "${lk.lang.code} ${(lk.scale * 100).toInt()} %"
            val fold = compose.onAllNodes(hasContentDescription(tr("Replier")), useUnmergedTree = true)
            if (fold.fetchSemanticsNodes().isEmpty()) { wrong += "$where: squeezed, no « ${tr("Replier")} » arrow"; continue }
            val before = toggles[0]
            fold[0].performClick()
            compose.waitForIdle()
            if (toggles[0] != before + 1) wrong += "$where: « ${tr("Replier")} » did not fold the card"
        }
        assertTrue("no squeezed card met", squeezed > 0)
        assertTrue("${wrong.size} wrong:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
