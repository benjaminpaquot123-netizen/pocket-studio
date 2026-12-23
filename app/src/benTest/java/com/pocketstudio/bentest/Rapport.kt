package com.pocketstudio.bentest

import com.pocketstudio.app.report.JsonText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * rapport.md (what Benjamin and the agent read first) and mesures.json (the numbers, for the
 * agent's tables) from the logbook, with the verdict in plain words.
 */
object Rapport {
    /** [nonConcluantes]: ended without a failure, but their last light is grey (not measured): never counted as passed (RV-R4). */
    /** [robot]: failed because of the robot, not the app (v21, D2): never in [ratees] nor [plantages]. */
    /** [garde]: cut by the CPU guard (V26-03, lot R2-bis): its own count, never among [nonConcluantes]. */
    data class Bilan(val reussies: Int, val ratees: Int, val plantages: Int, val restantes: Int, val nonConcluantes: Int = 0, val robot: Int = 0, val garde: Int = 0) {
        fun verdict(): String = buildList {
            add("$reussies réussie" + if (reussies > 1) "s" else "")
            add("$ratees ratée" + if (ratees > 1) "s" else "")
            add("$plantages plantage" + if (plantages > 1) "s" else "")
            if (robot > 0) add("$robot ratée" + (if (robot > 1) "s" else "") + " à cause du robot")
            if (garde > 0) add("$garde coupée" + (if (garde > 1) "s" else "") + " par la garde")
            if (nonConcluantes > 0) add("$nonConcluantes non concluante" + if (nonConcluantes > 1) "s" else "")
            if (restantes > 0) add("$restantes pas faite" + if (restantes > 1) "s" else "")
        }.joinToString(", ")
    }

    /** « 34 verts, 2 oranges, 1 rouge » (and the inconclusive, the steps not done). */
    data class BilanFeux(val verts: Int, val oranges: Int, val rouges: Int, val gris: Int, val restantes: Int, val garde: Int = 0) {
        fun verdict(): String = buildList {
            add("$verts vert" + if (verts > 1) "s" else "")
            add("$oranges orange" + if (oranges > 1) "s" else "")
            add("$rouges rouge" + if (rouges > 1) "s" else "")
            if (garde > 0) add("$garde coupée" + (if (garde > 1) "s" else "") + " par la garde")
            if (gris > 0) add("$gris non concluante" + if (gris > 1) "s" else "")
            if (restantes > 0) add("$restantes pas faite" + if (restantes > 1) "s" else "")
        }.joinToString(", ")
    }

    /** Each step's light: its worst [Carnet.FEU] since it last began, red when it failed or crashed, green when it passed without one; null: not done. */
    fun feux(lines: List<Carnet.Ligne>, etapes: List<Etape>): Map<String, Feu?> = etapes.associate { e ->
        val end = lines.lastOrNull { it.step == e.name && it.kind in ENDS }?.kind
        e.name to when (end) {
            null -> null
            // v21 (D2): a window left open by the robot is not the app's red.
            Carnet.ECHEC, Carnet.PLANTAGE -> if (Reprise.causeRobot(lines, e.name)) Feu.GRIS else Feu.ROUGE
            else -> if (faussee(lines, e.name)) Feu.GRIS else lumieres(lines, e.name).let { l ->
                // R2-bis: a CPU-only orange the recipe kept (V26-03b) never hides a grey (unmeasured) end.
                val gris = l.any { it.first == Feu.GRIS }
                Feu.pire(l.filterNot { gris && it.first == Feu.ORANGE && (Feux.chargeSeule(it.second) || (it.second.startsWith(Ecoute.INDICATIF_V27) || INDICATIF_ANCIEN.containsMatchIn(it.second))) }.map { it.first })
            }
        }
    }

    fun bilanFeux(lines: List<Carnet.Ligne>, etapes: List<Etape>): BilanFeux {
        val all = feux(lines, etapes)
        val garde = etapes.count { gardee(lines, it.name) }
        val f = all.filterKeys { !gardee(lines, it) }.values
        return BilanFeux(f.count { it == Feu.VERT }, f.count { it == Feu.ORANGE }, f.count { it == Feu.ROUGE }, f.count { it == Feu.GRIS }, f.count { it == null }, garde)
    }

    /** V26-03 (lot R2-bis): [step] ended « coupé par la garde » (the CPU guard's cut, written by Passage): its own line. */
    private fun gardee(lines: List<Carnet.Ligne>, step: String): Boolean =
        lines.lastOrNull { it.step == step && it.kind in ENDS }?.let { it.kind == Carnet.REUSSI && it.text.startsWith(Feux.GARDE) } == true

    /** [step] lost its timing to an exit from the app: its lights do not count. */
    private fun faussee(lines: List<Carnet.Ligne>, step: String): Boolean {
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceAtLeast(0)
        return lines.drop(from).any { it.step == step && it.kind == Carnet.FAUSSE }
    }

    /** [step]'s lights since it last began, with their reasons (lot sondes: plus the probes' indicative orange). */
    private fun lumieres(lines: List<Carnet.Ligne>, step: String): List<Pair<Feu, String>> {
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceAtLeast(0)
        return lines.drop(from).filter { it.step == step && it.kind == Carnet.FEU }.mapNotNull { l ->
            val (mot, why) = l.text.split(';', limit = 2).let { it[0] to it.getOrElse(1) { "" } }
            Feu.of(mot)?.let { it to why }
        } + sondes(lines, step).mapNotNull { orangeSondes(it.text)?.let { why -> Feu.ORANGE to why } }
    }

    /**
     * Lot sondes: [step]'s probe lines since it last began. The robot writes them in its own logbook with no step's
     * name: such a line belongs to the step of the reading just before it.
     */
    private fun sondes(lines: List<Carnet.Ligne>, step: String): List<Carnet.Ligne> {
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }
        if (from < 0) return emptyList()
        var owner = step
        return lines.drop(from).filter { l ->
            val probe = l.kind == Carnet.MESURE && l.text.startsWith(Ecoute.SONDES + ";")
            if (!probe && l.step.isNotEmpty()) owner = l.step
            probe && (l.step == step || (l.step.isEmpty() && owner == step))
        }
    }

    private fun champ(text: String, key: String): String? =
        text.split(';').firstOrNull { it.startsWith("$key=") }?.substringAfter('=')

    private fun orangeSondes(text: String): String? {
        val lourds = champ(text, "lourds")?.toFloatOrNull() ?: return null
        return if (lourds > 0.01f) String.format(Locale.ROOT, "%s : %.1f %% des blocs lourds", Ecoute.INDICATIF_V27, lourds * 100) else null
    }

    /** « ## Sondes du moteur »: each step's probe lines, as the robot wrote them. */
    private fun sectionSondes(lines: List<Carnet.Ligne>, etapes: List<Etape>): String = buildString {
        etapes.forEach { e ->
            sondes(lines, e.name).forEach { l ->
                if (isEmpty()) appendLine("## Sondes du moteur")
                appendLine()
                appendLine("### ${e.label}")
                orangeSondes(l.text)?.let { appendLine("- \uD83D\uDFE0 $it") }
                champ(l.text, "texte")?.split(" | ")?.forEach { appendLine("- $it") }
            }
        }
    }

    fun bilan(lines: List<Carnet.Ligne>, etapes: List<Etape>): Bilan {
        fun last(step: String) = lines.lastOrNull { it.step == step && it.kind in ENDS }?.kind
        val gris = feux(lines, etapes).filterValues { it == Feu.GRIS }.keys
        // H3: a step that ended with a red light counts as failed, never as passed.
        val rouges = feux(lines, etapes).filterValues { it == Feu.ROUGE }.keys
        val passed = etapes.filter { last(it.name) == Carnet.REUSSI && it.name !in rouges }
        val redPassed = etapes.count { last(it.name) == Carnet.REUSSI && it.name in rouges }
        val robot = etapes.filter { last(it.name).let { k -> k == Carnet.ECHEC || k == Carnet.PLANTAGE } && Reprise.causeRobot(lines, it.name) }.map { it.name }.toSet()
        val ends = etapes.filter { it.name !in robot }.map { last(it.name) }
        val garde = passed.filter { gardee(lines, it.name) }.map { it.name }.toSet()
        return Bilan(
            passed.count { it.name !in gris && it.name !in garde }, ends.count { it == Carnet.ECHEC } + redPassed, ends.count { it == Carnet.PLANTAGE }, ends.count { it == null },
            passed.count { it.name in gris && it.name !in garde }, robot.size, garde.size,
        )
    }

    /**
     * v21 (D7): a red of the app is « confirmed » when it cannot be the robot's or a one-off: a crash, a red light
     * measured on a test that ended, or a failure seen at least twice. A failure seen once is « à confirmer ».
     */
    fun confirme(lines: List<Carnet.Ligne>, step: String): Boolean {
        val end = lines.lastOrNull { it.step == step && it.kind in ENDS }?.kind ?: return false
        if (end == Carnet.PLANTAGE) return true
        if (end == Carnet.REUSSI) return true
        return lines.count { it.step == step && it.kind == Carnet.ECHEC } >= 2
    }

    /** The summary on top of rapport.md, in plain French: how many tests, greens, bugs of the app, set aside, and what to do next. */
    fun enBref(lines: List<Carnet.Ligne>, etapes: List<Etape>): List<String> {
        fun n(count: Int, one: String, many: String = one + "s") = "$count " + if (count > 1) many else one
        val feux = feux(lines, etapes)
        val verts = ArrayList<Etape>()
        val oranges = ArrayList<Etape>()
        val bugs = ArrayList<Etape>()
        val aConfirmer = ArrayList<Etape>()
        val robot = ArrayList<Etape>()
        val ailleurs = ArrayList<Etape>()
        val gris = ArrayList<Etape>()
        val garde = ArrayList<Etape>()
        var restantes = 0
        for (e in etapes) {
            val end = lines.lastOrNull { it.step == e.name && it.kind in ENDS }?.kind
            when {
                end == null -> restantes++
                end != Carnet.REUSSI -> when {
                    Reprise.causeRobot(lines, e.name) -> robot += e
                    confirme(lines, e.name) -> bugs += e
                    else -> aConfirmer += e
                }
                feux[e.name] == Feu.ROUGE -> bugs += e
                gardee(lines, e.name) -> garde += e
                feux[e.name] == Feu.GRIS -> (if (pourquoi(lines, e.name).orEmpty().contains(SortieSon.AILLEURS)) ailleurs else gris) += e
                feux[e.name] == Feu.ORANGE -> { verts += e; oranges += e }
                else -> verts += e
            }
        }
        val cote = robot.size + ailleurs.size + gris.size
        val faire = buildList {
            if (restantes > 0) add("relance « Tout tester », il reprend où il s'est arrêté")
            if (ailleurs.isNotEmpty()) add("refais les tests de son hors de la voiture, téléphone posé, sans Bluetooth ni casque")
            if (bugs.isNotEmpty()) add("envoie ce rapport, les bugs de la liste sont à corriger")
            else if (aConfirmer.isNotEmpty()) add("envoie ce rapport, les rouges à confirmer sont à vérifier")
            if (isEmpty() && Reprise.aRejouer(lines, robot.map { it.name }).isNotEmpty()) add("relance « Tout tester », les ratés du robot se rejouent une fois")
            if (isEmpty()) add(if (cote == 0) "rien, tout est vert" else "rien, aucun bug de l'appli")
        }
        return listOf(
            n(etapes.size, "test prévu", "tests prévus") + ", " + n(etapes.size - restantes, "joué") + (if (restantes > 0) ", $restantes pas encore " + (if (restantes > 1) "joués" else "joué") else "") + ".",
            n(verts.size, "vert") + (if (oranges.isNotEmpty()) " (dont ${oranges.size} à surveiller, feu orange)" else "") + ".",
            n(bugs.size, "vrai bug de l'appli", "vrais bugs de l'appli") +
                cites(bugs) + ".",
        ) + listOfNotNull(
            aConfirmer.takeIf { it.isNotEmpty() }?.let { n(it.size, "rouge à confirmer", "rouges à confirmer") + " (raté une seule fois, peut-être pas l'appli)" + cites(it) + "." },
            garde.takeIf { it.isNotEmpty() }?.let { n(it.size, "coupé", "coupés") + " par la garde (la charge du téléphone, pas un bug de l'appli)" + cites(it) + "." },
        ) + listOf(
            n(cote, "mis de côté", "mis de côté") + (
                if (cote > 0) {
                    ", ce n'est pas l'appli : " + buildList {
                        if (robot.isNotEmpty()) add(n(robot.size, "raté", "ratés") + " à cause du robot")
                        if (ailleurs.isNotEmpty()) add(n(ailleurs.size, "pas mesurable", "pas mesurables") + " (le son passe par la voiture ou un casque)")
                        if (gris.isNotEmpty()) add(n(gris.size, "non concluant"))
                    }.joinToString(", ")
                } else {
                    ""
                }
                ) + ".",
            "À faire ensuite : " + faire.joinToString(" ; ") + ".",
        )
    }

    /** « : A, B, et 3 de plus (tableau plus bas) », or nothing for none. */
    private fun cites(l: List<Etape>): String = if (l.isEmpty()) "" else " : " + l.take(BUGS_CITES).joinToString(", ") { it.label } +
        (if (l.size > BUGS_CITES) ", et ${l.size - BUGS_CITES} de plus (tableau plus bas)" else "")

    /** How many bugs the summary names before « et N de plus ». */
    private const val BUGS_CITES = 8

    /** [about]: the app's version and commit, the device, Android. */
    /** [tout]: « Tout tester » (each step's light, the verdict in lights). */
    /** [micro]: « Écoute au micro » (lights, its section). */
    /** [scenarios]: « Scénarios » (the verdict counts as resume.md does: a red light fails a scenario that ended). */
    /** [enBref]: the summary on top, for « Tout tester » alone (never with [micro] or [scenarios]). */
    fun markdown(lines: List<Carnet.Ligne>, etapes: List<Etape>, about: List<Pair<String, String>>, tout: Boolean = false, retest: Int? = null, oreille: Boolean = false, micro: Boolean = false, scenarios: Boolean = false, enBref: Boolean = tout, avant: List<Carnet.Ligne> = emptyList()): String = buildString {
        appendLine(if (micro) "# BenStudio Test : écoute au micro" else if (oreille) "# BenStudio Test : questions à l'oreille" else if (tout) "# BenStudio Test : tout tester" else "# BenStudio Test : essai éclair")
        appendLine()
        // The summary speaks of « Tout tester » (what to play again): only on its report.
        if (enBref && !micro && !scenarios) {
            appendLine("## En bref")
            appendLine()
            enBref(lines, etapes).forEach { appendLine("- $it") }
            appendLine()
        }
        if (retest != null) { appendLine("**${Retest.entete(retest)}**"); appendLine() }
        about.forEach { (k, v) -> appendLine("- $k : $v") }
        // Robot R1 (D2): the run the verdict counts, its version and its beginning; a pick-up after a close is the same run.
        lines.firstOrNull { it.kind == Carnet.PASSAGE }?.let { appendLine("- Passage : version ${it.text.ifEmpty { "?" }}, commencé le ${quand(it.atMs)} (seul ce passage compte dans le verdict)") }
        appendLine()
        appendLine("**Verdict : ${if (oreille) QuestionsOreille.verdict(lines) else if (scenarios) Scenarios.verdict(lines) else bilan(lines, etapes).verdict()}**")
        val feux = feux(lines, etapes)
        if (tout) appendLine("\n**Feux : ${bilanFeux(lines, etapes).verdict()}**")
        appendLine()
        appendLine(if (tout) "| Étape | Feu | Résultat | Durée | Ce qu'il a vu |" else "| Étape | Résultat | Durée | Ce qu'il a vu |")
        appendLine(if (tout) "|---|---|---|---|---|" else "|---|---|---|---|")
        for (e in etapes) {
            val begin = lines.lastOrNull { it.step == e.name && it.kind == Carnet.DEBUT }
            val end = lines.lastOrNull { it.step == e.name && it.kind in ENDS }
            val result = when (end?.kind) {
                // H3: the result follows the light; a step that ended with a red light failed.
                Carnet.REUSSI -> if (gardee(lines, e.name)) "$CISEAUX ${Feux.GARDE}" else when (feux[e.name]) { Feu.GRIS -> "⚪ non concluant"; Feu.ROUGE -> "❌ ratée"; else -> "✅ réussie" }
                Carnet.ECHEC -> if (feux[e.name] == Feu.GRIS) "⚪ $ROBOT" else "❌ ratée"
                Carnet.PLANTAGE -> if (feux[e.name] == Feu.GRIS) "⚪ $ROBOT" else "💥 plantage"
                else -> "pas faite"
            }
            val took = if (begin != null && end != null && end.kind != Carnet.PLANTAGE) "${(end.atMs - begin.atMs) / 1000} s" else ""
            val light = if (!tout) "" else if (gardee(lines, e.name)) " $CISEAUX ${pourquoi(lines, e.name) ?: Feux.GARDE} |" else " ${feux[e.name]?.let { f -> PASTILLES.getValue(f) + " " + f.mot + (pourquoi(lines, e.name)?.let { " ($it)" } ?: "") } ?: ""} |"
            appendLine("| ${e.label} |$light $result | $took | ${end?.text.orEmpty().replace("|", "/").replace("\n", " ")} |")
        }
        QuestionsOreille.section(lines, etapes).takeIf { it.isNotEmpty() }?.let { appendLine(); append(it) }
        EcouteMicro.section(lines).takeIf { it.isNotEmpty() }?.let { appendLine(); append(it) }
        sectionSondes(lines, etapes).takeIf { it.isNotEmpty() }?.let { appendLine(); append(it) }
        val notes = lines.filter { it.kind == Carnet.NOTE }
        if (notes.isNotEmpty()) {
            appendLine()
            appendLine("## Notes")
            notes.forEach { appendLine("- ${it.step} : ${it.text}") }
        }
        // L-B4b: a crash's report brings what the app was doing before it stopped.
        val journal = runCatching { journalDAvant(lines) }.getOrDefault("").trim()
        if (journal.isNotEmpty()) {
            appendLine()
            appendLine("## $JOURNAL_TITRE")
            appendLine()
            appendLine("```")
            appendLine(journal)
            appendLine("```")
        }
        val anciens = passagesDAvant(avant, lines, etapes)
        if (anciens.isNotEmpty()) {
            appendLine()
            appendLine("## $AVANT_TITRE")
            appendLine()
            anciens.forEach { appendLine("- $it") }
        }
    }

    /** L-B4b: the journal kept when the app stopped in a test of the run given; set by [BenTestActivity], which has the phone's files. */
    @Volatile var journalDAvant: (List<Carnet.Ligne>) -> String = { "" }
    const val JOURNAL_TITRE = "Journal de l'appli avant son arrêt (applog-previous.txt)"

    /** Robot R1: the section of what earlier runs left red, crashed or not conclusive (never in the verdict of now). */
    const val AVANT_TITRE = "Passages d'avant, pas rejoués"
    /** The indicative tag as old logbooks wrote it (« indicatif » then a version), before robot R1. */
    private val INDICATIF_ANCIEN = Regex("^indicatif v\\d+")
    const val INTERROMPU = "commencé, jamais fini (l'appli s'est arrêtée, puis un nouveau passage ou une mise à jour est venu)"

    private fun quand(atMs: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date(atMs))

    /**
     * Robot R1 (D2, D22): each step [avant] (the earlier runs) left failed, crashed or not conclusive and that the run of
     * now ([lines]) did not end again, with its version (its run's [Carnet.PASSAGE] mark, « ? » without one) and date.
     */
    fun passagesDAvant(avant: List<Carnet.Ligne>, lines: List<Carnet.Ligne>, etapes: List<Etape>): List<String> {
        if (avant.isEmpty()) return emptyList()
        val rejouees = lines.filter { it.kind in ENDS }.map { it.step }.toSet()
        val labels = etapes.associate { it.name to it.label }
        return avant.filter { (it.kind in ENDS || it.kind == Carnet.DEBUT) && it.step.isNotEmpty() }.map { it.step }.distinct().filter { it !in rejouees }.mapNotNull { step ->
            val i = avant.indexOfLast { it.step == step && it.kind in ENDS }
            val debut = avant.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }
            if (debut > i) {
                // Begun and never ended (the app died, then a new run or an update came before the pick-up).
                val from = avant.subList(0, debut).indexOfLast { it.kind == Carnet.PASSAGE }
                val version = if (from >= 0) avant[from].text.ifEmpty { "?" } else "?"
                return@mapNotNull "⚪ non concluant · ${labels[step] ?: step} · version $version, ${quand(avant[debut].atMs)} : $INTERROMPU"
            }
            val end = avant[i]
            // The step's own run: its lights read from its mark on.
            val from = avant.subList(0, i).indexOfLast { it.kind == Carnet.PASSAGE }
            val run = avant.subList(from.coerceAtLeast(0), avant.size)
            val feu = feux(run, listOf(Etape(step, labels[step] ?: step, 0) { "" }))[step]
            val mot = when {
                end.kind == Carnet.PLANTAGE && feu != Feu.GRIS -> "💥 plantage"
                feu == Feu.ROUGE -> "❌ ratée"
                feu == Feu.GRIS -> "⚪ non concluant"
                else -> return@mapNotNull null
            }
            val version = if (from >= 0) avant[from].text.ifEmpty { "?" } else "?"
            "$mot · ${labels[step] ?: step} · version $version, ${quand(end.atMs)} : ${end.text.replace("\n", " ").take(200)}"
        }
    }

    /** Every reading of the logbook (mesures), by step, with its time. */
    fun json(lines: List<Carnet.Ligne>, about: List<Pair<String, String>>): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.ROOT)
        val steps = lines.filter { it.kind != Carnet.MESURE && it.kind != Carnet.MICRO }.map { l ->
            JsonText.obj("t" to JsonText.string(stamp.format(Date(l.atMs))), "kind" to JsonText.string(l.kind), "step" to JsonText.string(l.step), "text" to JsonText.string(l.text))
        }
        val reads = lines.filter { it.kind == Carnet.MESURE }.map { l ->
            val fields = l.text.split(';').mapNotNull { f -> f.split('=', limit = 2).takeIf { it.size == 2 } }
                .map { (k, v) -> k to (v.toFloatOrNull()?.let { JsonText.number(it) } ?: JsonText.string(v)) }
            JsonText.obj("ms" to l.atMs.toString(), "step" to JsonText.string(l.step), *fields.toTypedArray())
        }
        val head = about.map { (k, v) -> k to JsonText.string(v) }
        // The answers of « Questions à l'oreille » (only when the run asked some).
        val answers = QuestionsOreille.reponses(lines).map { a ->
            JsonText.obj("question" to JsonText.string(a.id), "reponse" to JsonText.string(a.verdict.mot), "commentaire" to JsonText.string(a.commentaire), "capture" to JsonText.string(a.capture))
        }
        val questions = if (answers.isEmpty()) emptyArray() else arrayOf("questions" to JsonText.array(answers))
        // « Écoute au micro »: the speaker's curve and the fingerprints (scripts/bentest/empreinte.py reads them).
        val micro = EcouteMicro.json(lines)?.let { arrayOf("micro" to it) } ?: emptyArray()
        return JsonText.obj(*head.toTypedArray(), "steps" to JsonText.array(steps), "reads" to JsonText.array(reads), *questions, *micro)
    }

    /** Why a step is not green: its worst light's reason. */
    private fun pourquoi(lines: List<Carnet.Ligne>, step: String): String? {
        if (faussee(lines, step)) return "chronométrage faussé : sortie de l'appli"
        if (lines.lastOrNull { it.step == step && it.kind in ENDS }?.kind.let { it == Carnet.ECHEC || it == Carnet.PLANTAGE } && Reprise.causeRobot(lines, step)) return ROBOT
        val l = lumieres(lines, step)
        val worst = Feu.pire(l.map { it.first })
        return l.filter { it.first == worst && it.second.isNotBlank() }.joinToString(", ") { it.second }.ifEmpty { null }
    }

    /** Why a test the robot failed is grey. */
    const val ROBOT = "raté à cause du robot"

    /** The guard's cut in the table (neither a grey nor an orange). */
    private const val CISEAUX = "✂️"

    private val PASTILLES = mapOf(Feu.VERT to "🟢", Feu.ORANGE to "🟠", Feu.ROUGE to "🔴", Feu.GRIS to "⚪")

    private val ENDS = setOf(Carnet.REUSSI, Carnet.ECHEC, Carnet.PLANTAGE)
}
