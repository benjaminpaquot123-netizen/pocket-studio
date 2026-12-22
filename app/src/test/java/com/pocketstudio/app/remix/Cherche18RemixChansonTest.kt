package com.pocketstudio.app.remix

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerateActions
import com.pocketstudio.app.generate.GenerateScreen
import com.pocketstudio.app.generate.GenerateState
import com.pocketstudio.app.generate.GenerateUi
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import java.security.MessageDigest
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red tests, nothing repaired): the sound model's check, and a song separated twice. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixChansonTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theCheckOfTheSoundModelCanBeCancelled() {
        val ui = GenerateUi(installed = true, download = ModelDownload.Idle, state = GenerateState.Checking, prompt = "warm pad", seconds = 8f, result = null, resultSeconds = 8.0)
        compose.setContent { PocketStudioTheme { GenerateScreen(ui, GenerateActions()) } }
        compose.onNodeWithTag("generate_cancel").assertExists()
    }

    @Test
    fun theSameSongSeparatedAgainUnderItsNewNameTakesIt() {
        val spec = SeparationModel.SPEC
        val work = SeparationService.work
        val model = ByteArray(50_000) { (it % 251).toByte() }
        val sha = MessageDigest.getInstance("SHA-256").digest(model).joinToString("") { "%02x".format(it) }
        try {
            SeparationJob.set(SeparationState.Idle)
            SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", sha, model.size.toLong())
            SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(model)
            SeparationService.work = SameSound
            assertEquals("Piste 01", separated("Piste 01"))
            assertEquals("the song kept its old name, the one of the file just chosen is nowhere", "Ma chanson", separated("Ma chanson"))
        } finally {
            SeparationService.work = work
            SeparationModel.SPEC = spec
            SeparationJob.set(SeparationState.Idle)
            listOf("stems", "models", "separation").forEach { File(app.filesDir, it).deleteRecursively() }
        }
    }

    /** Separates the file called [name] and gives the name of the song then kept. */
    private fun separated(name: String): String {
        SeparationJob.set(SeparationState.Idle)
        SeparationService.separate(app, Uri.parse("content://test/$name.mp3"), name)
        Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1)
        val until = System.currentTimeMillis() + 30_000
        while (SeparationJob.state.value !is SeparationState.Done) {
            assertTrue("never done: ${SeparationJob.state.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
        return (SeparationJob.state.value as SeparationState.Done).set.name
    }

    private object SameSound : SeparationService.Work {
        override val available = true
        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            target.parentFile?.mkdirs()
            target.writeBytes(ByteArray(4096))
            return AudioDecoder.RawAudio(target, 2, 44_100, 12L * 44_100)
        }
        override fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String> {
            outDir.mkdirs()
            Demucs.STEMS.forEach { File(outDir, "$it.wav").writeBytes(ByteArray(64)) }
            return SeparationResult.Ok to ""
        }
        override fun analyse(dir: File) = SongInfo(bpm = 124.0, firstBeat = 0.1, root = 9, minor = true)
        override fun availableMemory(context: Context) = Long.MAX_VALUE
    }
}
