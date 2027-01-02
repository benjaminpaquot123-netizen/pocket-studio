package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Scale
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StudioDrums
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-60 (358, 360, 387): a kit changed under a written 808 line, over the 808 bass, over effects set by hand. */
@RunWith(RobolectricTestRunner::class)
class C18t60KitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    /** The note the first 808 hit sounds at. */
    private fun RhythmViewModel.firstNote(): Float {
        val hit = project.value.drums.lanes[StudioDrums.LANE_808].hits.toSortedMap().values.first()
        return project.value.padVoices.getValue(StudioDrums.LANE_808).param(PadVoice.TUNE)!! + hit.pitch
    }

    /** An 808 line under « Trap (808) », then « Drill (808) »: the note before and after. */
    private fun trapThenDrill(harmony: Harmony?): Pair<Float, Float> {
        val vm = vm()
        harmony?.let { h -> vm.session.edit { p -> p.copy(harmony = h) } }
        vm.chooseKit("kit808:trap")
        vm.selectPad(StudioDrums.LANE_808)
        if (vm.project.value.drums.lanes[StudioDrums.LANE_808].hits.isEmpty()) vm.toggleStep(0)
        val before = vm.firstNote()
        vm.chooseKit("kit808:drill")
        return before to vm.firstNote()
    }

    @Test
    fun anotherKitLeavesTheNotesOfAWritten808Line() {
        val (before, after) = trapThenDrill(null)
        assertEquals("note heard", before, after, 0.01f)
    }

    @Test
    fun control_withAKeyTheNotesStay() {
        val (before, after) = trapThenDrill(Harmony(9, Scale.Minor))
        assertEquals("note heard", before, after, 0.01f)
    }

    /** The 808 of a trap song of the assistant after « Kit ▾ » › [kit], with the message shown. */
    private fun kitOnTrap(kit: String): Pair<Int?, String> {
        val vm = vm()
        val style = StarterWizard.style("trap")!!
        val parts = StarterWizard.defaultParts(style).associateWith { part -> StarterWizard.soundsFor(part, style).first() }
        val song = StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
        vm.session.edit { song }
        assertEquals(PadVoice.BASS_808, vm.project.value.padVoices[StudioDrums.LANE_808]?.kind)
        vm.chooseKit(kit)
        return vm.project.value.padVoices[StudioDrums.LANE_808]?.kind to vm.done.value.orEmpty()
    }

    @Test
    fun theDrumAndBassKitKeepsThe808BassOrSaysSo() {
        val (kind, message) = kitOnTrap("kitdnb:jump_up")
        assertTrue("voice $kind, message « $message »", kind == PadVoice.BASS_808 || "808" in message)
    }

    @Test
    fun control_anOrdinaryKitKeepsThe808Bass() {
        val (kind, message) = kitOnTrap("builtin:3")
        assertTrue("the kit was put: « $message »", "Studio" in message)
        assertEquals(PadVoice.BASS_808, kind)
    }

    /** The reverb sent from the snare's strip (no effect on it), after [kit]. */
    private fun snareReverbAfter(kit: String): Float {
        val vm = vm()
        val ch = Mixer.padChannel(StarterWizard.Role.Snare.lane)
        vm.chooseKit("builtin:3")
        vm.setSend(ch, 0, 0.6f)
        vm.chooseKit(kit)
        return vm.project.value.mixer.channels[ch].sends[0]
    }

    @Test
    fun theDrumAndBassKitKeepsTheReverbSetOnTheSnare() = assertEquals(0.6f, snareReverbAfter("kitdnb:jump_up"), 0.001f)

    /** Control: another built-in kit leaves it alone. */
    @Test
    fun control_theClassicKitKeepsTheReverbSetOnTheSnare() = assertEquals(0.6f, snareReverbAfter("builtin:1"), 0.001f)
}
