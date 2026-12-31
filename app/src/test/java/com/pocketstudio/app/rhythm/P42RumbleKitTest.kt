package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** S-87-4: changing the kit says the « Rumble » that stays, as it says the 808. */
@RunWith(RobolectricTestRunner::class)
class P42RumbleKitTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun french() = run { I18n.lang = Lang.FR }

    /** The song plays [voices] (pad → voice), then a kit with sounds on [kit] is put; what the app says. */
    private fun said(voices: Map<Int, PadVoice>, kit: List<Int> = listOf(0, 2), played: Set<Int> = voices.keys): String {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { p ->
            p.copy(padVoices = voices, drums = played.fold(p.drums) { d, lane -> if (d.lanes[lane].hits.isEmpty()) d.toggle(lane, 2) else d })
        }
        vm.putKit(kit.map { it to PadSample("k$it.wav", "K$it") }, "House")
        for ((lane, v) in voices) {
            val stays = lane in played && (v.kind == PadVoice.BASS_808 || lane !in kit)
            assertEquals("pad ${lane + 1}", stays, lane in vm.project.value.padVoices)
        }
        return vm.done.value.orEmpty()
    }

    private val rumble = PadVoice(PadVoice.RUMBLE)
    private val bass = PadVoice(PadVoice.BASS_808)

    @Test
    fun theRumbleThatStaysIsSaid() =
        assertEquals("Fait : kit House. Ton « Rumble » reste sur le pad 8.", said(mapOf(7 to rumble)))

    @Test
    fun the808AndTheRumbleThatStayAreBothSaid() {
        val lane = StudioDrums.LANE_808
        val other = if (lane == 7) 8 else 7
        assertEquals("Fait : kit House. Ta basse 808 reste sur le pad ${lane + 1}, ton « Rumble » sur le pad ${other + 1}.", said(mapOf(lane to bass, other to rumble)))
    }

    @Test
    fun control_aRumbleTheKitReplacesOrNobodyPlaysIsNotSaid() {
        assertEquals("Fait : kit House sur les 16 pads", said(mapOf(7 to rumble), kit = listOf(0, 7)))
        assertEquals("Fait : kit House sur les 16 pads", said(mapOf(7 to rumble), played = emptySet()))
    }

    @Test
    fun control_the808AloneIsSaidAsBefore() =
        assertEquals("Fait : kit House. Ta basse 808 reste sur le pad ${StudioDrums.LANE_808 + 1}.", said(mapOf(StudioDrums.LANE_808 to bass)))

    /** In every language: the pad's number and the kit's name are there, and nothing is left in French. */
    @Test
    fun theRumbleIsSaidInEveryLanguage() {
        for (l in Lang.entries - Lang.FR) {
            I18n.lang = l
            for (text in listOf(said(mapOf(7 to rumble)), said(mapOf(StudioDrums.LANE_808 to bass, 7 to rumble)))) {
                assertTrue("${l.code}: $text", "House" in text && "8" in text.replace("808", "") && "reste sur" !in text && "Fait" !in text)
            }
        }
    }
}
