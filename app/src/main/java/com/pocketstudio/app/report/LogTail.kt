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
     * Where a file on the phone starts (its folders and name say whose it is): /storage/…, /data/…, /sdcard/…,
     * /mnt/…, or a mark already put in its place. A name can hold any mark, so where it stops is read from what
     * follows ([after]). The app's own code (/data/app/…/libpocketstudio.so) stays: a native crash needs it.
     */
    private const val FILE = "(?:/(?:storage|sdcard|mnt|data(?!/app/))/|<chemin>|<document>)"
    private val file = Regex(FILE)
    /** A shared document (content://…): its address can carry the file's name, up to the next space (« ( ) , ' ; : » are written as they are), but for the marks that end it in the sentence. */
    private val contentUri = Regex("content://[^\\s»\"]*[^\\s»\"'),;:\\]}]")

    /**
     * Strips what could say who the user is before it leaves the phone: e-mails, URL queries, file
     * paths (as <chemin>) and document addresses (as <document>), with every folder's name in them.
     */
    fun redact(text: String): String = text
        .replace(email, "<email>")
        .replace(contentUri, "<document>")
        .lineSequence().joinToString("\n", transform = ::withoutFiles)
        .replace(query, "?…")

    /** [line] with every file's name out: after each one, only words known to be the app's or Android's are kept. */
    private fun withoutFiles(line: String): String {
        val out = StringBuilder()
        var rest = line
        while (true) {
            val start = file.find(rest) ?: return out.append(rest).toString()
            out.append(rest, 0, start.range.first).append(if (start.value == "<document>") start.value else "<chemin>")
            val name = rest.substring(start.range.last + 1)
            // What follows the name to the end of the line, else the last cause said in it, else nothing.
            val end = after.find(name)
            if (end != null) {
                rest = end.value  // up to the next file, which goes the same way
                continue
            }
            out.append(sure.findAll(name).lastOrNull()?.value.orEmpty())
            // The mark that closes a quote opened before the file: else the quote would run on to the next line.
            if (out.lastIndexOf("«") > out.lastIndexOf("»") && '»' in name) out.append('»')
            return out.toString()
        }
    }

    /**
     * A name between quote marks: « » as the app writes them, or those of the interface's language (two download
     * messages are logged as shown). The name can hold quote marks of its own (« Chanson « Zoé » de Marie »): pairs
     * inside it, a closing mark more (up to the last one before the next opening), an opening one more.
     */
    private val quotedName = Regex(
        "«[^«»\\n]*+(?:«[^«»\\n]*+»[^«»\\n]*+)*+»(?:[^«»\\n]*+»)*+|«[^«»\\n]*(?:«[^«»\\n]*»[^«»\\n]*)+\\?…|" +
            "«[^»\\n]*»(?:[^«»\\n]*+»)*+|«[^«»]*»|" +
            "„[^„“”\\n]*+(?:„[^„“”\\n]*+[“”][^„“”\\n]*+|“[^„“”\\n]*+”[^„“”\\n]*+)++[“”]|“[^“”\\n]*+(?:“[^“”\\n]*+”[^“”\\n]*+)++”|" +
            "「[^「」\\n]*+(?:「[^「」\\n]*+」[^「」\\n]*+)++」|„[^“”\\n]*[“”]|“[^”\\n]*”(?:[^“”\\n]*+”)*+|「[^」\\n]*」(?:[^「」\\n]*+」)*+|‘[^\\n]*?’(?![\\p{L}\\p{N}])|[«„“「‘][^»“”」\\n]*\\?…",
    )
    /** kotlinx.serialization copies the input it choked on (a project's JSON: track and song names). */
    private val jsonInput = Regex("(JSON input:)[^\\n]*")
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
        namedUntilCause("Téléchargement de "),
        named("Kit du pack ", " : \\d+ sons? sur les pads"),
        named("Kit (?!du pack )", " : \\d+ sons? sur les pads"),
        named("Pack (?!: )", " : aucun son| : mémoire insuffisante| : échec \\(| sur la page "),
        named("Pads prêts à jouer : ", " n'a pas pu être préparé"),
        named("Assistant : son de pack illisible \\(", "\\), son intégré à la place"),
        named("Tuto : son du kit (?:illisible|non préparé), ", " \\("),
        namedUntilCause("(?:Aperçu|Son de pack|Son de fête|Son) illisible "),
        named("Son ", " : ramené des sons mis de côté"),
        // The kind of sound stays (« Pack », « Instrument »), not which one.
        named("Écoute impossible : \\w+\\(", "\\)$"),
        // Causes of their own (MultiBanks, MySounds), in a line above or in a crash.
        named("(?:instrument absent|zone illisible|son absent) : ", "\\)(?:,|$)|$"),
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

    /** [named], for a name followed by « : <the cause> »: a name can hold « : » too. Up to where only causes known are left on the line, else up to the last « : ». */
    private fun namedUntilCause(before: String) =
        Regex(
            "(?<![\\p{L}\\p{N}])($before)(?:[^\\n]*?(?= : (?:$FILE|content://|(?:son|instrument) absent : |zone illisible : )|(?= : )(?:$CAUSE++$LINE_END|$CAUSE*+$CLOSED[:,;(]\\s{0,2}+$FAILED(?:$LINE_END|: [^\\n]*)))|[^\\n]*(?= : ))",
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
            .replace(quotedName, "«…»")
            .replace(jsonInput, "$1 …")
            .replace(packsMissing) { "${it.groupValues[1]}…${it.groupValues[2]}" }
        return withoutNames(quoted)
    }

    /** Android's own words for what went wrong with a file. */
    private const val SYSTEM = "(?:open failed|HTTP \\d{3}|errno \\d+|E(?:NOENT|ACCES|PERM|ISDIR|NOTDIR|NOSPC|IO|ROFS|BUSY|INVAL|EXIST|NAMETOOLONG|MFILE|BADF|PIPE)|" +
        "No such file(?: or directory)?|Permission denied|Operation not permitted|Is a directory|Not a directory|No space left on device|Read-only file system|File name too long|File exists)"

    /** The app's words for it: after a mark (« : », « ( », « , ») only, a name can hold them. */
    private const val APP = "(?:(?:FLAC cut|WAV too|audio too) (?:short|long)|not a (?:WAV|FLAC|zip archive)|unsupported WAV|no data chunk|no data|data not last|no moov|" +
        "bad (?:chunk|box) \\w{1,4}|picture too big|zip not moved|disk full|fichier (?:vide|illisible|absent|trop court|trop long|trop gros)|archive trop grosse|" +
        "code -?\\d{1,6}(?: SQLITE_\\w{1,40}(?:\\[\\d{1,5}])?)?|unknown error|Could not open database|[Uu]nexpected (?:EOF|end of (?:stream|file|ZLIB input stream))|error in opening zip file|zip END header not found|Not in GZIP format|" +
        "(?:renommage|suppression|lecture|écriture|ouverture) impossible|illisible|échec|mémoire insuffisante)"

    private const val DURATION = "[\\d.,]{1,12} (?:s|ms|Hz|kHz|octets|ko|Ko|Mo)"

    /** What closes the words before, then the mark that opens a cause. */
    private const val CLOSED = "[\\s»\"”')\\]]{0,4}+"
    private const val WORD_END = "(?![\\p{L}\\p{N}])"

    /** One cause, with the marks before it. */
    private const val CAUSE = "(?:$CLOSED[:,;(]?+\\s{0,2}+(?<![\\p{L}\\p{N}_.-])$SYSTEM$WORD_END|$CLOSED[:,;(]\\s{0,2}+$APP$WORD_END|$CLOSED[,:] $DURATION$WORD_END)"

    /** An exception's class. */
    private const val EXCEPTION = "(?:(?:[a-z]\\w{0,40}\\.){1,8}[\\w$]{1,60}(?:Exception|Error)|" +
        "(?:IllegalState|IllegalArgument|IO|FileNotFound|EOF|Security|NullPointer|IndexOutOfBounds|Errno|Zip|Serialization|JsonDecoding|UnsupportedOperation)Exception|OutOfMemoryError)$WORD_END"

    /** An exception, or a native library that does not load. */
    private const val FAILED = "(?:$EXCEPTION|dlopen failed(?=[ »\"”')\\]]{0,4}+$|: (?:cannot locate symbol|library|invalid ELF|\")))"

    /** The end of a line, after the marks that close it. */
    private const val LINE_END = "[ »\"”')\\]]{0,4}+\\.?$"

    /** Causes Android alone writes, kept even in the middle of what goes. */
    private val sure = Regex("(?:$CLOSED[:,;(]?+\\s{0,2}+(?<![\\p{L}\\p{N}_.-])$SYSTEM$WORD_END)++")

    /**
     * What the app or Android wrote after a file's name: the first point from which all of it, to the end of the line, is
     * causes and lengths, or an exception and its message, or the way to another file. In doubt, too much is hidden rather than too little.
     */
    private val after = Regex(
        "$CAUSE++$CLOSED\\.?\\z|" +
            "$CAUSE*+(?:$CLOSED[:,;(]\\s{0,2}+$FAILED(?:$CLOSED\\z|: [^\\n]*)|" +
            "[»\"”')\\]]{0,4}+\\s?(?:[,;] (?:copie |puis )?[«(\"]?\\s?(?=$FILE|content://)|par (?=<email>))[^\\n]*)",
    )

    private fun withoutNames(text: String) = namedLines.fold(text) { t, line -> t.replace(line, "$1…") }
}
