package com.pocketstudio.bentest

import java.io.File
import java.io.FileOutputStream

/**
 * BenStudio Test's logbook on the phone's disk (docs/PLAN-TEST-APK.md, « Le passage tient debout
 * tout seul »): one line per event, written and synced as it happens, so that what the robot did
 * outlives a crash of the app. A line: time, kind, step, text (tabs and line breaks escaped).
 */
class Carnet(val file: File, private val clock: () -> Long = System::currentTimeMillis) {
    data class Ligne(val atMs: Long, val kind: String, val step: String, val text: String)

    /** The step running now ([Passage] sets it): a line written with no step's name during it carries this one (v18-9). */
    @Volatile
    var etape: String? = null

    @Synchronized
    fun add(kind: String, step: String, text: String = "") {
        if (kind == FEU) Feux.garde(text)?.let { return add(kind, step, it) }
        file.parentFile?.mkdirs()
        val named = if (step.isEmpty() && kind != PARTIE && kind != FINI && kind != PASSAGE) etape ?: step else step
        val line = listOf(clock().toString(), kind, named, text).joinToString("\t") { escape(it) } + "\n"
        FileOutputStream(file, true).use { out ->
            out.write(line.toByteArray(Charsets.UTF_8))
            // On the disk before the next move: the step that crashes the app is the one the logbook names.
            runCatching { out.fd.sync() }
        }
    }

    /** Robot R1 (D2, D22): the lines of the run of now only, from its [PASSAGE] mark (all of them in a logbook with no mark). */
    @Synchronized
    fun lines(): List<Ligne> = duPassage(toutes())

    /** Every line of the file, the runs before the last one too. */
    @Synchronized
    fun toutes(): List<Ligne> = if (!file.isFile) emptyList() else lire(file.readText(Charsets.UTF_8))

    /** A new run begins (a button of the menu, never a pick-up after a close): played under [version]. */
    fun nouveauPassage(version: String) = add(PASSAGE, "", version)

    /** The logbook kept aside when the app was updated ([ouvrir]). */
    val avantFile: File get() = File(file.parentFile, AVANT)

    /** What was played before the run of now: the logbook of the version before, then this file's earlier runs. */
    @Synchronized
    fun anciennes(): List<Ligne> {
        val kept = if (avantFile.isFile) lire(avantFile.readText(Charsets.UTF_8)) else emptyList()
        val all = toutes()
        val mark = all.indexOfLast { it.kind == PASSAGE }
        return kept + if (mark > 0) all.subList(0, mark) else emptyList()
    }

    @Synchronized
    fun clear() {
        file.delete()
    }

    companion object {
        const val DEBUT = "debut"
        const val REUSSI = "reussi"
        const val ECHEC = "echec"
        const val PLANTAGE = "plantage"
        const val MESURE = "mesure"
        const val NOTE = "note"

        /** A step whose timing is skewed (the app left the front): its lights are not counted. */
        const val FAUSSE = "fausse"
        const val FINI = "fini"
        /** A step's light: « vert;why », « orange;why »… (Feu.mot first). */
        const val FEU = "feu"

        /** An answer to a question of the banner: « verdict;capture;comment » (Oreille.kt). */
        const val REPONSE = "reponse"

        /** « Écoute au micro »'s numbers: « bruit;csv », « courbe;csv », « empreinte;style;… », « anomalie;… » (EcouteMicro.kt). */
        const val MICRO = "micro"

        /** A part of a long run (V3, parts of [Passage.partie] tests): « debut », then « fin k/n » when it is played. */
        const val PARTIE = "partie"
        const val PARTIE_DEBUT = "debut"

        /** A run's beginning: its text is the version it is played with (robot R1). */
        const val PASSAGE = "passage"

        /** « Refaire ce paquet »: what the ids in the text (one space between) wrote before this line is their first try. */
        const val REFAIT = "refait"

        /** The logbook of the version before an update, kept apart (it goes in the report zip under this name too). */
        const val AVANT = "carnet-avant.tsv"

        /** The version the logbook was written with, next to it. */
        const val VERSION = "carnet-version.txt"

        /** The lines from the last [PASSAGE] mark (included), or all of them with no mark. */
        fun duPassage(lines: List<Ligne>): List<Ligne> {
            val mark = lines.indexOfLast { it.kind == PASSAGE }
            return if (mark <= 0) lines else lines.subList(mark, lines.size)
        }

        /**
         * The logbook [name] in [dir], opened by the app at [version] (robot R1, D2): one written by another version is
         * moved, whole, to the end of [AVANT] and the new version starts with an empty logbook.
         */
        fun ouvrir(dir: File, version: String, name: String = "carnet.tsv", clock: () -> Long = System::currentTimeMillis): Carnet {
            val c = Carnet(File(dir, name), clock)
            synchronized(Carnet::class.java) {
                runCatching {
                    val vFile = File(dir, VERSION)
                    val before = if (vFile.isFile) vFile.readText(Charsets.UTF_8).trim() else ""
                    if (before == version) return@runCatching
                    if (c.file.isFile && c.file.length() > 0) {
                        val text = c.file.readText(Charsets.UTF_8)
                        // A logbook with no mark says which version wrote it (« ? » when nothing says it).
                        val head = if (lire(text).firstOrNull()?.kind == PASSAGE) "" else
                            listOf((lire(text).firstOrNull()?.atMs ?: 0L).toString(), PASSAGE, "", before.ifEmpty { "?" }).joinToString("\t") { escape(it) } + "\n"
                        // Appended: two updates before a report keep both logbooks (each opens with its mark).
                        c.avantFile.appendText(head + text, Charsets.UTF_8)
                        c.file.delete()
                    }
                    dir.mkdirs()
                    vFile.writeText(version, Charsets.UTF_8)
                }
            }
            return c
        }

        /** A logbook's text read back (a report zip's carnet.tsv too). */
        fun lire(text: String): List<Ligne> = text.lines().mapNotNull { raw ->
            // A line cut by the crash itself (half written) is left out.
            val f = raw.split('\t')
            if (f.size != 4) return@mapNotNull null
            val at = f[0].toLongOrNull() ?: return@mapNotNull null
            Ligne(at, unescape(f[1]), unescape(f[2]), unescape(f[3]))
        }

        private fun escape(s: String) = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "")

        private fun unescape(s: String): String = buildString(s.length) {
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '\\' && i + 1 < s.length) {
                    when (s[i + 1]) {
                        't' -> append('\t')
                        'n' -> append('\n')
                        else -> append(s[i + 1])
                    }
                    i += 2
                } else {
                    append(c)
                    i++
                }
            }
        }
    }
}

/** A step of a run: its name in the logbook, what Benjamin reads, its longest time, and the work (its result in a few words). */
class Etape(val name: String, val label: String, val maxMs: Long, val work: (deadlineMs: Long) -> String)

/** A step went past its longest time. */
class EtapeTropLongue(message: String) : RuntimeException(message)

/**
 * A run of [etapes] written in [carnet], that picks up where it stopped: a step begun and never
 * ended is the one the app died in, noted as a crash ([crashText]: what the app kept of it), and the
 * run goes on with the next one. A failed step never stops the others.
 */
class Passage(
    private val carnet: Carnet,
    val etapes: List<Etape>,
    private val clock: () -> Long = System::currentTimeMillis,
    private val crashText: () -> String? = { null },
    /** Hears each step the app died in, once noted (the clues of what the screen shows now). */
    private val onCrash: (String) -> Unit = {},
    /** Notes « Test 3 sur 12 : réussi / raté » after each step (the robot's runs). */
    private val compteur: Boolean = false,
    /** Parts of at most this many tests (0: the whole list at once). */
    val partie: Int = 0,
    /** Hears each step before it begins, with whether the last test ended failed or crashed. */
    private val avant: (Etape, Boolean) -> Unit = { _, _ -> },
    /** Why the app died since [Long] (Android's exit reason), for a crash with nothing read. */
    private val raisonPlantage: (Long) -> String = { Reprise.APPLI_TUEE },
) {
    /** How many tests this run launches (the list after the retest's cut). */
    val total: Int get() = etapes.size

    /** « Test [numero] sur [total] »: the place of [e] in the launched list (1 for the first). */
    fun numero(e: Etape): Int = etapes.indexOfFirst { it.name == e.name } + 1

    /** Steps begun and never ended (the app died in them), each noted once as a crash. Returns their names. */
    fun recover(): List<String> {
        val lines = carnet.lines()
        // A step whose last beginning has no end after it (v18: a test played again for the robot keeps its old end).
        val crashed = lines.filter { it.kind == Carnet.DEBUT }.map { it.step }.distinct().filter { step ->
            lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT } > lines.indexOfLast { it.step == step && (it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC || it.kind == Carnet.PLANTAGE) }
        }
        val really = crashed.filter { step ->
            val text = runCatching { crashText() }.getOrNull()?.lineSequence()?.take(12)?.joinToString("\n").orEmpty()
            // Report 0.22.1-9: the app left (an exit noted since the step began), then gone with no crash read: the owner
            // closed it and started it again. The step is run again, once; a second time it is a crash, so a run always ends.
            if (text.isBlank() && quitteeSansPlantage(lines, step)) {
                carnet.add(Carnet.NOTE, step, REJOUEE)
                return@filter false
            }
            // V3, a run in parts: a test cut by an update (no crash read) resumes in the next part, once.
            // V17-4: a crash read stays a crash, never a note a replay turns into a success.
            if (partie > 0 && text.isBlank() && jamaisRejouee(lines, step)) {
                carnet.add(Carnet.NOTE, step, "$COUPEE\n${raison(lines, step)}")
                carnet.add(Carnet.NOTE, step, REJOUEE_PARTIE)
                return@filter false
            }
            // v18 (W4): a crash always says why, Android's exit reason at least, else that none was read.
            carnet.add(Carnet.PLANTAGE, step, text.ifBlank { raison(lines, step) })
            // Its clues never stop the run.
            runCatching { onCrash(step) }
            true
        }
        return really
    }

    /** Why the app died during [step] (Android's reason since it began), never blank. */
    private fun raison(lines: List<Carnet.Ligne>, step: String): String {
        val since = lines.lastOrNull { it.step == step && it.kind == Carnet.DEBUT }?.atMs ?: 0L
        return runCatching { raisonPlantage(since) }.getOrNull()?.takeIf { it.isNotBlank() } ?: Reprise.APPLI_TUEE
    }

    /** [step] noted an exit from the app since it last began, and was never run again for one. */
    private fun quitteeSansPlantage(lines: List<Carnet.Ligne>, step: String): Boolean {
        if (lines.any { it.step == step && it.kind == Carnet.NOTE && it.text == REJOUEE }) return false
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }
        return from >= 0 && lines.drop(from).any { it.step == step && it.kind == Carnet.FAUSSE }
    }

    private fun jamaisRejouee(lines: List<Carnet.Ligne>, step: String) =
        lines.none { it.step == step && it.kind == Carnet.NOTE && (it.text == REJOUEE || it.text == REJOUEE_PARTIE) }

    private companion object {
        const val REJOUEE = "interrompue par une sortie de l'appli, sans plantage lu : rejouée"
        const val REJOUEE_PARTIE = "coupée (mise à jour ou plantage) : rejouée après les tests jamais joués"
        const val COUPEE = "coupé pendant ce test :"
    }

    /**
     * The steps still to do: those never begun first, in the list's order ([Retest.PREALABLES] always first), then those to play again (failed by the
     * robot and not played again yet: v18; begun and cut by a restart), the run's closing step last. v20: a test to play
     * again never opens the next run, so the same test is never played twice in a row.
     */
    fun remaining(): List<Etape> {
        val lines = carnet.lines()
        val again = Reprise.aRejouer(lines, etapes.map { it.name })
        val done = lines.filter { it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC || it.kind == Carnet.PLANTAGE }.map { it.step }.toSet() - again
        val begun = lines.filter { it.kind == Carnet.DEBUT }.map { it.step }.toSet()
        val todo = etapes.filter { it.name !in done }
        val (last, others) = todo.partition { it.name == Retest.DERNIERE }
        // The opening steps stay first, played again or not: the others need what they set up.
        val (pre, rest) = others.partition { it.name in Retest.PREALABLES }
        val (replays, fresh) = rest.partition { it.name in begun }
        return pre + fresh + replays + last
    }

    /** True once every step is ended (the run is over). */
    fun finished(): Boolean = carnet.lines().any { it.kind == Carnet.FINI }

    /** Runs what is left, step by step; [onStep] hears each one as it begins. */
    fun run(onStep: (Etape) -> Unit = {}) {
        recover()
        val todo = remaining().let { if (partie > 0) it.take(place()) else it }
        try {
            runSteps(todo, onStep)
        } finally {
            carnet.etape = null
        }
        val rest = remaining().size
        if (partie > 0 && rest > 0) {
            val k = carnet.lines().count { it.kind == Carnet.PARTIE && it.text == Carnet.PARTIE_DEBUT }
            carnet.add(Carnet.PARTIE, "", "fin $k/${k + (rest + partie - 1) / partie}")
            return
        }
        if (!finished()) carnet.add(Carnet.FINI, "")
    }

    /** The steps of one go, each named in the logbook while it runs ([Carnet.etape]). */
    private fun runSteps(todo: List<Etape>, onStep: (Etape) -> Unit) {
        for (e in todo) {
            val before = carnet.lines()
            if (e.name in Reprise.aRejouer(before, listOf(e.name))) carnet.add(Carnet.NOTE, e.name, Reprise.REJOUEE_ROBOT)
            // v18 (W2, W3): the robot's clean-up before each test, back to a known screen after a failure; never stops the run.
            // Before [onStep], so it never eats the test's own time.
            carnet.etape = e.name
            runCatching { avant(e, Reprise.precedentRate(before)) }
            onStep(e)
            jouer(e)
            // v21 (D2): a failure the robot caused (a window left open by the test before) is played again once, right
            // away, after the way back: never a red of the app.
            val now = carnet.lines()
            if (e.name in Reprise.aRejouer(now, listOf(e.name))) {
                carnet.add(Carnet.NOTE, e.name, Reprise.REJOUEE_ROBOT)
                carnet.etape = e.name
                runCatching { avant(e, true) }
                jouer(e)
            }
            // ROBOT-V22 (R4): the app went to the background during the test (its light grey, « faussé »): back to the
            // studio in front, the test is played again once; cut a second time, it stays grey.
            if (Reprise.aRejouerApresSortie(carnet.lines(), e.name)) {
                carnet.add(Carnet.NOTE, e.name, Reprise.REJOUEE_SORTIE)
                carnet.etape = e.name
                runCatching { avant(e, true) }
                jouer(e)
            }
            if (compteur) carnet.add(Carnet.NOTE, e.name, "Test ${numero(e)} sur $total : ${issue(carnet.lines(), e.name)}")
        }
    }

    /** Red and orange lights of [step] since its last start (the guard's grey ones are already rewritten). */
    private fun feuxDe(step: String): List<Carnet.Ligne> = carnet.lines().let { l -> l.drop(l.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceAtLeast(0)) }
        .filter { it.step == step && it.kind == Carnet.FEU && it.text.substringBefore(';').let { m -> m == Feu.ROUGE.mot || m == Feu.ORANGE.mot } }

    /** Plays [e] once and writes its end. */
    private fun jouer(e: Etape) {
        carnet.add(Carnet.DEBUT, e.name)
        val start = clock()
        val deadline = start + e.maxMs
        val result = runCatching { e.work(deadline) }
        carnet.etape = null
        val took = clock() - start
        val skewed = carnet.lines().let { l -> l.drop(l.indexOfLast { it.step == e.name && it.kind == Carnet.DEBUT }.coerceAtLeast(0)) }.any { it.step == e.name && it.kind == Carnet.FAUSSE }
        result.fold(
            onSuccess = { text ->
                if (took > e.maxMs && !skewed) carnet.add(Carnet.ECHEC, e.name, "trop longue : ${took / 1000} s (au plus ${e.maxMs / 1000} s). $text")
                else carnet.add(Carnet.REUSSI, e.name, text)
            },
            onFailure = { t ->
                val why = t.message.orEmpty()
                if (t is PasseExterne) carnet.add(Carnet.REUSSI, e.name, "${Externe.RAISON} : ${t.tag}")
                // V26-03: the CPU guard's cut is no failure of the recipe: its own line, then an end that is not « raté ».
                else if (Feux.coupeParGarde(why) && feuxDe(e.name).all { Feux.cpuSeul(it.text.substringAfter(';', "")) }) {
                    carnet.add(Carnet.NOTE, e.name, "${Feux.GARDE} : ${why.take(400)}")
                    carnet.add(Carnet.REUSSI, e.name, "${Feux.GARDE} : ${why.take(400)}")
                }
                else carnet.add(Carnet.ECHEC, e.name, (if (t is EtapeTropLongue) "trop longue : " else "") + (t.message ?: t.javaClass.simpleName).take(400)) },
        )
    }

    /**
     * The counter's word for [step]'s last end: « raté », [Feux.GARDE] (V26-03), « non mesuré » when it ended well with
     * nothing measured (V26-02: a grey light or the recipe's « non mesuré » since it began), else « réussi ».
     */
    private fun issue(lines: List<Carnet.Ligne>, step: String): String {
        val end = lines.lastOrNull { it.step == step && (it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC) } ?: return "raté"
        if (end.kind == Carnet.ECHEC) return "raté"
        if (end.text.startsWith(Feux.GARDE)) return Feux.GARDE
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceAtLeast(0)
        val depuis = lines.drop(from).filter { it.step == step }
        val gris = end.text.startsWith(Scenarios.NON_MESURE) ||
            depuis.any { it.kind == Carnet.FEU && it.text.substringBefore(';') == Feu.GRIS.mot } ||
            depuis.any { it.kind == Carnet.NOTE && it.text.startsWith(ToutTester.NON_MESURE) }
        return if (gris) Scenarios.NON_MESURE else "réussi"
    }

    /** Opens a part when none is open and says how many tests it still has room for. */
    private fun place(): Int {
        var lines = carnet.lines()
        if (lines.lastOrNull { it.kind == Carnet.PARTIE }?.text != Carnet.PARTIE_DEBUT) {
            carnet.add(Carnet.PARTIE, "", Carnet.PARTIE_DEBUT)
            lines = carnet.lines()
        }
        val from = lines.indexOfLast { it.kind == Carnet.PARTIE }
        val ids = etapes.map { it.name }.toSet()
        val done = lines.drop(from).filter { it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC || it.kind == Carnet.PLANTAGE }.map { it.step }.filter { it in ids }.toSet()
        return (partie - done.size).coerceAtLeast(0)
    }
}
