package com.pocketstudio.app.report

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.engine.StreamInfo
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

/** PLANTAGE-NOMS: the public issue holds no name of a track, a pack or a sound; the error's cause stays readable. */
@RunWith(RobolectricTestRunner::class)
class RepRestesBNamesTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** What the app writes, and what the public issue must show of it. */
    private val lines = listOf(
        "Piste ajoutée : $NAME" to "Piste ajoutée : …",
        "Piste ajoutée : $NAME (mélodie écrite)" to "Piste ajoutée : … (mélodie écrite)",
        "Piste supprimée : $NAME" to "Piste supprimée : …",
        "Première piste supprimée : $NAME" to "Première piste supprimée : …",
        "Piste gelée : $NAME, 12.5 s" to "Piste gelée : …, 12.5 s",
        "Prise : la plus ancienne ($NAME) quitte les prises gardées" to "Prise : la plus ancienne (…) quitte les prises gardées",
        "Instrument $NAME : échec (instrument absent : $NAME)" to "Instrument … : échec (instrument absent : …)",
        "Instrument $NAME : échec (zone illisible : $NAME)" to "Instrument … : échec (zone illisible : …)",
        "Banque $NAME non ouverte : mémoire libre insuffisante" to "Banque … non ouverte : mémoire libre insuffisante",
        "Bibliothèque $NAME : 128 sons" to "Bibliothèque … : 128 sons",
        "Bibliothèque $NAME téléchargée" to "Bibliothèque … téléchargée",
        "Téléchargement de $NAME : HTTP 404" to "Téléchargement de … : HTTP 404",
        "Kit $NAME : 8 sons sur les pads" to "Kit … : 8 sons sur les pads",
        "Kit du pack $NAME : 8 sons sur les pads" to "Kit du pack … : 8 sons sur les pads",
        "Tuto : son du kit illisible, $NAME (bad chunk fmt)" to "Tuto : son du kit illisible, … (bad chunk fmt)",
        "Tuto : son du kit non préparé, $NAME (bad chunk fmt)" to "Tuto : son du kit non préparé, … (bad chunk fmt)",
        "Favoris illisibles, mis de côté : $NAME" to "Favoris illisibles, mis de côté : …",
        "Packs installés : $NAME, $NAME" to "Packs installés : …",
        "Écoute impossible : Pack(packId=$NAME, sound=PackSound(file=$NAME))" to "Écoute impossible : Pack(…)",
        "Aperçu illisible $NAME : HTTP 404" to "Aperçu illisible … : HTTP 404",
        "Son de pack illisible $NAME : bad chunk fmt" to "Son de pack illisible … : bad chunk fmt",
        "Son de fête illisible $NAME : bad chunk fmt" to "Son de fête illisible … : bad chunk fmt",
        "Son illisible $NAME : bad chunk fmt" to "Son illisible … : bad chunk fmt",
        "Son $NAME : ramené des sons mis de côté" to "Son … : ramené des sons mis de côté",
        "Pads prêts à jouer : $NAME n'a pas pu être préparé (bad chunk fmt)" to "Pads prêts à jouer : … n'a pas pu être préparé (bad chunk fmt)",
        "Assistant : son de pack illisible ($NAME), son intégré à la place" to "Assistant : son de pack illisible (…), son intégré à la place",
        "Pack $NAME : aucun son" to "Pack … : aucun son",
        "Pack $NAME : mémoire insuffisante" to "Pack … : mémoire insuffisante",
        "Pack $NAME : échec (HTTP 404)" to "Pack … : échec (HTTP 404)",
        "Pack $NAME sur la page B : 8 sons" to "Pack … sur la page B : 8 sons",
        "Son illisible x.wav : <chemin>, $NAME.wav: open failed: ENOENT" to "Son illisible … : <chemin>: open failed: ENOENT",
    )

    @Test
    fun everyNamedLineLosesItsNameAndKeepsItsCause() {
        for ((written, shown) in lines) for (time in listOf("", "21:04:05.678 ")) {
            assertEquals(time + shown, LogTail.forPublicIssue(time + written))
            assertEquals("applied twice", time + shown, LogTail.forPublicIssue(time + shown))
        }
        // All together, as in a journal: one line never eats the next.
        assertEquals(lines.joinToString("\n") { it.second }, LogTail.forPublicIssue(lines.joinToString("\n") { it.first }))
    }

    /** Fresh review: a bracket in a video's or a picture's name, and a « ? » in a pack's name, let the rest of the name through. */
    @Test
    fun aBracketOrAQuestionMarkInANameLetsNothingThrough() {
        for (end in listOf("mp4", "webm", "mov", "aiff", "jpg", "png")) {
            assertEquals(
                "Import : <chemin>: open failed: ENOENT",
                LogTail.forPublicIssue("Import : /storage/emulated/0/Movies/Nuit ($NAME).$end: open failed: ENOENT"),
            )
        }
        assertEquals(
            "Assistant : son de pack illisible (…), son intégré à la place",
            LogTail.forPublicIssue("Assistant : son de pack illisible ($NAME?Now), son intégré à la place"),
        )
        assertEquals("Pack … : échec (HTTP 404)", LogTail.forPublicIssue("Pack Où?$NAME : échec (HTTP 404)"))
    }

    /**
     * The journal is already through [LogTail.redact] when it is written (AppLog.add): a « ? » in a name has
     * then eaten what follows it, up to the next space, with the bracket, the comma or the quote mark that ended the name.
     */
    @Test
    fun aQuestionMarkInANameLetsNothingThroughOnceInTheJournal() {
        val root = listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory }
        val written = root.walkTopDown().filter { it.extension == "kt" }.flatMap { f -> journalLines(f.readText()) }.map(::filled).toList()
        val shown = Lang.entries.flatMap { lang ->
            I18n.lang = lang
            listOf(
                tr("Le pack « %s » n'a pas pu être téléchargé : %s.", NAME, "HTTP 404"),
                tr("%1\$s ; %2\$s (%3\$s) : touche « Tout compléter » pour réessayer.", "3 packs", "2 packs", "$NAME, $NAME"),
            )
        }
        val all = (lines.map { it.first } + written + shown).filter { NAME in it }
        assertTrue("the names are found: ${all.size}", all.size > 80)
        val leaks = listOf("$MARK ?", "$MARK?", "$MARK?Now", "$MARK d'été ? Oui", "Où ?$MARK").flatMap { name ->
            all.map { LogTail.redact(it.replace(NAME, name)) }.filter { MARK in LogTail.forPublicIssue(it) }
        }
        assertEquals("a name would reach the public issue", emptyList<String>(), leaks)
        assertEquals("Piste gelée : … 12.5 s", LogTail.forPublicIssue(LogTail.redact("Piste gelée : ❄ Tu viens ?, 12.5 s")))
        assertEquals("Pack … : échec (HTTP 404)", LogTail.forPublicIssue(LogTail.redact("Pack Tu viens ? : échec (HTTP 404)")))
    }

    /** Fresh review: a « ? » in a line that names nothing costs it neither its cause nor the line after it. */
    @Test
    fun aQuestionMarkElsewhereKeepsTheCauseAndTheNextLine() {
        for (line in listOf("Son au clavier : échec (stockage plein ?) HTTP 404", "Son du pad : échec (https://h.org/a?x=1 HTTP 404)")) {
            val journal = LogTail.redact(line)
            assertEquals(journal, LogTail.forPublicIssue(journal))
        }
        assertEquals(
            "<chemin>: open failed",
            LogTail.forPublicIssue(LogTail.redact("/storage/emulated/0/Nuit (Tu viens ?) $MARK.mp4: open failed")),
        )
        assertEquals(
            "Le pack «…» manque : HTTP 404\nMoteur : arrêt net\nLecture «…» (120 BPM)",
            LogTail.forPublicIssue(
                listOf("Le pack «Tu viens?» manque : HTTP 404", "Moteur : arrêt net", "Lecture « Nuit » (120 BPM)")
                    .joinToString("\n") { LogTail.redact(it) },
            ),
        )
    }

    /** The description of a sound to generate can hold a line break (its field takes several lines). */
    @Test
    fun aDescriptionOnTwoLinesStaysOnThePhone() {
        assertEquals(
            "Génération : «…», 8 s en 40 s\nMoteur : arrêt net",
            LogTail.forPublicIssue("Génération : « warm pad\n$MARK », 8 s en 40 s\nMoteur : arrêt net"),
        )
    }

    /** The two download messages are logged in the language of the interface, each with its own quote marks. */
    @Test
    fun theTranslatedLinesLoseTheirNamesToo() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            val one = LogTail.forPublicIssue(tr("Le pack « %s » n'a pas pu être téléchargé : %s.", NAME, "HTTP 404"))
            assertFalse("$lang: $one", one.contains(MARK))
            assertTrue("$lang: $one", one.contains("HTTP 404"))
            val many = LogTail.forPublicIssue(
                tr("%1\$s ; %2\$s (%3\$s) : touche « Tout compléter » pour réessayer.", "3 packs", "2 packs", "$NAME, $NAME (2)"),
            )
            assertFalse("$lang: $many", many.contains(MARK))
            assertTrue("$lang: $many", many.contains("3 packs") && many.contains("2 packs"))
        }
    }

    @Test
    fun theLinesWithoutANameStayWhole() {
        val plain = listOf(
            "Lecture (120 BPM)", "Son du pad : échec (bad chunk fmt)", "Son du pad : mémoire insuffisante", "Son au clavier : échec (HTTP 404)",
            "Pack : 3/5 sons sur les pads 4…", "Export : échec (disk full)", "Premier plan : son ouvert", "Son ouvert",
            "Son rouvert par Android (n° 2)", "Partie 2 retirée (3 parties → 2)", "Prise audio sur la piste 3", "Prise récupérée : 2",
            "Piste audio 2 : recalée de 120 à 128 BPM", "Écoute impossible : IOException", "Écoute impossible : mémoire pleine",
            "Pads prêts à jouer : échec (HTTP 404)", "Pads prêts à jouer : 8 sons posés", "Ma bibliothèque : modification impossible (disk full)",
            "Favoris illisibles, pas mis de côté", "Le téléphone l'a refusé, l'appli continue",
            "java.lang.IllegalStateException: Can't open the sound, it isn't there",
            "Micro : ouverture impossible (IOException: denied)",
        )
        for (line in plain) assertEquals(line, LogTail.forPublicIssue(line))
    }

    @Test
    fun theCrashAndProblemIssuesHoldNoName() {
        val log = lines.joinToString("\n") { "21:04:05.678 ${it.first}" }
        val c = IssueReport.Context("v1", "phone", StreamInfo(), null, log)
        val crash = "Thread main\njava.io.IOException: instrument absent : $NAME\n\tat a.b.C(D.kt:3)\n$log"
        val dir = Files.createTempDirectory("names").toFile()
        File(dir, "applog-previous.txt").writeText(log)
        val told = listOf(
            IssueReport.problemIssue("Ça coupe", c), IssueReport.crashIssue(crash, c), IssueReport.recetteIssue("M1", listOf("ok"), c),
        ).map { u -> u.getQueryParameter("title") + "\n" + u.getQueryParameter("body") } + AppLog.previous(dir)
        for (text in told) assertFalse(text, text.contains(MARK))
        assertTrue(told[1], told[1].contains("instrument absent"))
        assertTrue(told[3], told[3].contains("HTTP 404"))
    }

    /**
     * Every line the app writes, read in its sources: the parts that hold a name are filled with one,
     * the others with a figure. A new line that would send a name out turns this red.
     */
    @Test
    fun noLineOfTheAppSendsANameOut() {
        val root = listOf(File("src/main/java"), File("app/src/main/java")).first { it.isDirectory }
        val written = root.walkTopDown().filter { it.extension == "kt" }.flatMap { f -> journalLines(f.readText()) }.toList()
        assertTrue("the lines are found: ${written.size}", written.size > 150)
        val named = written.map(::filled).filter { MARK in it }
        assertTrue("the names are found: ${named.size}", named.size > 50)
        val leaks = named.filter { MARK in LogTail.forPublicIssue(it) }
        assertEquals("a name would reach the public issue", emptyList<String>(), leaks)
    }

    /** The texts given to AppLog.add, with their « ${…} » whole (they may hold quotes of their own). */
    private fun journalLines(source: String): List<String> = Regex("AppLog\\.add\\(\\s*\"").findAll(source).map { m ->
        val out = StringBuilder()
        var i = m.range.last + 1
        var depth = 0
        while (i < source.length && (depth > 0 || source[i] != '"')) {
            if (source.startsWith("\${", i) && depth == 0) { depth = 1; out.append("\${"); i += 2; continue }
            if (depth > 0) when (source[i]) { '{' -> depth++; '}' -> depth-- }
            out.append(source[i++])
        }
        out.toString()
    }.toList()

    private fun filled(line: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < line.length) {
            if (line[i] != '$') { out.append(line[i++]); continue }
            val start = i
            if (line.getOrNull(i + 1) == '{') {
                var depth = 0
                i++
                do { when (line[i]) { '{' -> depth++; '}' -> depth-- }; i++ } while (depth > 0 && i < line.length)
            } else {
                i++
                while (i < line.length && (line[i].isLetterOrDigit() || line[i] == '_')) i++
            }
            val part = line.substring(start, i).trim('$', '{', '}')
            // A whole SoundRef is written as its class prints it.
            out.append(if (part == "ref") "Pack(packId=$NAME)" else if (holdsAName(part)) NAME else "1")
        }
        return out.toString()
    }

    private fun holdsAName(part: String): Boolean =
        NOT_NAMES.none { it in part } && Regex("(^|\\.)(name|file|pack|aside|wanted|packId)$|^(bank|pack|kit|m|sound)\\.id$|installed\\.joinToString").containsMatchIn(part)

    private companion object {
        const val MARK = "Zorglub"
        const val NAME = "$MARK d'été"

        /** « name » of a fixed choice of the app (a style, a cause), not of something of the user's. */
        val NOT_NAMES = listOf("simpleName", "style.name", "result.name")
    }
}
