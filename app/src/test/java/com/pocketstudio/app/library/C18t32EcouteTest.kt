package com.pocketstudio.app.library

import android.app.Application
import android.content.Intent
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot C18T-32, the ▶ of the sound library and of the assistant: C18-moteur-35 (from CHERCHE-18) and V1-163. */
@RunWith(RobolectricTestRunner::class)
class C18t32EcouteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val trouble = "Cette écoute n'a pas pu être préparée : réessaie dans un instant."

    private fun waitFor(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idle()
            if (System.currentTimeMillis() > end) throw AssertionError("$what: not in time")
            Thread.sleep(5)
        }
    }

    private fun library(plays: Boolean) = SoundLibraryViewModel(app).apply {
        demoSync = {}
        playForTest = { _, _ -> plays }
        kitCache[0] = Pcm(FloatArray(2 * 48_000 * 4) { 0.3f }, 2, 48_000)
    }

    @Test
    fun aLibraryPreviewStopsWhenTheHeadphonesAreUnplugged() {
        val library = library(plays = true)
        library.preview(SoundRef.Kit(0))
        waitFor("the preview") { library.playing.value != null }
        assertEquals("control: the preview plays", SoundRef.Kit(0), library.playing.value)
        app.sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        repeat(20) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(2) }
        assertNull("nothing goes on on the phone's speaker", library.playing.value)
    }

    /** V1-163: the phone refuses to play: said too (it was only written in the log). */
    @Test
    fun aPreviewThePhoneRefusesIsSaid() {
        val library = library(plays = false)
        library.preview(SoundRef.Kit(0))
        waitFor("a word about it") { library.packs.value.message != null }
        assertEquals(trouble, library.packs.value.message)
        assertNull(library.playing.value)
    }

    /** V1-163: « nulle part ailleurs »: the next page, the page before, a closed or a new assistant do not repeat it. */
    @Test
    fun aFailedPreviewIsSaidOnItsOwnPageOnly() {
        val library = library(plays = false)
        fun fail() {
            library.preview(SoundRef.Kit(0))
            waitFor("the failure said") { library.packs.value.message == trouble }
        }
        library.openWizard()
        fail()
        library.chooseStyle("jump_up")
        assertNull("still said after a style is chosen", library.packs.value.message)
        library.setMood(StarterWizard.Mood.Dark)
        fail()
        library.next()
        assertNull("still said on the next page", library.packs.value.message)
        fail()
        library.back()
        assertNull("still said on the page before", library.packs.value.message)
        fail()
        library.closeWizard()
        assertNull("still said once the assistant is closed", library.packs.value.message)
        // The style's own demo has no engine here: chosen while it is being prepared, its failure has no page left.
        library.openWizard()
        library.preview(SoundRef.StyleDemo("jump_up"))
        library.chooseStyle("jump_up")
        repeat(60) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertNull("said on a page where nothing was touched", library.packs.value.message)
    }
}
