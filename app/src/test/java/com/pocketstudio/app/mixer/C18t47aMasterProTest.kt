package com.pocketstudio.app.mixer

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Project
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/** Lot C18T-47A: the reference song's file follows the project, « Annuler » included (C18-morceau-27). */
@RunWith(RobolectricTestRunner::class)
class C18t47aMasterProTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, "references")
    private val project = MutableStateFlow(Project())

    private val controller = MasterProController(
        CoroutineScope(Dispatchers.Unconfined), app, project,
        edit = { _, f -> project.value = project.value.copy(mixer = project.value.mixer.copy(pro = f(project.value.mixer.pro ?: MasterPro()))) },
        sync = {}, setInsertType = { _, _, _ -> }, setMonoBass = {}, projectId = { "p" },
    )

    @Before
    fun setUp() {
        val asItIs = ShadowMediaCodec.CodecConfig.Codec { input, output -> output.put(input) }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_FLAC, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, asItIs))
        dir.deleteRecursively()
        dir.mkdirs()
    }

    @After
    fun noMoreDecoder() {
        ShadowMediaCodec.clearCodecs()
        ShadowMediaExtractor.reset()
    }

    /** Two seconds of a tone, read by the phone's decoder (stood in for: it hands the samples over as they are). */
    private fun song(name: String, hz: Double): Uri {
        val uri = Uri.fromFile(File(app.cacheDir, name).apply { writeBytes(ByteArray(8)) })
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_FLAC, RATE, 1).apply {
            setLong(MediaFormat.KEY_DURATION, 2_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_8BIT)
        }
        val tone = ByteArray(RATE * 2) { i -> (128 + 40 * sin(i * 2.0 * PI * hz / RATE)).toInt().toByte() }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, uri, null), format, tone)
        return uri
    }

    private fun import(uri: Uri) {
        controller.importReference(uri)
        val until = System.currentTimeMillis() + 20_000
        while (controller.live.value.busy && System.currentTimeMillis() < until) Thread.sleep(5)
        assertEquals(null, controller.live.value.error)
    }

    /** Another song picked, then Annuler: the first one is heard again, not the second under the first one's name. */
    @Test
    fun undoingAnotherReferenceBringsTheFirstOnesSoundBack() {
        import(song("low.wav", 100.0))
        val low = project.value
        val lowBands = controller.referenceBands()!!.toList()
        import(song("high.wav", 5_000.0))
        val high = project.value
        val highBands = controller.referenceBands()!!.toList()
        assertTrue("the two songs differ", lowBands != highBands)
        project.value = low
        assertEquals("the first one's sound", lowBands, controller.referenceBands()!!.toList())
        project.value = high
        assertEquals("Rétablir: the second one's", highBands, controller.referenceBands()!!.toList())
    }

    /** The files no longer named go when the project closes; the one it names stays. */
    @Test
    fun closingTheProjectKeepsOnlyTheReferenceItNames() {
        import(song("low.wav", 100.0))
        import(song("high.wav", 5_000.0))
        val other = File(dir, "p2.wav").apply { writeBytes(ByteArray(8)) }
        controller.close()
        assertEquals("one file left", 1, dir.listFiles()!!.count { it != other })
        assertNotNull(controller.referenceBands())
        controller.clearReference()
        controller.close()
        assertEquals(listOf(other), dir.listFiles()!!.toList())
    }

    /** Witness: a reference taken out is no longer the project's, and no longer heard. */
    @Test
    fun aReferenceTakenOutIsNoLongerUsed() {
        import(song("low.wav", 100.0))
        controller.clearReference()
        assertEquals(null, project.value.mixer.pro?.reference)
        assertFalse(controller.referenceBands() != null)
    }

    /** « Mettre la chaîne pro »: everything it changes is inside one step for « Annuler » (C18-morceau-24). */
    @Test
    fun theProChainChangesEverythingInsideOneStep() {
        var steps = 0
        var inside = false
        val said = mutableListOf<Boolean>()
        MasterProController(
            CoroutineScope(Dispatchers.Unconfined), app, project, edit = { _, _ -> said += inside }, sync = {},
            setInsertType = { _, _, _ -> said += inside }, setMonoBass = { said += inside }, projectId = { "p" },
            asOneStep = { work -> steps++; inside = true; work(); inside = false },
        ).putChain()
        assertEquals("one step", 1, steps)
        assertEquals("four stages and the bass, all inside", List(5) { true }, said)
    }

    private companion object {
        const val RATE = 48_000
    }
}
