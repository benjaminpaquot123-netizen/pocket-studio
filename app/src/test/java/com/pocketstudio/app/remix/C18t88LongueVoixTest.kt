package com.pocketstudio.app.remix

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.track
import com.pocketstudio.separation.BasicPitch
import com.pocketstudio.separation.PitchNote
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import java.io.File
import java.time.Duration

/** The model that hears the notes, in its place: [count] notes, one per second. */
@Implements(BasicPitch::class)
class C18t88Pitch {
    @Implementation
    fun transcribe(model: File, mono: FloatArray, sampleRate: Int): List<PitchNote> = List(count) { PitchNote(it.toDouble(), it + 0.5, 60 + it % 12, 0.9f) }

    companion object {
        @Volatile var count = 8
    }
}

/** A sound of [seconds] for any file (no codec here). */
@Implements(AudioDecoder::class)
class C18t88Sound {
    @Implementation
    fun decode(context: Context, uri: Uri): Pcm = Pcm(FloatArray(8_000 * seconds) { 0.1f }, 1, 8_000)

    companion object {
        @Volatile var seconds = 1
    }
}

/** Lot C18T-88, AIL-15: a long voice turned into notes keeps them all, or the app says what it cuts. */
@RunWith(RobolectricTestRunner::class)
// The last package holds nothing: it gives this class a sandbox of its own. [AudioDecoder] keeps the first shadow it is given,
// and C18t35NotesImporteesTest gives it another one in the sandbox the first two packages name.
@Config(
    shadows = [C18t88Pitch::class, C18t88Sound::class],
    instrumentedPackages = ["com.pocketstudio.separation", "com.pocketstudio.app.audio", "com.pocketstudio.app.remix.c18t88"],
)
class C18t88LongueVoixTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        C18t88Pitch.count = 8
        C18t88Sound.seconds = 1
    }

    /** [count] notes heard, one per second at 120 BPM: those kept, and what is said. */
    private fun heard(count: Int, seconds: Int = 1): Pair<Int, String> {
        File(app.filesDir, "projects").deleteRecursively()
        C18t88Pitch.count = count
        C18t88Sound.seconds = seconds
        val vm = RhythmViewModel(app)
        vm.setTempo(120.0)
        vm.dismissNotice()
        vm.transcribeFile(Uri.parse("content://test/voice"))
        val until = System.currentTimeMillis() + 30_000
        while (vm.transcription.value != SampleTask.Idle) {
            assertTrue("${vm.transcription.value}", System.currentTimeMillis() < until && vm.transcription.value !is SampleTask.Failed)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        return vm.project.value.track(0).notes.notes.size to vm.notice.value.orEmpty()
    }

    /** 40 s at 120 BPM: 20 bars, a loop holds 16. */
    @Test
    fun aLongVoiceTurnedIntoNotesIsSaidCut() {
        val (kept, said) = heard(40)
        assertEquals("16 bars of two notes", 32, kept)
        assertTrue("nothing said of the notes left out: « $said »", "16" in said)
    }

    /** The file itself is read for two minutes only: said as well. */
    @Test
    fun aFileTooLongToBeHeardWholeIsSaidCut() {
        val (_, said) = heard(8, seconds = 120)
        assertTrue("« $said »", "seul le début" in said)
    }

    @Test
    fun control_aShortVoiceTurnedIntoNotesKeepsThemAll() = assertEquals(8 to "", heard(8))
}
