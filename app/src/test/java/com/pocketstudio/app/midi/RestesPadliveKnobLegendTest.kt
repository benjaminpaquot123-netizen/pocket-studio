package com.pocketstudio.app.midi

import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.StripInfo
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot RESTES-PADLIVE, LP-63: when I change knob 1's setting (from the knobs' sheet, on any screen), the MIDI
 * page's table shows the new setting: it shows the screen whose knobs were just changed.
 */
@RunWith(RobolectricTestRunner::class)
class RestesPadliveKnobLegendTest {
    private class Host(override var track: Int = 0) : KnobHost {
        override val project: Project = Project()
        override var live: LiveKnobs = LiveKnobs()
        override val strips: List<StripInfo> get() = com.pocketstudio.app.ui.mixerStrips(project)
        override fun apply(t: KnobTarget, value: Float) = Unit
    }

    @Test
    fun lp63TheTableShowsKnobOnesNewSetting() {
        val vm = KnobsViewModel(ApplicationProvider.getApplicationContext())
        vm.attach(Host())
        vm.screen = KnobScreen.Mixeur
        vm.open("Arturia MiniLab 3")
        vm.override(0, KnobTarget(AutoTarget.acid(8)))
        val label = vm.hint.value!!.slots[0].label
        val knobs = vm.legend(vm.legendScreen.value).first { it.tag == "knobs" }.does
        assertEquals(KnobScreen.Mixeur, vm.legendScreen.value)
        assertTrue("$label / $knobs", knobs.startsWith("$label ·"))
        // Picking another screen on the MIDI page still shows that one.
        vm.pickLegend(KnobScreen.Synthe)
        assertEquals(KnobScreen.Synthe, vm.legendScreen.value)
    }
}
