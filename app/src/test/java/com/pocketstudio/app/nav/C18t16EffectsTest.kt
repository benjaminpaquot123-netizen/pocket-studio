package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.mixer.MasterProController
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Mixer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the master's chain, in the app's own view model. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t16EffectsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private val master get() = h.vm.project.value.mixer.master

    /** A stage in place but switched off reads « absent »: the button must put it back to work. */
    @Test
    fun theProChainWakesAStageThatReadsAbsent() {
        h.start(simple = false)
        h.vm.masterPro.putChain()
        val slot = master.indexOfFirst { it.effect == EffectType.COMPRESSOR }
        h.vm.setInsertBypass(Mixer.MASTER, slot, true)
        compose.waitForIdle()
        val said = h.vm.notice.value
        h.vm.masterPro.putChain()
        compose.waitForIdle()
        assertTrue(
            "the compressor still reads « absent », nothing changed, nothing said",
            master.any { it.effect == EffectType.COMPRESSOR && !it.bypass } || h.vm.notice.value != said,
        )
    }

    /** « La chaîne du master, dans l'ordre »: EQ, glue, width, saturation, also with an effect already there. */
    @Test
    fun theProChainIsInTheOrderItShows() {
        h.start(simple = false)
        h.vm.setInsertType(Mixer.MASTER, 0, EffectType.SATURATION)
        h.vm.masterPro.putChain()
        compose.waitForIdle()
        val order = master.map { it.effect }.filter { it != EffectType.NONE }
        assertEquals(listOf(EffectType.PARAM_EQ, EffectType.COMPRESSOR, EffectType.WIDENER, EffectType.SATURATION), order)
    }

    /** Two width effects before the rest: one touch is enough to put the four stages in the order they show. */
    @Test
    fun aStageThereTwiceStillGivesTheChainInOneTouch() {
        h.start(simple = false)
        listOf(EffectType.WIDENER, EffectType.WIDENER, EffectType.PARAM_EQ, EffectType.COMPRESSOR)
            .forEachIndexed { slot, type -> h.vm.setInsertType(Mixer.MASTER, slot, type) }
        h.vm.masterPro.putChain({ h.vm.setInsertBypass(Mixer.MASTER, it, false) }, { from, to -> h.vm.moveInsert(Mixer.MASTER, from, to) })
        compose.waitForIdle()
        assertEquals(MasterProController.CHAIN, MasterProController.shownChain(master))
        assertTrue(MasterProController.CHAIN.all { MasterProController.inPlace(master, it) })
    }
}
