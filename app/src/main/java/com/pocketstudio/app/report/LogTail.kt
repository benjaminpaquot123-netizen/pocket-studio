package com.pocketstudio.app.report

import android.os.Process

/** The journal joined to reports: the app's own [AppLog], plus logcat when it is readable. */
object LogTail {
    fun read(maxLines: Int = 60): String {
        val own = AppLog.dump().ifEmpty { "(journal vide)" }
        val system = readLogcat(maxLines)
        // MagicOS returns a single encrypted HKS…HKE block: useless in a report.
        return if (system.contains("(HKS)") || system.isBlank()) own else "$own\n\n--- logcat ---\n$system"
    }

    private fun readLogcat(maxLines: Int): String = runCatching {
        val process = ProcessBuilder(
            "logcat", "-d", "-t", maxLines.toString(), "--pid=${Process.myPid()}", "-v", "time",
        ).redirectErrorStream(true).start()
        val text = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor()
        redact(text.trim())
    }.getOrDefault("")

    private val email = Regex("[\\w.+-]+@[\\w-]+\\.[\\w.]+")
    private val query = Regex("\\?[^\\s]+")
    /**
     * A file on the phone (its folders and name say whose it is): /storage/…, /data/…, /sdcard/…,
     * /mnt/…, up to the end of the line or a separator (names often hold spaces and apostrophes: « Nuit d'été.wav »).
     * The app's own code (/data/app/…/libpocketstudio.so) stays: a native crash needs it.
     */
    private val path = Regex("/(storage|sdcard|mnt|data(?!/app/))/[^\\n,;:()\\[\\]«»\"]*")
    /** A shared document (content://…): its address can carry the file's name, up to the next space (« ( ) , ' ; : » are written as they are), but for the marks that end it in the sentence. */
    private val contentUri = Regex("content://[^\\s»\"]*[^\\s»\"'),;:\\]}]")

    /**
     * Strips what could say who the user is before it leaves the phone: e-mails, URL queries, file
     * paths (as <chemin>) and document addresses (as <document>).
     */
    fun redact(text: String): String = text
        .replace(email, "<email>")
        .replace(contentUri, "<document>")
        .replace(path, "<chemin>")
        .replace(query, "?…")

    /**
     * A name between quote marks: « » as the app writes them, or those of the interface's language (two download
     * messages are logged as shown). The name can hold quote marks of its own (« Chanson « Zoé » de Marie »): pairs
     * inside it, a closing mark more (up to the last one before the next opening), an opening one more.
     */
    private val quotedName = Regex(
        "«[^«»\\n]*+(?:«[^«»\\n]*+»[^«»\\n]*+)*+»(?:[^«»\\n]*+»)*+|«[^«»\\n]*(?:«[^«»\\n]*»[^«»\\n]*)+\\?…|" +
            "«[^»\\n]*»(?:[^«»\\n]*+»)*+|«[^«»]*»|„[^“”\\n]*[“”]|“[^”\\n]*”(?:[^“”\\n]*+”)*+|「[^」\\n]*」(?:[^「」\\n]*+」)*+|‘[^\\n]*?’(?![\\p{L}\\p{N}])|[«„“「‘][^»“”」\\n]*\\?…",
    )
    /** kotlinx.serialization copies the input it choked on (a project's JSON: track and song names). */
    private val jsonInput = Regex("(JSON input:)[^\\n]*")
    /** The end of a file's name that [path] left behind: it stops at a comma, a bracket or a quote mark, which a name can hold (a « » » only when no « « » opened before the path). Up to the last ending known, or to any ending just before the cause. */
    private val pathRest = Regex(
        "<chemin>(?:[,;()\\[\\]«\"]|(?<!«[^»\\n]{0,80})»)(?:[^\\n:]*\\.(?:wav|flac|ogg|opus|mp3|m4a|aac|mid|midi|json|zip|sf2|sfz|aiff?|wma|amr|mp4|m4v|mov|mkv|webm|avi|3gp|jpe?g|png|webp|heic|gif|txt|xml|pdf)\\b|[^\\n:]*\\.(?!kt|java|cpp)[\\p{L}\\p{N}]{1,8}(?=\\s*(?::|$))|[^\\n:]*\\?…)",
        setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
    )
    /** The packs a download could not bring, in brackets before « touche … », in any language ([quotedName] already cut). */
    private val packsMissing = Regex("([;；؛。][^(（\\n]*[(（])[^\\n]*(?:([)）]\\s?[:：][^\\n«]*«…»)|\\?…)")

    /**
     * The lines of [AppLog] that write a name with no quote marks around it: what comes before the
     * name, and what comes after (the figures, the cause of the error), both kept. A new line that
     * names a track, a pack or a sound goes here, or puts the name between « » (RepRestesBNamesTest).
     */
    private val namedLines = listOf(
        named("(?:Première piste|Piste) supprimée : "),
        named("Piste ajoutée : ", " \\(mélodie écrite\\)$|$"),
        named("Piste gelée : ", ", [\\d.,]+ s$"),
        named("Prise : la plus ancienne \\(", "\\) quitte les prises gardées"),
        named("Packs installés : "),
        named("Favoris illisibles, mis de côté : "),
        named("Instrument ", " : échec \\("),
        named("Banque ", " non ouverte : "),
        named("Bibliothèque ", " : \\d+ sons?$| téléchargée$"),
        named("Téléchargement de ", " : "),
        named("Kit du pack ", " : \\d+ sons? sur les pads"),
        named("Kit (?!du pack )", " : \\d+ sons? sur les pads"),
        named("Pack (?!: )", " : aucun son| : mémoire insuffisante| : échec \\(| sur la page "),
        named("Pads prêts à jouer : ", " n'a pas pu être préparé"),
        named("Assistant : son de pack illisible \\(", "\\), son intégré à la place"),
        named("Tuto : son du kit (?:illisible|non préparé), ", " \\("),
        named("(?:Aperçu|Son de pack|Son de fête|Son) illisible ", " : "),
        named("Son ", " : ramené des sons mis de côté"),
        // The kind of sound stays (« Pack », « Instrument »), not which one.
        named("Écoute impossible : \\w+\\(", "\\)$"),
        // Causes of their own (MultiBanks), in a line above or in a crash.
        named("(?:instrument absent|zone illisible) : ", "\\)(?:,|$)|$"),
    )

    /**
     * The journal is written through [redact]: a « ? » in a name has eaten what follows it, up to the next
     * space, often with the mark that ends the name (« Tu viens ?, 12.5 s » is « Tu viens ?… 12.5 s »).
     * With no end left to find, the name goes up to that « ?… » (same rule in the expressions above). An end
     * that starts with a space is never eaten: without it, the line names nothing (« Son du pad : échec »).
     */
    private fun named(before: String, after: String = "$") =
        Regex(
            "(?<![\\p{L}\\p{N}])($before)(?:[^\\n]*?(?=$after)${if (after.startsWith(" ")) "" else "|[^\\n]*\\?…"})",
            RegexOption.MULTILINE,
        )

    /**
     * For what goes to a PUBLIC GitHub issue (checklist, problem, crash): [redact], plus the names
     * of songs, projects, tracks, packs, sounds and files (between quote marks, or after the label
     * of their line: [namedLines]) and JSON excerpts. The cause of an error stays readable. The
     * shared bug report (.zip sent to someone on purpose) keeps the names.
     */
    fun forPublicIssue(text: String): String {
        // The lines first, as written: [redact] cuts from a « ? » on, the end of a line's name with it.
        val quoted = redact(withoutNames(text))
            .replace(pathRest, "<chemin>")
            .replace(quotedName, "«…»")
            .replace(jsonInput, "$1 …")
            .replace(packsMissing) { "${it.groupValues[1]}…${it.groupValues[2]}" }
        return withoutNames(quoted)
    }

    private fun withoutNames(text: String) = namedLines.fold(text) { t, line -> t.replace(line, "$1…") }
}
