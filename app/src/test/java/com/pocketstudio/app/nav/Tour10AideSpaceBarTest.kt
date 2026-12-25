package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 10, lot T10-AIDE, V10: at 130 % the bottom bar cut « Structur/e » over two lines, and under 52 dp a tab kept its
 * icon alone. Acceptance: « Dans la barre des espaces, à 130 % chaque onglet garde son nom lisible (pas « Structur/e »
 * coupé), et aucun onglet ne tombe à l'icône seule sous 52 dp. »
 */
@RunWith(RobolectricTestRunner::class)
class Tour10AideSpaceBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun namesWhole(simple: Boolean, lang: Lang) {
        h.start(simple = simple, scale = 1.3f, lang = lang)
        compose.waitForIdle()
        val what = "${if (simple) "Simple" else "Complet"} $lang 130 %"
        val tabs = compose.onAllNodes(
            SemanticsMatcher("a tab") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("tab_") == true } and hasAnyAncestor(hasTestTag("space_bar")),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("$what: tabs ${tabs.size}", tabs.size >= 4)
        for (t in tabs) {
            val tag = t.config[SemanticsProperties.TestTag]
            val words = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes().filter { n -> n.layoutInfo.isPlaced && n.boundsInRoot.width > 0f }
            assertTrue("$what: « $tag » keeps its icon alone", words.isNotEmpty())
        }
        val cut = CutWords.under(compose, "space_bar")
        assertTrue("$what: cut names $cut", cut.isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun simpleFrench() = namesWhole(simple = true, lang = Lang.FR)

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun fullFrench() = namesWhole(simple = false, lang = Lang.FR)

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun fullDutch() = namesWhole(simple = false, lang = Lang.NL)

    @Test @Config(qualifiers = "w320dp-h700dp")
    fun fullFrenchSmallPhone() = namesWhole(simple = false, lang = Lang.FR)

    @Test @Config(qualifiers = "w320dp-h700dp")
    fun simpleDutchSmallPhone() = namesWhole(simple = true, lang = Lang.NL)
}
