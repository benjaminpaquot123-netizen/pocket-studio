package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * L26, REV-147 m14: « Kit ▾ › Studio » emptied every pad, the sounds the user recorded or imported too.
 * A built-in kit replaces the sounds an earlier kit put on the pads; the user's own sounds stay.
 */
@RunWith(RobolectricTestRunner::class)
class L26KitKeepsOwnSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun aBuiltInKitKeepsTheUsersOwnSoundsAndReplacesAnEarlierKits() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p ->
            p.copy(
                drums = p.drums
                    .withSample(3, PadSample("mine.wav", "Clap de cuisine"))
                    .withSample(5, PadSample("kit.wav", DefaultNames.kitPad("Rock", 5))),
            )
        }
        vm.chooseKit("builtin:${Project.KIT_V3}")
        val lanes = vm.project.value.drums.lanes
        assertEquals("the user's own sound stays on its pad", "mine.wav", lanes[3].sample?.file)
        assertNull("the earlier kit's sound gives way to the new kit", lanes[5].sample)
    }

    /** Fresh review: a library sound named like a kit voice, or a name of the user's with « · », is still theirs. */
    @Test
    fun soundsOnlyNamedLikeAKitsStay() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val pads = DefaultNames.KIT_PADS
        vm.session.edit { p ->
            p.copy(
                drums = p.drums
                    .withSample(0, PadSample("lib.wav", DefaultNames.KIT_VOICES[0]))
                    .withSample(2, PadSample("voix.wav", "Ma voix · ${pads[0]}")),
            )
        }
        vm.chooseKit("builtin:${Project.KIT_V3}")
        val lanes = vm.project.value.drums.lanes
        assertEquals("a library « ${DefaultNames.KIT_VOICES[0]} » stays", "lib.wav", lanes[0].sample?.file)
        assertEquals("« Ma voix · ${pads[0]} » on pad 3 stays", "voix.wav", lanes[2].sample?.file)
    }
}
