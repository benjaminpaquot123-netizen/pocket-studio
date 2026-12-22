package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
import java.io.File

/** CHERCHE-18, zone « morceau »: the effect chain, the master's chain and its reference song, in the app's own view model. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauEffectsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private val master get() = h.vm.project.value.mixer.master

    private fun undoStepsBackTo(before: com.pocketstudio.model.Project): Int {
        var n = 0
        while (h.vm.project.value.mixer != before.mixer && n < 12) {
            h.vm.undo()
            compose.waitForIdle()
            n++
        }
        assertEquals("Annuler comes back to the start", before.mixer, h.vm.project.value.mixer)
        return n
    }

    /** « Mettre la chaîne pro »: one button, one Annuler. */
    @Test
    fun theProChainIsOneUndoStep() {
        h.start(simple = false)
        val before = h.vm.project.value
        h.vm.masterPro.putChain()
        compose.waitForIdle()
        assertEquals("touches on Annuler for one button", 1, undoStepsBackTo(before))
    }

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

    /** The reference taken out, then Annuler: the panel names it again, its sound must be there too. */
    @Test
    fun undoingTheReferenceTakenOutBringsItsSoundBack() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p -> p.copy(mixer = p.mixer.copy(pro = (p.mixer.pro ?: com.pocketstudio.model.MasterPro()).copy(reference = "song.wav", referenceName = "Modèle", referenceLufs = -9f))) }
        }
        val app = compose.activity.application
        val file = File(app.filesDir, "references/${h.vm.projectId}.wav").apply { parentFile!!.mkdirs(); writeBytes(ByteArray(64)) }
        h.vm.masterPro.clearReference()
        compose.waitForIdle()
        h.vm.undo()
        compose.waitForIdle()
        assertEquals("the reference is named again", "Modèle", h.vm.project.value.mixer.pro?.referenceName)
        assertTrue("its sound file is gone: the panel shows a reference that cannot be heard", file.exists())
    }
}
