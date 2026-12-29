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

/** Lot P-37, S-16-5: « Je mets la chaîne pro : un seul « Annuler » la retire. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class P37ChaineProTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun oneUndoTakesItOut(prepare: () -> Unit) {
        h.start(simple = false)
        prepare()
        compose.waitForIdle()
        val before = h.vm.project.value.mixer
        h.vm.masterPro.putChain({ h.vm.setInsertBypass(Mixer.MASTER, it, false) }, { from, to -> h.vm.moveInsert(Mixer.MASTER, from, to) })
        compose.waitForIdle()
        val chain = h.vm.project.value.mixer
        assertTrue("the chain is in place", MasterProController.CHAIN.all { MasterProController.inPlace(chain.master, it) })
        h.vm.undo()
        compose.waitForIdle()
        assertEquals("one « Annuler »: the whole mixer as before", before, h.vm.project.value.mixer)
        h.vm.redo()
        compose.waitForIdle()
        assertEquals("one « Rétablir »: the whole chain", chain, h.vm.project.value.mixer)
    }

    @Test
    fun oneUndoTakesTheWholeChainOut() = oneUndoTakesItOut {}

    /** An effect of the user's to move, a stage of the chain asleep to wake: the same single step. */
    @Test
    fun oneUndoTakesItOutWithEffectsMovedAndWoken() = oneUndoTakesItOut {
        h.vm.setInsertType(Mixer.MASTER, 0, EffectType.SATURATION)
        h.vm.setInsertType(Mixer.MASTER, 1, EffectType.COMPRESSOR)
        h.vm.setInsertBypass(Mixer.MASTER, 1, true)
    }
}
