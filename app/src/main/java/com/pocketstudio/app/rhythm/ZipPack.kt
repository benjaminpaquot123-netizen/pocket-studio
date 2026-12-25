package com.pocketstudio.app.rhythm

import java.io.File
import java.io.InputStream
import java.io.SequenceInputStream
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/**
 * Sample packs shipped as a .zip: the audio files inside (any folder) are copied out under
 * plain names; nothing else is written. Guards against archives that would fill the phone.
 */
object ZipPack {
    const val MAX_ENTRY_BYTES = 64L * 1024 * 1024
    const val MAX_TOTAL_BYTES = 256L * 1024 * 1024

    /** REV-76: more entries than any sample pack holds (a zip of countless tiny entries is refused, not walked). */
    const val MAX_ENTRIES = 10_000

    /** Above this, the archive is not copied to a temporary file first: it is read as it comes (every entry inflated). */
    private const val MAX_SPILL_BYTES = 1024L * 1024 * 1024

    /** [sound]: the one sound over [MAX_ENTRY_BYTES] (C18-rythme-7); null: the whole archive is too big. */
    class TooBigException(val sound: String? = null) : Exception("archive trop grosse")

    /**
     * Blocking. Writes into [dir] (created, emptied first) the first [maxFiles] audio files of [zip]
     * in name order (not archive order: a pack lists the same way on every phone), and returns them
     * with their original names, sorted by name.
     *
     * AUDIT-3-3 / REV-221: the archive is copied next to [dir] and read by its central directory, so that only the
     * entries kept are inflated (a readme, pictures or the sounds past [maxFiles] are never decompressed).
     *
     * [onTotal]: told how many sounds [zip] holds, kept or not (C18-rythme-290).
     *
     * @throws ZipException when [zip] is no archive.
     */
    fun extractAudio(
        zip: InputStream, dir: File, maxFiles: Int, extensions: Set<String>, onTotal: (Int) -> Unit = {},
    ): List<Pair<File, String>> {
        dir.deleteRecursively()
        dir.mkdirs()
        val spill = File(dir.parentFile ?: dir, ".${dir.name}.zip-part")
        try {
            val whole = spill.outputStream().use { o -> copyAtMost(zip, o, MAX_SPILL_BYTES) }
            if (whole) {
                val file = try { ZipFile(spill) } catch (e: ZipException) { null }
                if (file != null) return file.use { extractFrom(it, dir, maxFiles, extensions, onTotal) }
            }
            // Too big to copy, or not readable by its directory (a damaged end): read as it comes, as before.
            return SequenceInputStream(spill.inputStream(), zip).use { extractStreaming(it, dir, maxFiles, extensions, onTotal) }
        } catch (e: Throwable) {
            if (e is TooBigException) dir.deleteRecursively()
            throw e
        } finally {
            spill.delete()
        }
    }

    /** Copies [from] into [to] up to [max] bytes; true when [from] ended within them. */
    private fun copyAtMost(from: InputStream, to: java.io.OutputStream, max: Long): Boolean {
        val buf = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val room = (max - total).coerceAtMost(buf.size.toLong()).toInt()
            if (room <= 0) return false
            val n = from.read(buf, 0, room)
            if (n < 0) return true
            to.write(buf, 0, n)
            total += n
        }
    }

    /** The plain file name an entry is written under, or null for an entry that is not a pack's sound. */
    private fun audioName(entryName: String, isDirectory: Boolean, extensions: Set<String>): String? {
        if (isDirectory) return null
        // Only the last part of the path, never "../" or folders: no writing outside `dir`.
        val name = entryName.substringAfterLast('/').substringAfterLast('\\')
        if (name.isEmpty() || name.startsWith(".") || name.startsWith("__MACOSX")) return null
        if (entryName.contains("__MACOSX")) return null
        val ext = name.substringAfterLast('.', "").lowercase()
        return name.takeIf { ext in extensions }
    }

    private val byName = compareBy<Pair<File, String>, String>(PackOrder) { it.second }

    private fun extractFrom(zip: ZipFile, dir: File, maxFiles: Int, extensions: Set<String>, onTotal: (Int) -> Unit): List<Pair<File, String>> {
        if (zip.size() > MAX_ENTRIES) throw TooBigException()
        // Chosen from the directory first (no data read): the first [maxFiles] names, as the stream path keeps them.
        val sounds = zip.entries().asSequence()
            .mapNotNull { e -> audioName(e.name, e.isDirectory, extensions)?.let { e to it } }
            .toList()
        onTotal(sounds.size)
        val chosen = sounds.sortedWith(compareBy(PackOrder) { it.second }).take(maxFiles.coerceAtLeast(0))
        val kept = ArrayList<Pair<File, String>>()
        var keptBytes = 0L
        chosen.forEachIndexed { i, (entry, name) ->
            val target = File(dir, "%03d.%s".format(i, name.substringAfterLast('.').lowercase()))
            keptBytes += zip.getInputStream(entry).use { copyGuarded(it, target, keptBytes, name) }
            kept += target to name
        }
        return kept.sortedWith(byName)
    }

    /** Writes [from] to [target]; the bytes written. Over the limits: [TooBigException] (the caller empties `dir`). */
    private fun copyGuarded(from: InputStream, target: File, keptBytes: Long, name: String): Long {
        var size = 0L
        target.outputStream().use { o ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = from.read(buf)
                if (n < 0) break
                size += n
                if (size > MAX_ENTRY_BYTES) throw TooBigException(name)
                if (keptBytes + size > MAX_TOTAL_BYTES) throw TooBigException()
                o.write(buf, 0, n)
            }
        }
        return size
    }

    private fun extractStreaming(zip: InputStream, dir: File, maxFiles: Int, extensions: Set<String>, onTotal: (Int) -> Unit): List<Pair<File, String>> {
        val kept = ArrayList<Pair<File, String>>()
        var keptBytes = 0L
        var count = 0
        var entries = 0
        var sounds = 0
        ZipInputStream(zip.buffered()).use { z ->
            while (maxFiles > 0) {
                val entry = z.nextEntry ?: break
                if (++entries > MAX_ENTRIES) throw TooBigException()
                val name = audioName(entry.name, entry.isDirectory, extensions) ?: continue
                sounds++
                // Full and this one comes after every kept name: not needed.
                if (kept.size >= maxFiles && PackOrder.compare(name, kept.maxWith(byName).second) >= 0) continue
                val target = File(dir, "%03d.%s".format(count++, name.substringAfterLast('.').lowercase()))
                val size = copyGuarded(z, target, keptBytes, name)
                kept += target to name
                keptBytes += size
                if (kept.size > maxFiles) {
                    val last = kept.maxWith(byName)
                    keptBytes -= last.first.length()
                    last.first.delete()
                    kept.remove(last)
                }
            }
        }
        // Lot C18T-62: not one entry in a file its directory could not open either: no archive at all (a true empty one opens).
        if (maxFiles > 0 && entries == 0) throw ZipException("not a zip archive")
        onTotal(sounds)
        return kept.sortedWith(byName)
    }
}

/** The order of a pack's sounds on the pads: by name, a number read as a number (C18-rythme-5: « 2 » before « 10 »). */
internal object PackOrder : Comparator<String> {
    override fun compare(a: String, b: String): Int {
        val x = a.lowercase()
        val y = b.lowercase()
        var i = 0
        var j = 0
        while (i < x.length && j < y.length) {
            if (x[i] in '0'..'9' && y[j] in '0'..'9') {
                val n = x.substring(i).takeWhile { it in '0'..'9' }
                val m = y.substring(j).takeWhile { it in '0'..'9' }
                val v = n.trimStart('0')
                val w = m.trimStart('0')
                val c = if (v.length != w.length) v.length.compareTo(w.length) else v.compareTo(w)
                if (c != 0) return c
                i += n.length
                j += m.length
            } else {
                if (x[i] != y[j]) return x[i].compareTo(y[j])
                i++
                j++
            }
        }
        val rest = (x.length - i).compareTo(y.length - j)
        return if (rest != 0) rest else x.compareTo(y)
    }
}
