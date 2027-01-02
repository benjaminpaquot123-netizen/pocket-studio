package com.pocketstudio.bentest

import android.content.Context
import android.net.Uri
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * MS29-01: « Moteur seul »'s sounds are the app's own, read on the phone, never shipped twice (no audio in git): a
 * default sound (assets packs-defaut/, named by its sha256) or a built-in kit voice rendered as the sound library
 * renders it. The same samples as scripts/bench/moteur-seul.py's `synth` on Linux.
 */
internal object MoteurSeulSons {
    private const val INDEX = "packs-defaut/index.txt"
    private const val KIT_FRAMES = 72000L

    /** The default sound whose sha256 starts with [sha16], decoded; its channel count must be [canaux]. */
    fun defaut(ctx: Context, sha16: String, canaux: Int): FloatArray {
        val chemin = ctx.assets.open(INDEX).bufferedReader().use { r ->
            r.readLines().map { it.trim().split(' ') }.filter { it.size == 2 && it[1].startsWith(sha16) }
        }.singleOrNull()?.get(0) ?: error("default sound $sha16 not in the app")
        val copie = File(ctx.cacheDir, "moteur-seul/$sha16.flac")
        if (!copie.isFile) {
            copie.parentFile?.mkdirs()
            val tmp = File(copie.path + ".tmp")
            ctx.assets.open("packs-defaut/$chemin").use { i -> tmp.outputStream().use { i.copyTo(it) } }
            tmp.renameTo(copie)
        }
        val pcm = AudioDecoder.decode(ctx, Uri.fromFile(copie))
        check(pcm.channels == canaux) { "default sound $sha16: ${pcm.channels} channels, $canaux expected" }
        return pcm.data
    }

    /** Kit voice [voix] as the sound library makes it (kit v3, 120 BPM, one hit, silent end dropped), stereo. */
    suspend fun kit(voix: Int): FloatArray {
        val job = withContext(Dispatchers.Default) { OfflineExport(preview = true) }
        val data = try {
            withContext(Dispatchers.Main) {
                NativeEngine.captureInto(job) {
                    NativeEngine.setKitVersion(Project.KIT_V3)
                    NativeEngine.setTempo(120.0)
                    NativeEngine.setPatternSteps(16)
                    NativeEngine.setDrumHit(voix, 0, 1f)
                }
            }
            withContext(Dispatchers.Default) { job.renderToArray(KIT_FRAMES, 0) }
        } finally {
            withContext(NonCancellable + Dispatchers.Main) { job.close() }
        }
        return if (data.isEmpty()) data else SoundLibraryViewModel.trimSilence(data)
    }

    /** [data] cut or padded with silence to [frames] frames of [canaux] channels. */
    fun ajuste(data: FloatArray, frames: Int, canaux: Int): FloatArray = data.copyOf(frames * canaux)

    /** sha256 of [data] as float32 little-endian (the .f32 files ps_live reads). */
    fun sha256(data: FloatArray): String {
        val b = ByteBuffer.allocate(data.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        data.forEach { b.putFloat(it) }
        return MessageDigest.getInstance("SHA-256").digest(b.array()).joinToString("") { "%02x".format(it) }
    }
}
