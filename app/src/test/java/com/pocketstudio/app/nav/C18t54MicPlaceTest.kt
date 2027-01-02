package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.rhythm.RecordTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-079: the ●'s « Micro » asks first where in the song the take goes, then records. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t54MicPlaceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    @Test
    fun theMicrophoneAsksWhereInTheSongBeforeItRecords() {
        h.start(simple = true)
        shell.tap("tab_simple_Rythme")
        shell.tap("top_record")
        shell.tap("record_choice_mic")
        assertTrue("nothing asks where the take goes", shell.has("record_place"))
        assertNull("it records already", h.vm.audioRecording.value)
        shell.tap("record_place_part_1")
        shell.tap("record_place_go")
        assertEquals(RecordTarget(song = true, fromPart = 1), h.vm.recordTarget.value)
        assertTrue("the voice's page opens", shell.has("audio_tracks"))
        assertEquals(1, h.vm.project.value.audioTracks.size)
    }
}
