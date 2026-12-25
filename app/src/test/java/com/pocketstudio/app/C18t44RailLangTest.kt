package com.pocketstudio.app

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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.NavEntry
import com.pocketstudio.app.ui.SpaceRail
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * C18-langues-01, fresh review: the names of the side rail are whole in each language and with the phone's bigger fonts,
 * lying down on a phone (360 dp high) and on a tablet, and never under 11 dp high letters.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h800dp-land-xxhdpi")
class C18t44RailLangTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun everyNameIsWhole_phone() = whole(heightDp = 360)

    @Test
    fun everyNameIsWhole_tablet() = whole(heightDp = 760)

    private val names = listOf("Mon morceau", "Rythme", "Clavier", "Sons", "Mix", "Partager", "Plus")

    private fun whole(heightDp: Int) {
        var case by mutableStateOf(Lang.FR to 1f)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, case.second)) {
                PocketStudioTheme {
                    key(case) {
                        Box(Modifier.height(heightDp.dp)) {
                            SpaceRail(names.mapIndexed { i, n -> NavEntry("t$i", tr(n), n, Icons.Filled.Star, i == 0) {} })
                        }
                    }
                }
            }
        }
        val bad = ArrayList<String>()
        for (lang in Lang.entries) for (font in listOf(1f, 1.15f, 1.3f, 2f)) {
            I18n.lang = lang
            case = lang to font
            compose.waitForIdle()
            names.forEachIndexed { i, n ->
                val r = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_t$i")), useUnmergedTree = true)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false).firstNotNullOf { node ->
                        val out = ArrayList<TextLayoutResult>()
                        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                        out.firstOrNull()
                    }
                val drawn = r.getLineRight(0) - r.getLineLeft(0)
                val full = androidx.compose.ui.text.TextMeasurer(r.layoutInput.fontFamilyResolver, r.layoutInput.density, r.layoutInput.layoutDirection)
                    .measure(tr(n), r.layoutInput.style, softWrap = false).size.width
                val size = r.layoutInput.style.fontSize.value * font * drawn / full
                if (r.hasVisualOverflow || r.isLineEllipsized(0)) bad += "${lang.code} x$font « ${tr(n)} » cut"
                else if (size < 10.7f) bad += "${lang.code} x$font « ${tr(n)} » at $size dp"
            }
        }
        assertEquals(emptyList<String>(), bad)
    }
}
