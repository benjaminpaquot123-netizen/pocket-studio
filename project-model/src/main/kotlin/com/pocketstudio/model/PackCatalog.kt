package com.pocketstudio.model

import java.text.Normalizer

/**
 * What « Tout télécharger » and « Tout compléter » fetch, from the published index and the packs
 * on the phone. A pack is outdated when the index has a higher [PackEntry.version] than the one
 * installed; new when the user has never seen it in the index ([seen]: ids already offered, so a
 * pack they deleted on purpose is not brought back by « Tout compléter »).
 */
object PackCatalog {
    fun outdated(index: PackIndex, installed: List<PackManifest>): List<PackEntry> {
        val have = installed.associate { it.id to it.version }
        return index.packs.filter { e -> have[e.id]?.let { it < e.version } == true }
    }

    fun missing(index: PackIndex, installed: List<PackManifest>): List<PackEntry> =
        index.packs.filter { e -> installed.none { it.id == e.id } }

    /** Every pack not on the phone or older there, smallest first (the first ones are heard sooner). */
    fun downloadAll(index: PackIndex, installed: List<PackManifest>): List<PackEntry> =
        (outdated(index, installed) + missing(index, installed)).sortedBy { it.sizeBytes }

    /** Updates of the installed packs, and the packs published since the user last looked. */
    fun complete(index: PackIndex, installed: List<PackManifest>, seen: Set<String>): List<PackEntry> =
        (outdated(index, installed) + missing(index, installed).filter { it.id !in seen }).sortedBy { it.sizeBytes }

    fun totalBytes(entries: List<PackEntry>): Long = entries.sumOf { it.sizeBytes }
}

/** The library's search: a sound of an installed pack, by its name, tags, kind or pack (accents and case ignored). */
object PackSearch {
    data class Hit(val pack: PackManifest, val sound: PackSound)

    fun find(query: String, installed: List<PackManifest>, limit: Int = 60): List<Hit> {
        val words = fold(query).split(' ').filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val hits = ArrayList<Hit>()
        for (m in installed.sortedBy { it.name }) {
            val packText = fold(m.name)
            for (s in m.sounds) {
                // Round 3, n° 33: the family's name as the app shows it too (« Snare », « Trampet »…).
                val label = SoundPacks.KIND_LABELS[s.kind].orEmpty()
                val text = fold(listOf(s.name, com.pocketstudio.model.i18n.tr(s.name), s.tags.joinToString(" "), label, com.pocketstudio.model.i18n.tr(label), s.kind, everyday(s.kind)).joinToString(" ")) + " " + packText
                if (words.all { it in text }) {
                    hits += Hit(m, s)
                    if (hits.size >= limit) return hits
                }
            }
        }
        return hits
    }

    /**
     * Lower case, no accents, words of letters and digits of any script (round 3, n° 33: « 스네어 », « 军鼓 » were nothing).
     * Only the accents of Latin, Greek and Cyrillic letters go (L34 reste 8): a Hindi vowel sign or a Japanese dakuten is
     * part of its word (« ガ » is not « カ »), so the marks stay and the text is put back together.
     */
    fun fold(s: String): String =
        Normalizer.normalize(
            plainLetters(Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(ACCENTS, ""))
                .replace(Regex("[^\\p{L}\\p{M}\\p{N}]+"), " ").trim(),
            Normalizer.Form.NFC,
        )

    /**
     * DIALOG-13 (lot BIBLIO-2): the Latin letters that carry their mark inside (no accent to take off), typed
     * without it on a plain keyboard: « cirpma » finds « çırpma » (the Turkish dotless ı), « lodz » « łódź ».
     */
    private fun plainLetters(s: String): String {
        if (s.none { it in PLAIN }) return s
        val out = StringBuilder(s.length + 4)
        for (c in s) out.append(PLAIN[c] ?: c)
        return out.toString()
    }

    private val PLAIN = mapOf('ı' to "i", 'ł' to "l", 'ø' to "o", 'đ' to "d", 'ð' to "d", 'ħ' to "h", 'ß' to "ss", 'æ' to "ae", 'œ' to "oe", 'þ' to "th")

    /**
     * DIALOG-12 (lot BIBLIO-2): the common word of each language for a sound, beside the app's own names (« alkış »,
     * the clap in Turkish). Looked up by the sound's kind or name (« clap », « Claps »); empty when none is known.
     */
    fun everyday(name: String): String = EVERYDAY_WORDS[fold(name)].orEmpty()

    private val CLAP_WORDS = listOf(
        "alkış", "el çırpma", "applause", "applaus", "applaudissements", "aplauso", "aplausos", "applauso",
        "oklaski", "klaskanie", "tepuk tangan", "tepukan", "拍手", "掌声", "박수", "ताली", "تصفيق",
    ).joinToString(" ")

    private val EVERYDAY_WORDS: Map<String, String> = mapOf("clap" to CLAP_WORDS, "claps" to CLAP_WORDS)

    private val ACCENTS = Regex("(?<=[\\p{IsLatin}\\p{IsGreek}\\p{IsCyrillic}])\\p{M}+")
}

/**
 * Downloads a list of packs one after the other: a pack that fails is tried again ([attempts],
 * waiting a little longer each time), then skipped so the others still come; a cancel stops the
 * queue. [install] is blocking and leaves nothing half-installed when it throws (PackStore.install).
 */
class PackQueue(
    private val install: (PackEntry, onProgress: (Float) -> Unit, isCancelled: () -> Boolean) -> Unit,
    private val attempts: Int = 3,
    private val pause: (Long) -> Unit = { Thread.sleep(it) },
) {
    /** [done] packs finished (installed or failed) of [count]; [fraction] of all the bytes. */
    data class Progress(val done: Int, val count: Int, val current: PackEntry?, val fraction: Float)

    data class Result(val installed: List<String>, val failed: Map<String, String>, val cancelled: Boolean)

    fun run(entries: List<PackEntry>, isCancelled: () -> Boolean, onProgress: (Progress) -> Unit): Result {
        val total = PackCatalog.totalBytes(entries).coerceAtLeast(1)
        var before = 0L
        val installed = ArrayList<String>()
        val failed = LinkedHashMap<String, String>()
        entries.forEachIndexed { i, e ->
            if (isCancelled()) return Result(installed, failed, true)
            onProgress(Progress(i, entries.size, e, before.toFloat() / total))
            var error: Throwable? = null
            for (attempt in 1..attempts) {
                error = runCatching {
                    install(e, { p -> onProgress(Progress(i, entries.size, e, (before + p * e.sizeBytes) / total)) }, isCancelled)
                }.exceptionOrNull()
                if (error == null || isCancelled()) break
                if (attempt < attempts) pause(2_000L * attempt * attempt)
            }
            if (isCancelled()) return Result(installed, failed, true)
            if (error == null) installed += e.id else failed[e.id] = error.message ?: error.javaClass.simpleName
            before += e.sizeBytes
        }
        onProgress(Progress(entries.size, entries.size, null, 1f))
        return Result(installed, failed, false)
    }
}
