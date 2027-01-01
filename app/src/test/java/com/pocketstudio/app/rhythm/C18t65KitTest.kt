package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-65, the kit: its name on « Kit : … ▾ » (C18-rythme-100, 253, 425), the one marked in its sheet (254) and the
 * sheet's advice in each mode (288). Each `control…` shows the same check telling right from wrong.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t65KitTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        NativeEngine.sink = null
        I18n.lang = Lang.FR
        SettingsStore.forgetForTests()
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    // --- C18-rythme-100: « Trap (808) », then « Classique »

    @Test
    fun theClassicKitAfterTheTrapOneIsNamedClassic() {
        val vm = vm()
        vm.chooseKit("kit808:trap")
        vm.chooseKit("builtin:1")
        assertEquals("the kit", 1, vm.project.value.kitVersion)
        assertEquals("Classique", kitName(vm.project.value))
    }

    @Test
    fun control_theClassicKitIsNamedClassic() {
        val vm = vm()
        vm.chooseKit("builtin:1")
        assertEquals("Classique", kitName(vm.project.value))
    }

    // --- C18-rythme-254: the tile of the kit chosen

    /** The tiles of « Kit ▾ » said chosen once kit [id] is put on the pads through the screen. */
    private fun ticked(id: String): List<String> {
        val vm = vm()
        vm.chooseKit(id)
        val kits = vm.kitChoices(emptyList(), LibraryState.Missing)
        compose.setContent {
            PocketStudioTheme { RhythmScreen(vm.project.value, TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), kits = kits) }
        }
        compose.onNodeWithTag("kit_chip").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("kit_choice_$id").assertExists()
        return compose.onAllNodes(SemanticsMatcher("a kit's tile, chosen") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("kit_choice_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
    }

    @Test
    fun theTrapKitChosenIsMarkedInTheSheet() = assertEquals(listOf("kit_choice_kit808:trap"), ticked("kit808:trap"))

    @Test
    fun theDrillKitChosenIsMarkedInTheSheet() = assertEquals(listOf("kit_choice_kit808:drill"), ticked("kit808:drill"))

    @Test
    fun theClassicKitChosenIsMarkedInTheSheet() = assertEquals(listOf("kit_choice_builtin:1"), ticked("builtin:1"))

    /** The tiles of [kits] marked in « Kit ▾ » over project [p]. */
    private fun marked(p: Project, vararg kits: KitChoice): List<String> {
        compose.setContent { PocketStudioTheme { KitSheetContent(kitName(p), kits.toList(), {}, {}, chosenKitId(p)) } }
        return compose.onAllNodes(SemanticsMatcher("a kit's tile, chosen") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("kit_choice_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
    }

    /** A cut of a separated song on a free pad (« Voix 2 ») does not change the kit. */
    @Test
    fun aCutOnAFreePadLeavesTheTrapKitMarked() {
        val trap = com.pocketstudio.model.StudioDrums.with808Kit(Project(), "trap")!!
        val p = trap.copy(drums = trap.drums.copy(lanes = trap.drums.lanes.mapIndexed { i, l -> if (i == 15) l.copy(sample = PadSample("v.wav", "Voix 2")) else l }))
        assertEquals(listOf("kit_choice_kit808:trap"), marked(p, KitChoice("kit808:trap", "Trap (808)", KitChoice.BUILT_IN), KitChoice("kit808:drill", "Drill (808)", KitChoice.BUILT_IN)))
    }

    /** A pack of 18 letters, then one of more: their tile stays marked though the chip's name ends with « … ». */
    @Test
    fun theTileOfAPackOfALongNameIsMarked() =
        assertEquals(listOf("kit_choice_a"), marked(on("Sélection Boom bap"), KitChoice("a", "Sélection Boom bap", KitChoice.BUILT_IN), KitChoice("b", "Studio", KitChoice.BUILT_IN)))

    @Test
    fun theTileOfAPackOfAVeryLongNameIsMarked() =
        assertEquals(listOf("kit_choice_a"), marked(on("Un kit au nom vraiment long"), KitChoice("a", "Un kit au nom vraiment long", KitChoice.BUILT_IN), KitChoice("b", "Studio", KitChoice.BUILT_IN)))

    // --- C18-rythme-253 (the part of the kit's chip): a long name

    /** The project once the pack [kit] is on its pads (« Kit ▾ » names each pad so). */
    private fun on(kit: String) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", DefaultNames.kitPad(kit, 0))) else l }))
    }

    /** S-n9-2: « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. » (« Un kit au nom vraiment… » before). */
    @Test
    fun aKitNameOfAFewWordsIsWhole() = assertEquals("Un kit au nom vraiment long", kitName(on("Un kit au nom vraiment long")))

    // S-n9-2 gives a kit's name more room: the same rules as before, tried on names longer than the new one.

    @Test
    fun aLongKitNameIsNotCutInTheMiddleOfAWord() = assertEquals("Un kit au nom vraiment très très très long…", kitName(on("Un kit au nom vraiment très très très long sans fin")))

    @Test
    fun aLongKitNameOfOneWordIsWhole() = assertEquals("Superpercussionnistes", kitName(on("Superpercussionnistes")))

    /** Longer than a pad keeps, one word only: its first letters, and « … » says that it goes on. */
    @Test
    fun aLongKitNameOfOneWordSaysItGoesOn() = assertEquals("SuperpercussionnistiquementSuperpercussion…", kitName(on("SuperpercussionnistiquementSuperpercussionnistiquement")))

    /** Cut by the pads, « … » with them: it is not cut a second time. */
    @Test
    fun aKitNameThePadsEndedIsNotCutAgain() = assertEquals("Un kit au nom bel extraordinaire et…", kitName(on("Un kit au nom bel extraordinaire et interminablement long")))

    /** A project saved with the room before S-n9-2: eighteen signs, « … » with them, is not cut a second time either. */
    @Test
    fun aKitNameSavedEndedAtEighteenSignsIsNotCutAgain() {
        val p = Project()
        val saved = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", "Un kit au nom bel… · Kick")) else l }))
        assertEquals("Un kit au nom bel…", kitName(saved))
    }

    // A project saved before the pads' names ended with « … »: its kit's name is cut net at eighteen letters.

    private fun savedBefore(kit: String) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = PadSample("x.wav", "${kit.take(18)} · ${DefaultNames.KIT_PADS[i]}")) }))
    }

    @Test
    fun aKitNameSavedCutIsNotCutInTheMiddleOfAWord() = assertEquals("Un kit au nom…", kitName(savedBefore("Un kit au nom vraiment long")))

    @Test
    fun aKitNameOfOneWordSavedCutSaysItGoesOn() = assertEquals("Superpercussionnis…", kitName(savedBefore("Superpercussionnistes")))

    @Test
    fun theTileOfAKitNameSavedCutIsMarked() = marksIts(savedBefore("Un kit au nom vraiment long"), "Un kit au nom vraiment long")

    @Test
    fun theTileOfAKitNameThePadsEndedIsMarked() = marksIts(on("Un kit au nom bel extraordinaire et interminablement long"), "Un kit au nom bel extraordinaire et interminablement long")

    @Test
    fun theTileOfAKitOfOneVeryLongWordIsMarked() = marksIts(on("SuperpercussionnistiquementSuperpercussionnistiquement"), "SuperpercussionnistiquementSuperpercussionnistiquement")

    private fun marksIts(p: Project, kit: String) =
        assertEquals(listOf("kit_choice_a"), marked(p, KitChoice("a", kit, KitChoice.PACK), KitChoice("b", "Studio", KitChoice.BUILT_IN), KitChoice("c", "Un autre kit", KitChoice.PACK)))

    @Test
    fun control_aShortKitNameIsWhole() = assertEquals("Boom bap", kitName(on("Boom bap")))

    // --- C18-rythme-425: a kit made from a song

    private fun made(vararg hits: Pair<Int, String>): Project {
        val p = Project()
        val lanes = p.drums.lanes.toMutableList()
        hits.forEach { (lane, kind) -> lanes[lane] = lanes[lane].copy(sample = PadSample(file = "c$lane.wav", name = DefaultNames.stemPad(kind, "Ma chanson"))) }
        return p.copy(drums = p.drums.copy(lanes = lanes))
    }

    @Test
    fun aKitMadeOfOneKindOnlyIsNotNamedAfterIt() {
        val two = kitName(made(0 to "Kick", 2 to "Caisse"))
        listOf("Kick", "Caisse", "Charley").forEach { assertEquals("only « $it »", two, kitName(made(0 to it, 1 to it))) }
    }

    /** Boom bap mixes two packs: a song's kit of two kinds is not taken for the style's. */
    @Test
    fun aSongsKitIsNamedTheSameWhateverTheStyle() {
        val style = com.pocketstudio.model.StarterWizard.STYLES.first { it.kit.values.toSet().size >= 2 }.id
        val one = kitName(made(0 to "Kick").copy(style = style))
        assertEquals(one, kitName(made(0 to "Kick", 2 to "Caisse").copy(style = style)))
    }

    @Test
    fun control_aKitMadeOfTwoKindsIsNotNamedAfterOne() =
        assertFalse(kitName(made(0 to "Kick", 2 to "Caisse")) in listOf("Kick", "Caisse", "Charley").map { tr(it) })

    // --- C18-rythme-288: the advice under the kits

    private fun advice(simple: Boolean): Pair<Int, Int> {
        SettingsStore.update(app) { it.copy(simpleMode = simple) }
        compose.setContent { PocketStudioTheme { KitSheetContent("Studio", listOf(KitChoice("builtin:3", "Studio", KitChoice.BUILT_IN)), {}, {}) } }
        fun shown(text: String) = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size
        return shown("Plus de kits") to shown("Sons ›")
    }

    @Test
    fun theKitsOfTheModeSimpleDoNotSendToATabItHasNot() = assertEquals(1 to 0, advice(simple = true))

    @Test
    fun control_theKitsOfTheModeProSendToSons() = assertEquals(1 to 1, advice(simple = false))

    // --- V1-150 (the part of the pad's sheet): a kit's pad in Korean

    @Test
    fun aKitsPadIsNamedOnceInTheInterfacesLanguage() {
        I18n.lang = Lang.KO
        val name = padSheetUi(on("Boom bap"), 0, emptyList()).name
        assertEquals("the kick's Korean name alone", DefaultNames.shownOnPad(DefaultNames.kitPad("Boom bap", 0)), name)
        assertFalse(name, "·" in name || name.any { it in 'a'..'z' })
    }
}
