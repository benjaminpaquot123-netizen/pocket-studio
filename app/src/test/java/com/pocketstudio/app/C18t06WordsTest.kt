package com.pocketstudio.app

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.audit.ScreenRegistry
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.junit.runners.model.TestClass
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.lang.reflect.InvocationTargetException

/** Lot C18T-06: the words of the library and of « Mon son », whole at 360 dp, and true. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t06WordsTest {

    private val screens by lazy { ScreenRegistry.screens().associateBy { it.id } }

    private val golden = listOf("record", "compare", "verify").map { "roborazzi.test.$it" }
    private val before = golden.associateWith { System.getProperty(it) }

    @After
    fun french() {
        before.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
        SettingsStore.forgetForTests()
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    /** C18-langues-18: « Enregistrer » in one piece under the name of a kept sound, whatever the language. */
    @Test
    fun theRecordButtonOfMySoundsIsOneWord() = whole("MySoundsScreenshotTest.mySoundsEdit", "fr", 1f, "Enregistrer")

    @Test
    fun theRecordButtonOfMySoundsIsOneWord_otherLanguages() {
        for (code in listOf("nl", "de", "pl", "hi", "id", "tr")) whole("MySoundsScreenshotTest.mySoundsEdit", code, 1f, "Enregistrer", "Annuler", "Supprimer")
    }

    /** C18-langues-25: the card names a button of the cut screen, by its name. */
    @Test
    fun theSeparatedSongsCardNamesAButtonOfTheCutScreen() {
        val source = java.io.File("src/main/java/com/pocketstudio/app/library/LibraryScreen.kt").readText()
        val card = source.substringAfter("private fun SeparatedSongs(").substringBefore("songs.forEach")
        val text = checkNotNull(Regex("tr\\(\"(Leurs pistes[^\"]+)\"").find(card)) { "the card's text is no longer found: test to update" }.groupValues[1]
        val named = Regex("« ([^»]+) »").findAll(text).map { it.groupValues[1] }.toList()
        val cut = java.io.File("src/main/java/com/pocketstudio/app/remix").listFiles().orEmpty().filter { it.name.startsWith("Cut") }.joinToString("\n") { it.readText() }
        assertTrue("the card names no button any more: test to update", named.isNotEmpty())
        assertEquals("buttons named by the card and absent from the cut screen", emptyList<String>(), named.filter { "tr(\"$it\")" !in cut })
        // The same in every language: the button under the name it has there.
        val wrong = Lang.entries.filter { it != Lang.FR }.filter { lang ->
            val table = I18n.table(lang)
            named.any { name -> table.getValue(name) !in table.getValue(text) }
        }
        assertEquals("languages whose card names another button", emptyList<Lang>(), wrong)
    }

    /** Fails when a finding of kind CUT on [screen] is one of [french] (keys; `%…` and `#` stand for a value, « = » opens a name shown as it is). */
    private fun whole(screen: String, code: String, font: Float, vararg french: String) {
        val lang = Lang.entries.first { it.code == code }
        val wanted = french.map { key ->
            if (key.startsWith("=")) return@map Regex(Regex.escape(key.drop(1)))
            val word = key.removeSuffix(" · #")
            if (lang != Lang.FR) assertTrue("« $word » is no longer a key of the catalogue", I18n.table(lang).containsKey(word))
            val said = (I18n.table(lang)[word] ?: word) + if (key.endsWith(" · #")) " · %d" else ""
            Regex(said.trim().split(Regex("""%(?:\d\$)?[ds]""")).joinToString(".*") { Regex.escape(it) })
        }
        val cut = cuts(screens.getValue(screen), lang, font).filter { f ->
            val text = f.what.trim().removePrefix("▾").removePrefix("▸").trim()
            wanted.any { it.matches(text) }
        }
        assertEquals("$screen, $code, ×$font", emptyList<String>(), cut.map { "« ${it.what} » ${it.detail}" }.distinct())
    }

    /** Draws registry screen [s] with its own rules in [lang] at [font] and returns what it cuts. */
    private fun cuts(s: ScreenRegistry.Screen, lang: Lang, font: Float): List<LayoutScan.Finding> {
        RuntimeEnvironment.setFontScale(font)
        golden.forEach { System.setProperty(it, "false") } // measured, never compared to an image
        val cls = Class.forName(s.className, true, javaClass.classLoader)
        I18n.lang = lang
        val target = cls.getConstructor().newInstance()
        val tc = TestClass(cls)
        val rules = tc.getAnnotatedMethodValues(target, Rule::class.java, TestRule::class.java) +
            tc.getAnnotatedFieldValues(target, Rule::class.java, TestRule::class.java)
        val compose = rules.filterIsInstance<ComposeTestRule>().first()
        var found: List<LayoutScan.Finding>? = null
        var statement: Statement = object : Statement() {
            override fun evaluate() {
                tc.getAnnotatedMethods(Before::class.java).forEach { it.invokeExplosively(target) }
                I18n.lang = lang
                try {
                    // Some screens end on a check of their French words: the screen is drawn all the same.
                    try { ScreenRegistry.method(cls, s).invoke(target) } catch (_: InvocationTargetException) { }
                    val density = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density
                    found = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filterNot { "edge (" in it.detail }
                } finally {
                    tc.getAnnotatedMethods(After::class.java).forEach { runCatching { it.invokeExplosively(target) } }
                }
            }
        }
        for (r in rules) statement = r.apply(statement, Description.createTestDescription(cls, s.method))
        statement.evaluate()
        return checkNotNull(found) { "${s.id} was not measured" }
    }
}
