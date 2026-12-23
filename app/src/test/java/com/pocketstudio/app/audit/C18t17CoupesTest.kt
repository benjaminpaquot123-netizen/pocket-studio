package com.pocketstudio.app.audit

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveFxSafety
import com.pocketstudio.app.live.LiveFxState
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import java.lang.reflect.InvocationTargetException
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

/** Lot C18T-17: words of the Live effects that a small phone (360 × 780 dp) must show whole, at 130 % and in German. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t17CoupesTest {
    @get:Rule
    val compose = createComposeRule()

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
    fun resetEverythingIsWhole_german() = whole("ScreenshotTest.livePadsFullFx", "de", 1f, "Tout remettre")

    @Test
    fun resetEverythingIsWhole_frenchLargeText() = whole("ScreenshotTest.livePadsFullFx", "fr", 1.3f, "Tout remettre")

    @Test
    fun theHeldEffectsKeepTheirNames_frenchLargeText() = whole("ScreenshotTest.liveFxLock", "fr", 1.3f, "Rembobiner", "Demi-tempo", "Sans graves", "Sans médiums")

    /** V1-254: the word under each of the three icons is whole, in every language, at the usual text size and at 130 %. */
    @Test
    fun theWordsUnderTheIconsAreWholeInEveryLanguage() {
        val shown = mutableStateOf(Lang.FR to 1f)
        val cut = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                key(shown.value) {
                    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, shown.value.second)) {
                        LiveFxSafety(LiveScreenUi(Project(), LiveState.on(0)), LiveActions(), remember { LiveFxState() }, Modifier, iconsOnly = true)
                    }
                }
            }
        }
        for (lang in Lang.entries) for (font in listOf(1f, 1.3f)) {
            I18n.lang = lang
            shown.value = lang to font
            compose.waitForIdle()
            for (tag in listOf("live_reset", "live_lock", "live_fx_settings")) {
                val laid = mutableListOf<TextLayoutResult>()
                compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(laid)
                val text = laid.single()
                if (text.isLineEllipsized(0) || text.hasVisualOverflow) cut += "${lang.code} ×$font « ${text.layoutInput.text} »"
            }
        }
        assertEquals(emptyList<String>(), cut)
    }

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
}
