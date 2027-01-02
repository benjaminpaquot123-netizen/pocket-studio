package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** REP-GEL, point 2: « Mon kit de plus de 23 lettres, posé avant, reste coché dans « Kit ▾ ». » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepGelKitTest {
    @get:Rule
    val compose = createComposeRule()

    /** The tiles ticked over a project whose first pad is named [pad]. */
    private fun ticked(pad: String, vararg kits: String): List<String> {
        val p = Project().let { p ->
            p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", pad)) else l }))
        }
        val choices = kits.map { KitChoice(it, it, KitChoice.PACK) }
        compose.setContent { PocketStudioTheme { KitSheetContent(kitName(p), choices, {}, {}, chosenKitId(p)) } }
        return compose.onAllNodes(SemanticsMatcher("a kit's tile, chosen") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("kit_choice_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag].removePrefix("kit_choice_") }
    }

    /** The name as the pads kept it before kits had more room. */
    @Test
    fun aKitOfALongNamePutBeforeStaysTicked() =
        assertEquals(listOf("Un kit au nom vraiment long"), ticked("Un kit au nom vraiment… · Kick", "Un kit au nom vraiment long", "Studio"))

    /** Two kits that begin alike: neither is said to be the one. */
    @Test
    fun control_twoKitsThatBeginAlikeTickNothing() =
        assertEquals(emptyList<String>(), ticked("Un kit au nom vraiment… · Kick", "Un kit au nom vraiment long", "Un kit au nom vraiment court"))

    @Test
    fun control_aKitOfAShortNameIsTicked() = assertEquals(listOf("Studio"), ticked("Studio · Kick", "Un kit au nom vraiment long", "Studio"))
}
