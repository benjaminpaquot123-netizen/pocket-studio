package com.pocketstudio.bentest

import java.io.File

/**
 * The packs' rules (lot BENTEST-NEUF, 2026-12-29), without Android: what a pack still needs, what the robot's logbook
 * says of each check, and what the report takes. A pack is green when each of its checks has an answer, ❌ and
 * « passé » included: green means finished, never « all good ».
 */
object Paquets {
    /** How far a pack went. */
    data class Avancement(val total: Int, val faits: Int, val rates: Int, val passes: Int) {
        val fini: Boolean get() = total > 0 && faits == total
        val oui: Int get() = faits - rates - passes

        /** « 23 sur 50 ». */
        fun ligne(): String = "$faits sur $total"

        /** « 47 ✅, 2 ❌, 1 passé » (the zeros left out). */
        fun detail(): String = listOfNotNull(
            "$oui ✅".takeIf { oui > 0 || faits == 0 },
            "$rates ❌".takeIf { rates > 0 },
            ("$passes passé" + if (passes > 1) "s" else "").takeIf { passes > 0 },
        ).joinToString(", ")
    }

    fun avancement(ids: List<String>, notes: Map<String, Recette.Note>): Avancement {
        val n = ids.mapNotNull { notes[it] }
        return Avancement(ids.size, n.size, n.count { it.reponse == Recette.Reponse.NON }, n.count { it.reponse == Recette.Reponse.PASSE })
    }

    private val PAR_ID by lazy { RecetteReprise.CONTROLES.associateBy { it.id } }
    private val REMIX by lazy { ScenariosRemix.LISTE.map { it.id }.toSet() }

    /** The gesture and what to see for [id], when it can be asked of Benjamin; null for a check only the robot plays. */
    fun controle(id: String): Recette.Controle? = PAR_ID[id] ?: RecetteRobot.controle(id)?.let { PAR_ID[it] }

    /** True when only Benjamin can judge [id]: it is a control's id, not a robot step's. */
    fun pourBenjamin(id: String): Boolean = id in PAR_ID

    /** What the robot still has to play, in the pack's order; [aLaMain]: what it could not judge, asked by hand. */
    fun resteRobot(ids: List<String>, notes: Map<String, Recette.Note>, aLaMain: Set<String>): List<String> =
        ids.filter { !pourBenjamin(it) && it !in notes && it !in aLaMain }

    /** The checks of the pack asked of Benjamin, answered or not. */
    fun questions(ids: List<String>, aLaMain: Set<String>): List<String> = ids.filter { pourBenjamin(it) || it in aLaMain }

    /** What some checks need from Benjamin before the robot can play them. */
    enum class Besoin { REMIX, POLICE, PRESENCE, MICRO }

    private val POLICE by lazy { Scenarios.TOUTES.filter { ScenariosTour10.demandeGrandePolice(it) }.map { it.id }.toSet() }

    /** The robot's steps that ask Benjamin something and wait a short time for his answer. */
    private fun questionMinutee(id: String) = id.startsWith("oreille_") || id == Epreuves.SORTIE || id == Epreuves.ECO

    fun besoin(id: String): Besoin? = when {
        id in REMIX -> Besoin.REMIX
        id.startsWith("micro_") -> Besoin.MICRO
        id in POLICE -> Besoin.POLICE
        questionMinutee(id) -> Besoin.PRESENCE
        else -> null
    }

    /** What a touch on the pack plays now: everything the robot has left but what waits for one of [manque]. */
    fun aJouer(ids: List<String>, notes: Map<String, Recette.Note>, aLaMain: Set<String>, manque: Set<Besoin>): List<String> =
        resteRobot(ids, notes, aLaMain).filter { besoin(it) !in manque }

    /** The first thing to prepare for what is left, and the checks waiting for it; null when nothing waits. */
    fun aPreparer(ids: List<String>, notes: Map<String, Recette.Note>, aLaMain: Set<String>, manque: Set<Besoin>): Pair<Besoin, List<String>>? {
        val reste = resteRobot(ids, notes, aLaMain).groupBy(::besoin)
        return Besoin.entries.firstOrNull { it in manque && it in reste }?.let { it to reste.getValue(it) }
    }

    /** The next question for Benjamin, null when none is left. */
    fun prochaine(ids: List<String>, notes: Map<String, Recette.Note>, aLaMain: Set<String>): String? =
        questions(ids, aLaMain).firstOrNull { it !in notes }

    /** The robot's word on one check; [nonJuge]: it could not tell. */
    data class Avis(val reponse: Recette.Reponse, val texte: String, val nonJuge: Boolean = false)

    private val FINS = setOf(Carnet.REUSSI, Carnet.ECHEC, Carnet.PLANTAGE)
    private const val SANS_REPONSE = "pas de réponse"
    const val PAS_JOUE = "le robot ne l'a pas joué"
    /** Why a check Benjamin chose not to prepare is « passé ». */
    fun raisonPasse(b: Besoin) = when (b) {
        Besoin.REMIX -> "les 2 chansons du Remix n'étaient pas prêtes"
        Besoin.POLICE -> "la grande police n'était pas réglée"
        Besoin.PRESENCE -> "questions du robot pas faites"
        Besoin.MICRO -> "écoute au micro pas faite"
    }

    /**
     * What the logbook says of [id]; null while its last try is not over, or while the robot will play it again
     * ([fini]: the run is over, nothing is played again).
     */
    fun verdict(lines: List<Carnet.Ligne>, id: String, fini: Boolean): Avis? {
        val finAt = lines.indexOfLast { it.step == id && it.kind in FINS }
        val debut = lines.indexOfLast { it.step == id && it.kind == Carnet.DEBUT }
        if (finAt < 0 || (debut > finAt && !fini)) return null
        if (!fini && (id in Reprise.aRejouer(lines, listOf(id)) || Reprise.aRejouerApresSortie(lines, id))) return null
        val fin = lines[finAt]
        val essai = lines.drop(debut.coerceIn(0, finAt)).filter { it.step == id }
        QuestionsOreille.reponses(essai).firstOrNull { it.id == id && id.startsWith("oreille_") }?.let { r ->
            return when (r.verdict) {
                Verdict.OUI -> Avis(Recette.Reponse.OUI, r.commentaire)
                Verdict.NON -> Avis(Recette.Reponse.NON, r.commentaire)
                Verdict.PASSEE -> Avis(Recette.Reponse.PASSE, r.commentaire)
                Verdict.SANS_REPONSE -> Avis(Recette.Reponse.PASSE, "$SANS_REPONSE à temps")
            }
        }
        // « retour » ends without an answer line of its own: nobody answered, nothing is broken.
        if (fin.kind == Carnet.ECHEC && questionMinutee(id) && SANS_REPONSE in fin.text) return Avis(Recette.Reponse.PASSE, "$SANS_REPONSE à temps")
        val feu = Rapport.feux(lines, listOf(Etape(id, id, 0) { "" })).getValue(id) ?: return null
        val pourquoi = Reprise.enFrancais(
            if (fin.kind != Carnet.REUSSI) fin.text
            else essai.lastOrNull { it.kind == Carnet.FEU && it.text.substringBefore(';') == feu.mot }?.text?.substringAfter(';', "")?.takeIf { it.isNotBlank() } ?: fin.text,
        ).lineSequence().take(3).joinToString(" ").trim()
        val nonMesure = fin.kind == Carnet.REUSSI && (
            NON_JUGES.any { fin.text.startsWith(it) } || essai.any { it.kind == Carnet.NOTE && it.text.startsWith(ToutTester.NON_MESURE) }
            )
        return when {
            feu == Feu.ROUGE && fin.kind == Carnet.ECHEC && Reprise.fauteRobot(fin.text) -> Avis(Recette.Reponse.PASSE, pourquoi, nonJuge = true)
            feu == Feu.ROUGE -> Avis(Recette.Reponse.NON, pourquoi)
            feu == Feu.GRIS || nonMesure -> Avis(Recette.Reponse.PASSE, pourquoi, nonJuge = true)
            feu == Feu.ORANGE -> Avis(Recette.Reponse.OUI, "à surveiller : $pourquoi")
            else -> Avis(Recette.Reponse.OUI, "")
        }
    }

    private val NON_JUGES = listOf(Scenarios.NON_MESURE, Externe.RAISON, Feux.GARDE)

    /**
     * Writes in [notes] what the robot's logbook says of [ids]. An answer already there is never replaced. What the
     * robot could not judge goes to [aLaMain] when Benjamin can judge it himself, else it is « passé » with its reason:
     * a pack whose run is over can always become green.
     */
    fun reporter(lines: List<Carnet.Ligne>, ids: List<String>, notes: Recette.Carnet, aLaMain: Recette.Carnet) {
        val fini = lines.any { it.kind == Carnet.FINI }
        val deja = notes.lire().keys + aLaMain.lire().keys
        ids.filter { it !in deja && !pourBenjamin(it) }.forEach { id ->
            val v = verdict(lines, id, fini) ?: if (fini) Avis(Recette.Reponse.PASSE, PAS_JOUE, nonJuge = true) else return@forEach
            if (v.nonJuge && controle(id) != null) aLaMain.noter(id, Recette.Reponse.PASSE, v.texte)
            else notes.noter(id, v.reponse, if (v.nonJuge) "le robot n'a pas pu juger : ${v.texte}" else v.texte)
        }
    }

    /** The robot's steps for the pack's [ids], with the steps they need first (the opening, the microphone's measures). */
    fun etapes(offertes: List<Etape>, ids: Set<String>): List<Etape> {
        val besoin = buildSet {
            addAll(ids)
            if (ids.any { it.startsWith("oreille_") }) add("oreille_ouverture")
            if (ids.any { it.startsWith("micro_") }) addAll(MICRO)
        }
        val gardees = Retest.choisir(offertes, besoin)
        // The ear's and the microphone's openings go right before their own steps, in their screens' order.
        val (apres, avant) = gardees.partition { it.name.startsWith("oreille_") || it.name.startsWith("micro_") }
        val rang = offertes.map { it.name }.withIndex().reversed().associate { it.value to it.index }
        val (derniere, reste) = avant.partition { it.name == Retest.DERNIERE }
        return reste + apres.sortedBy { rang[it.name] } + derniere
    }

    private val MICRO = listOf("micro_ouverture", "micro_bruit", "micro_courbe")

    fun verts(notes: Map<String, Recette.Note>, paquets: List<PaquetsListe.Paquet> = PaquetsListe.TOUS): List<PaquetsListe.Paquet> =
        paquets.filter { avancement(it.ids, notes).fini }

    /** « 3 paquets verts, 150 contrôles », null when none is green. */
    fun annonce(verts: List<PaquetsListe.Paquet>): String? {
        if (verts.isEmpty()) return null
        return pluriel(verts.size, "paquet") + " " + (if (verts.size > 1) "verts" else "vert") + ", " + pluriel(verts.sumOf { it.ids.size }, "contrôle")
    }

    fun pluriel(n: Int, mot: String) = "$n $mot" + if (n > 1) "s" else ""

    /** The report's text: the green packs only, the ❌ first, then every answer of each pack. */
    fun rapport(verts: List<PaquetsListe.Paquet>, notes: Map<String, Recette.Note>, about: List<Pair<String, String>>, journal: String = "", version: String = BenTestVersion.NOM, titre: (String) -> String): String = buildString {
        appendLine("# Rapport BenStudio Test\n")
        about.forEach { (k, v) -> appendLine("- $k : $v") }
        appendLine("- Envoyé : ${annonce(verts) ?: "rien"}")
        appendLine("- En tout : ${avancement(verts.flatMap { it.ids }, notes).detail()}")
        // An answer outlives a fix of the same version number: it says which one it was given on.
        verts.flatMap { it.ids }.mapNotNull { autreVersion(notes.getValue(it), version) }.groupingBy { it }.eachCount()
            .forEach { (v, n) -> appendLine("- ${pluriel(n, "réponse")} ${if (n > 1) "données" else "donnée"} sur la version $v") }
        appendLine()
        fun ligne(id: String): String {
            val n = notes.getValue(id)
            val signe = when (n.reponse) { Recette.Reponse.OUI -> "✅"; Recette.Reponse.NON -> "❌"; Recette.Reponse.PASSE -> "passé" }
            val attendu = controle(id)?.let { " → ${it.attendu}" }.orEmpty()
            return "- $signe `$id` ${titre(id)}$attendu" + (if (n.texte.isBlank()) "" else " (${n.texte})") + autreVersion(n, version)?.let { " [version $it]" }.orEmpty()
        }
        val rates = verts.flatMap { it.ids }.filter { notes[it]?.reponse == Recette.Reponse.NON }
        if (rates.isNotEmpty()) {
            appendLine("## ❌ Ce qui ne marche pas\n")
            rates.forEach { appendLine(ligne(it)) }
            appendLine()
        }
        verts.forEach { p ->
            appendLine("## Paquet ${p.numero} : ${p.sujet} (${avancement(p.ids, notes).detail()})\n")
            p.ids.forEach { appendLine(ligne(it)) }
            appendLine()
        }
        // L-B4b: a crash in one of these packs brings what the app was doing before it stopped.
        if (journal.isNotBlank()) appendLine("## ${Rapport.JOURNAL_TITRE}\n\n```\n${journal.trim()}\n```")
    }

    /** The version [n] was given on when it is not [version]. */
    private fun autreVersion(n: Recette.Note, version: String): String? = (n.version ?: "?").takeIf { it != version }

    /**
     * The lines of [ids], less what each wrote before its pack was done again ([Carnet.REFAIT]). A test the app's death
     * cut then played in a later run keeps both: the cut one is the trace of the crash.
     */
    fun derniersEssais(toutes: List<Carnet.Ligne>, ids: Set<String>): List<Carnet.Ligne> {
        val refait = HashMap<String, Int>()
        toutes.forEachIndexed { i, l -> if (l.kind == Carnet.REFAIT) l.text.split(' ').forEach { refait[it] = i } }
        return toutes.filterIndexed { i, l -> l.step in ids && i > (refait[l.step] ?: -1) }
    }

    /** The check a picture or a sound of the robot belongs to, null for none of the packs. */
    fun proprietaire(file: File, paquets: List<PaquetsListe.Paquet> = PaquetsListe.TOUS): String? {
        val base = file.nameWithoutExtension
        val nom = when {
            Regex("ecran-\\d+-.*").matches(base) -> "ecrans"
            base == "rotation-couche" -> "rotation"
            else -> base.removePrefix("echec-").removeSuffix("-tags")
        }
        // A sound is « jump_up-12.3s.wav » (Guet), written by the microphone's step « micro_jump_up ».
        val son = if (file.extension == "wav") "micro_" + base.replace(Regex("-\\d+\\.\\ds$"), "") else null
        val tous = paquets.flatMap { it.ids }.toSet()
        return listOfNotNull(son, nom).firstOrNull { it in tous }
    }
}
