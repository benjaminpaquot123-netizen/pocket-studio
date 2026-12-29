package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-87: « Kit ▾ » in another language ticks the tile of the pack on the pads, as in French (the report of
 * C18T-N9). Its `control…` shows the same check in French, and that another pack's tile is not ticked.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t87KitLangueTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun marked(lang: Lang, pack: String): List<String> {
        I18n.lang = lang
        val p = Project().let { p ->
            p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = PadSample("x$i.wav", DefaultNames.kitPad(pack, i))) }))
        }
        val kits = listOf(KitChoice("pack:a", "Sélection Boom bap", KitChoice.PACK), KitChoice("pack:b", "Sélection Trap", KitChoice.PACK))
        compose.setContent { PocketStudioTheme { KitSheetContent(kitName(p), kits, {}, {}, chosenKitId(p)) } }
        return compose.onAllNodes(SemanticsMatcher("a kit's tile, chosen") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("kit_choice_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
    }

    @Test
    fun thePackOnThePadsIsTickedInEnglish() = assertEquals(listOf("kit_choice_pack:a"), marked(Lang.EN, "Sélection Boom bap"))

    @Test
    fun thePackOnThePadsIsTickedInJapanese() = assertEquals(listOf("kit_choice_pack:a"), marked(Lang.JA, "Sélection Boom bap"))

    @Test
    fun control_thePackOnThePadsIsTickedInFrench() = assertEquals(listOf("kit_choice_pack:b"), marked(Lang.FR, "Sélection Trap"))
}
