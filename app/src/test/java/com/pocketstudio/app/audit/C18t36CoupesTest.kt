package com.pocketstudio.app.audit

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.core.app.ApplicationProvider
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

/** C18T-36 (C18-langues-07, 08, 09, 20): the words the live pads and « Tous les pads » must show whole on a 360 dp phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t36CoupesTest {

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

    @Test
    fun stopEverythingIsWholeWhileRecording() = whole("RecordScreenshotTest.livePadsFullRec", "fr", 1f, "Tout couper")

    /** The same bar in the longer languages the finding names. */
    @Test
    fun stopEverythingIsWholeWhileRecording_otherLanguages() {
        for (code in listOf("it", "nl", "id", "de")) whole("RecordScreenshotTest.livePadsFullRec", code, 1f, "Tout couper")
    }

    @Test
    fun theLiveHintKeepsItsLongPress() = whole("RecordScreenshotTest.livePadsFullRec", "fr", 1.3f, "Touche : jouer · appui long : changer")

    @Test
    fun aWaitingPadSaysSo_frenchLargeText() = whole("ScreenshotTest.livePadsFull12", "fr", 1.3f, "en attente")

    @Test
    fun lyingDownAWaitingPadSaysSo() = whole("ScreenshotTest.livePadsFullFx", "fr", 1f, "en attente", qualifiers = LYING)

    @Test
    fun theSixteenPadsKeepTheirNames_french() = whole("ScreenshotTest.allPads", "fr", 1f, "Charley ouvert", "Tom médium")

    @Test
    fun theSixteenPadsKeepTheirNames_frenchLargeText() = whole("ScreenshotTest.allPads", "fr", 1.3f, "Charley ouvert", "Tom médium")

    /** Fails when a finding of kind CUT on [screen] is one of [french] (keys; `%…` and `#` stand for a value, « = » opens a name shown as it is). */
    private fun whole(screen: String, code: String, font: Float, vararg french: String, qualifiers: String? = null) {
        qualifiers?.let { RuntimeEnvironment.setQualifiers(it) }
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

    private companion object {
        const val LYING = "w780dp-h360dp-land-xxhdpi"
    }
}
