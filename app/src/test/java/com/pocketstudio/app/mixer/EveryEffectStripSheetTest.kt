package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot 4 ÉCRANS, report 0.22.1-7 (« strip_sheet » not found after 15 s on freq shift): « j'ajoute l'effet Freq shift
 * sur une tranche, j'ouvre la fiche de tranche, je la trouve tout de suite », for every effect of the list.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class EveryEffectStripSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private var ch = 1
    private var strips = BASIC_STRIPS
    private val channels = mutableStateOf(Project().mixer.channels)

    /** The strip [ch] with [n] effects already on (the bench's late scenarios find strips nearly full). */
    private fun fresh(n: Int): List<Channel> {
        val list = Project().mixer.channels.toMutableList()
        val others = listOf(EffectType.EQ, EffectType.COMPRESSOR, EffectType.SATURATION, EffectType.CHORUS, EffectType.FILTER, EffectType.PUMP, EffectType.PHASER)
        list[ch] = list[ch].copy(inserts = List(list[ch].inserts.size) { i -> if (i < n) Insert(others[i].ordinal, others[i].defaults) else Insert() })
        return list
    }

    private fun set(c: Int, slot: Int, type: EffectType) {
        val list = channels.value.toMutableList()
        val strip: Channel = list[c]
        list[c] = strip.copy(inserts = strip.inserts.toMutableList().also { it[slot] = Insert(type.ordinal, type.defaults) })
        channels.value = list
    }

    private fun show() {
        val actions = MixerActions(setInsertType = { c, slot, type -> set(c, slot, type) })
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(channels.value, { FloatArray(NativeEngine.METERS) }, actions, strips = strips) } }
        }
        compose.waitForIdle()
    }

    private fun sheetOpen() = compose.onAllNodesWithTag("strip_sheet").fetchSemanticsNodes().isNotEmpty()

    private fun openSheet() {
        compose.onNodeWithTag("strip_more_$ch").performScrollTo().performTouchInput { click() }
        compose.waitForIdle()
    }

    private fun closeSheet() {
        compose.onNodeWithTag("strip_sheet_close", useUnmergedTree = true).performClick()
        compose.waitForIdle()
    }

    @Test
    fun everyEffectAddedFromTheSheetLeavesTheSheetFoundAtOnceWhenOpenedAgain() = check(0)

    /** The same on the last strip, nearly full (seven effects on), the text twice as big. */
    @Test
    @Config(fontScale = 2.0f)
    fun everyEffectOnANearlyFullLastStripInBigText() {
        strips = BASIC_STRIPS + StripInfo(com.pocketstudio.model.Mixer.TRACK_STRIPS[5], "Mélodie")
        ch = strips.last().ch
        check(7)
    }

    private fun check(prefilled: Int) {
        channels.value = fresh(prefilled)
        show()
        val problems = ArrayList<String>()
        for (type in EffectType.entries.filter { it != EffectType.NONE }) {
            channels.value = fresh(prefilled)
            compose.waitForIdle()
            openSheet()
            if (!sheetOpen()) { problems += "${type.name}: the sheet does not open"; continue }
            if (compose.onAllNodesWithTag("fx_picker_$ch", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) {
                compose.onNodeWithTag("fx_add_$ch", useUnmergedTree = true).performScrollTo().performClick()
                compose.waitForIdle()
            }
            compose.onNodeWithTag("fx_pick_${ch}_${type.name}", useUnmergedTree = true).performScrollTo().performClick()
            compose.waitForIdle()
            if (channels.value[ch].inserts[prefilled].type != type.ordinal) problems += "${type.name}: not added"
            if (!sheetOpen()) problems += "${type.name}: the sheet closed when the effect was added"
            else closeSheet()
            if (sheetOpen()) { problems += "${type.name}: the sheet does not close"; continue }
            openSheet()
            if (!sheetOpen()) { problems += "${type.name}: the sheet does not open again with the effect on"; continue }
            runCatching { compose.onNodeWithTag("fx_chip_${ch}_0", useUnmergedTree = true).performScrollTo().assertIsDisplayed() }
                .onFailure { problems += "${type.name}: the first chip is not found in the sheet (${it.message?.lineSequence()?.firstOrNull()})" }
            runCatching { compose.onNodeWithTag("fx_chip_${ch}_$prefilled", useUnmergedTree = true).performScrollTo().assertIsDisplayed() }
                .onFailure { problems += "${type.name}: the added chip is not found in the sheet (${it.message?.lineSequence()?.firstOrNull()})" }
            closeSheet()
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
