package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** P-40, S-44-4: « Texte à 200 % : les noms du rail ont tous la même taille. » (« Mix » was bigger than « Mon morceau »). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h800dp-land-xxhdpi")
class P40RailSameSizeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private val simple = listOf("Mon morceau", "Rythme", "Sons", "Mix", "Envoyer")
    private val pro = listOf("Structure", "Sons", "Mix", "Live", "Plus")

    /** A phone lying down, the rail between the bars of the screen: under 60 dp an entry, lower and lower. */
    @Test
    fun allNamesHaveOneSizeOnAPhoneLyingDown() = oneSize(290)

    @Test
    fun allNamesHaveOneSizeOnALowPhoneLyingDown() = oneSize(200)

    @Test
    fun controlAllNamesHaveOneSizeOnATablet() = oneSize(760)

    private fun oneSize(heightDp: Int) {
        var case by mutableStateOf(Triple(Lang.FR, 1f, simple))
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, case.second)) {
                PocketStudioTheme {
                    key(case) {
                        Box(Modifier.height(heightDp.dp)) {
                            SpaceRail(case.third.mapIndexed { i, n -> NavEntry("t$i", tr(n), n, Icons.Filled.Star, i == 0) {} })
                        }
                    }
                }
            }
        }
        val bad = ArrayList<String>()
        for (lang in Lang.entries) for (font in listOf(1f, 1.3f, 2f)) for (names in listOf(simple, pro)) {
            I18n.lang = lang
            case = Triple(lang, font, names)
            compose.waitForIdle()
            val sizes = names.indices.map { drawnSize("tab_t$it") * font }
            // Half a dp: what whole pixels may hide in a three-letter name.
            if (sizes.max() - sizes.min() > 0.5f) bad += "${lang.code} x$font $heightDp dp: ${names.map { tr(it) }.zip(sizes)}"
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** The size really drawn: the width of the name against its width at the size asked. */
    private fun drawnSize(tag: String): Float {
        val r = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).firstNotNullOf { node ->
                val out = ArrayList<TextLayoutResult>()
                node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                out.firstOrNull()
            }
        val text = r.layoutInput.text
        val full = TextMeasurer(r.layoutInput.fontFamilyResolver, r.layoutInput.density, r.layoutInput.layoutDirection)
            .measure(text, r.layoutInput.style, softWrap = false)
        return r.layoutInput.style.fontSize.value * (r.getLineRight(0) - r.getLineLeft(0)) / (full.getLineRight(0) - full.getLineLeft(0))
    }
}
