package com.pocketstudio.app.download

import com.pocketstudio.model.i18n.tr
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** A big file hosted on a release, checked by size and SHA-256 before anything parses it. */
data class VerifiedFile(val url: String, val fileName: String, val sha256: String, val sizeBytes: Long) {
    val sizeLabel: String get() = tr("%d Mo", (sizeBytes + 500_000) / 1_000_000)
}

object VerifiedDownload {
    class CancelledException : IOException(tr("annulé"))

    /** The connection or the server's fault: trying again later may do. */
    open class NetworkException(message: String) : IOException(message)

    /** The server refused; its code is for the log only (forUser() says it in the interface's words). */
    class ServerException(code: Int) : NetworkException("HTTP $code")

    /** The phone has no room for what is still to come: said before anything is asked of the server. */
    class NoRoomException(message: String) : IOException(message)

    /** Bytes [target] still has to receive: a cut download only asks for the rest. */
    private fun remaining(spec: VerifiedFile, target: File): Long {
        if (target.length() == spec.sizeBytes) return 0L
        return spec.sizeBytes - came(spec, partOf(target))
    }

    /** One lock a file: two downloads of the same one (the Remix's and the Découpe's model) share its `.part`. */
    private val turns = java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.locks.ReentrantLock>()

    private fun partOf(target: File) = File(target.parentFile, target.name + ".part")

    private fun came(spec: VerifiedFile, part: File) = if (part.isFile && part.length() in 1 until spec.sizeBytes) part.length() else 0L

    /** Throws [NoRoomException], with the Mo to free, when [free] bytes do not hold what [files] still have to receive. */
    fun checkRoom(files: List<Pair<VerifiedFile, File>>, free: Long) {
        val missing = files.sumOf { (spec, target) -> remaining(spec, target) } - free
        if (missing > 0) throw NoRoomException(tr("Stockage plein : libère %d Mo pour le modèle, puis relance.", (missing + 999_999) / 1_000_000))
    }

    /**
     * Blocking (background). [onProgress] 0..1. Throws on network error, cancel or a wrong file.
     * [resume]: what a cut connection already brought stays in `<target>.part` and the next call
     * asks the server for the rest only (HTTP Range); a cancel or a wrong file still starts over.
     * [keepWhenStopped]: true when the stop is not the user's (Android's daily limit): what came is kept too.
     * The same [target] asked for twice at once: the second waits for the first, then takes its file (S-30-2).
     */
    fun fetch(
        spec: VerifiedFile, target: File, onProgress: (Float) -> Unit, isCancelled: () -> Boolean = { false }, resume: Boolean = false,
        keepWhenStopped: () -> Boolean = { false },
    ): File {
        val turn = turns.getOrPut(target.absolutePath) { java.util.concurrent.locks.ReentrantLock() }
        var waited = false
        while (!turn.tryLock(if (waited) 200L else 0L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
            waited = true
            if (isCancelled()) throw CancelledException()
        }
        try {
            if (waited && verify(spec, target)) {
                onProgress(1f)
                return target
            }
            return fetchAlone(spec, target, onProgress, isCancelled, resume, keepWhenStopped)
        } finally {
            turn.unlock()
        }
    }

    private fun fetchAlone(
        spec: VerifiedFile, target: File, onProgress: (Float) -> Unit, isCancelled: () -> Boolean, resume: Boolean, keepWhenStopped: () -> Boolean,
    ): File {
        target.parentFile!!.mkdirs()
        val part = partOf(target)
        var have = if (resume) came(spec, part) else 0L
        if (have == 0L) part.delete()
        val connection = (URL(spec.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            if (have > 0) setRequestProperty("Range", "bytes=$have-")
        }
        // A network error keeps what came (resume); a refused range or a wrong file does not.
        var keep = resume
        try {
            val code = connection.responseCode
            if (code == 416) keep = false
            if (code == 200) have = 0L // the server sends it all again
            else if (code != 206 || have == 0L) throw ServerException(code)
            val digest = MessageDigest.getInstance("SHA-256")
            if (have > 0) part.inputStream().use { input ->
                val buffer = ByteArray(256 * 1024)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
            var done = have
            connection.inputStream.use { input ->
                java.io.FileOutputStream(part, have > 0).use { out ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        if (isCancelled()) {
                            keep = resume && keepWhenStopped()
                            throw CancelledException()
                        }
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        digest.update(buffer, 0, n)
                        done += n
                        if (done > spec.sizeBytes) {
                            keep = false
                            throw IOException(tr("fichier abîmé (empreinte différente)"))
                        }
                        onProgress((done.toFloat() / spec.sizeBytes).coerceAtMost(1f))
                    }
                    out.fd.sync()
                }
            }
            // The connection ended early without an error: what came is kept for the next try.
            if (done < spec.sizeBytes) throw NetworkException(tr("connexion coupée"))
            keep = false
            if (hex(digest.digest()) != spec.sha256) throw IOException(tr("fichier abîmé (empreinte différente)"))
            if (!part.renameTo(target)) throw IOException(tr("écriture impossible"))
            return target
        } finally {
            connection.disconnect()
            if (!keep) part.delete()
        }
    }

    /** Re-checks an installed file before parsing it; one that goes away meanwhile is not there (any other read error is still thrown). */
    fun verify(spec: VerifiedFile, file: File): Boolean {
        if (file.length() != spec.sizeBytes) return false
        return try {
            sha256(file) == spec.sha256
        } catch (e: FileNotFoundException) {
            // Also thrown for a file still there that will not open (no descriptor left): that one is not to be deleted.
            if (file.exists()) throw e
            false
        }
    }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return hex(digest.digest())
    }

    fun sha256Of(text: String): String = hex(MessageDigest.getInstance("SHA-256").digest(text.toByteArray()))

    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
}
