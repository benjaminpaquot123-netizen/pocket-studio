package com.pocketstudio.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.recette.RecetteRepository
import com.pocketstudio.app.recette.RecetteScreen
import com.pocketstudio.app.recette.RecetteUiState
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * V1-087: « Appli en arabe, j'ouvre « Quoi de neuf » : le texte est en arabe, ponctuation du bon côté. »
 * V1-268: « Le numéro de version est le même partout, et le compte des restants correspond au « 1/11 ». » (the number).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class C18t44NewsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun news(lang: Lang): String {
        I18n.lang = lang
        return RecetteRepository(ApplicationProvider.getApplicationContext()).changelog()
    }

    /** « v37.7 », the number « Quoi de neuf » opens with. */
    private val number = Regex("""v\d+\.\d+""").find(File("src/main/assets/changelog.txt").readText())!!.value

    @Test
    fun theNewsIsInArabic() {
        val lines = news(Lang.AR).lines().filter { it.isNotBlank() }
        assertTrue("lines without an Arabic word: $lines", lines.all { l -> l.any { it in '\u0600'..'\u06FF' } })
        assertTrue("this version's news: $lines", number in lines.first())
    }

    @Test
    fun theNewsIsInEveryLanguage() {
        val fr = news(Lang.FR)
        assertTrue(number in fr)
        val left = Lang.entries.filter { it != Lang.FR }.filter { l -> news(l).let { it == fr || number !in it || it.lines().size != fr.lines().size } }
        assertEquals("languages without this version's news", emptyList<Lang>(), left)
    }

    /** The purge of unused translations reads the code only: a line missing there would lose its fourteen translations. */
    @Test
    fun theNewsLinesAreKeptFromThePurge() = assertEquals(
        File("src/main/assets/changelog.txt").readLines().filter { it.isNotBlank() }.map { it.removePrefix("- ") },
        com.pocketstudio.app.recette.LocalizedAssets.TRANSLATED_NEWS,
    )

    @Test
    fun arabicNewsReadsRightToLeft() = direction(news(Lang.AR), ResolvedTextDirection.Rtl)

    /** News left in French (a translation not made yet): its dots and dashes stay on the French side, in the Arabic app. */
    @Test
    fun frenchNewsInTheArabicAppReadsLeftToRight() {
        val fr = news(Lang.FR)
        I18n.lang = Lang.AR
        direction(fr, ResolvedTextDirection.Ltr)
    }

    private fun direction(text: String, wanted: ResolvedTextDirection) {
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl,
            ) {
                PocketStudioTheme { RecetteScreen(RecetteUiState(changelog = text), com.pocketstudio.engine.StreamInfo(), null, { _, _ -> }, {}, {}) }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("recette").performScrollToNode(hasText(text))
        compose.onRoot().captureRoboImage("screenshots/c18t-44/news_$wanted.png")
        val out = ArrayList<TextLayoutResult>()
        compose.onNode(hasText(text)).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(out)
        val r = out.first()
        var at = 0
        text.lines().forEach { l ->
            assertEquals("« $l »", wanted, r.getParagraphDirection(at))
            at += l.length + 1
        }
    }

    @Test
    fun theVersionIsTheSameEverywhere() {
        val label = AppInfo.versionLabel
        assertTrue("the settings and the reports say « $label », the news « $number »", Regex("""\b${Regex.escape(number)}\b""").containsMatchIn(label))
        assertEquals("the home of the test app", "BenStudio Test $number", com.pocketstudio.bentest.BenTestVersion.TITRE)
    }

    /** The logbooks and the updates still tell two builds of one version apart. */
    @Test
    fun theVersionNameStillNamesTheBuild() =
        assertTrue(AppInfo.versionName, AppInfo.versionName.startsWith(number.drop(1) + ".") && AppInfo.versionName.endsWith("${AppInfo.versionCode}"))
}
