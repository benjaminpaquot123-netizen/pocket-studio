package com.pocketstudio.app.ui

import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** P-40, N-padlive-couche-1: « Un nom à trait d'union (« Acid-303-Loop ») n'est jamais coupé au milieu d'un mot, sur aucun écran. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class P40HyphenTest {
    @get:Rule
    val compose = createComposeRule()

    /**
     * Lays the text out as Text does with an auto size, counting the layouts. Compose's scope is a sealed interface:
     * stood in for by a proxy (its layout and its density answered here; the auto sizes ask nothing else).
     */
    private class Counting(private val measurer: TextMeasurer, private val density: Density, private val style: TextStyle, private val maxLines: Int) {
        var layouts = 0

        fun layout(constraints: Constraints, text: AnnotatedString, fontSize: TextUnit): TextLayoutResult {
            layouts++
            return measurer.measure(
                text, style.copy(fontSize = fontSize), overflow = TextOverflow.Ellipsis, softWrap = maxLines > 1, maxLines = maxLines,
                constraints = constraints, density = density,
            )
        }

        val scope: TextAutoSizeLayoutScope = java.lang.reflect.Proxy.newProxyInstance(
            TextAutoSizeLayoutScope::class.java.classLoader, arrayOf(TextAutoSizeLayoutScope::class.java),
        ) { _, method, args ->
            when {
                method.name.startsWith("performLayout") ->
                    layout(p40Constraints(args[0] as Long), args[1] as AnnotatedString, p40TextUnit(args[2] as Long))
                method.name == "getDensity" -> density.density
                method.name == "getFontScale" -> density.fontScale
                else -> error("not stood in for: ${method.name}")
            }
        } as TextAutoSizeLayoutScope
    }

    private val names = listOf("Acid-303-Loop", "Lead-Techno", "Drum-and-Bass", "Kick-808-Long", "Mini-Nappe")

    /** Every width from 30 to 120 dp: where a size down to the floor keeps the words whole, the size found is the largest of them. */
    @Test
    fun aNameWithHyphensIsNeverCutInAWordWhenASizeFits() {
        lateinit var measurer: TextMeasurer
        lateinit var density: Density
        compose.setContent {
            measurer = rememberTextMeasurer()
            density = LocalDensity.current
        }
        compose.waitForIdle()
        val wrong = ArrayList<String>()
        var checked = 0
        for (font in listOf(1f, 1.3f, 2f)) for (name in names) for (width in 30..120 step 3) {
            val d = Density(density.density, font)
            val constraints = Constraints(maxWidth = with(d) { width.dp.roundToPx() }, maxHeight = Constraints.Infinity)
            val text = AnnotatedString(name)
            val c = Counting(measurer, d, TextStyle(fontSize = 14.sp, lineHeight = 1.2.em), 2)
            val floor = 9f / (font / 1.3f).coerceAtLeast(1f)
            val best = generateSequence(14f) { it - 0.5f }.takeWhile { it > floor }.plus(floor)
                .firstOrNull { WholeWordsAutoSize.fits(c.layout(constraints, text, it.sp), name) } ?: continue
            checked++
            val found = with(WholeWordsAutoSize(9.sp, 14.sp)) { c.scope.getFontSize(constraints, text) }.value
            if (kotlin.math.abs(found - best) > 0.01f) wrong += "« $name » in $width dp at font $font: $found sp, $best fits"
        }
        assertTrue("$checked cases", checked > 100)
        assertEquals(emptyList<String>(), wrong)
    }
}

/** Compose's value classes as the JVM passes them (their packed Long). */
private fun p40Constraints(packed: Long): Constraints = Constraints::class.java.getDeclaredMethod("box-impl", Long::class.javaPrimitiveType).invoke(null, packed) as Constraints

private fun p40TextUnit(packed: Long): TextUnit = TextUnit::class.java.getDeclaredMethod("box-impl", Long::class.javaPrimitiveType).invoke(null, packed) as TextUnit
