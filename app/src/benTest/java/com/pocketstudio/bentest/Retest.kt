package com.pocketstudio.bentest

import java.io.File

/**
 * « Retester les corrections »: only a chosen subset of « Tout tester »'s steps. By default the steps that
 * were red, not conclusive or failed in the last saved run (kept in [Derniere], apart from the logbook so
 * that « Tout recommencer » does not lose it). The subset keeps « Tout tester »'s order, the screen-off
 * step last.
 */
object Retest {
    /** The step that must stay last (it ends the run with the screen off). */
    const val DERNIERE = "ecran_eteint"

    /** The checklist's title of the fixes to check (v15 and v16), played first by « Contrôler puis découvrir ». */
    const val A_CONTROLER = "À contrôler"

    /** Every fix check: v19's first (the newest fixes), then v15 and v16. */
    val CONTROLES: List<String> get() = ScenariosV19.CORRECTIFS + ScenariosV15.CORRECTIFS + ScenariosV16.CORRECTIFS

    /**
     * « Tout tester » with the v19 checks first (lot BENTEST-V19): right after the [PREALABLES], in their order, each
     * once, taken from [scenarios]; [tout]'s other steps keep their order.
     */
    fun v19EnTete(tout: List<Etape>, scenarios: List<Etape>): List<Etape> {
        val ids = ScenariosV19.CORRECTIFS
        val v19 = ids.mapNotNull { id -> tout.firstOrNull { it.name == id } ?: scenarios.firstOrNull { it.name == id } }
        val reste = tout.filter { it.name !in ids }
        val i = reste.indexOfFirst { it.name !in PREALABLES }.let { if (it < 0) reste.size else it }
        return reste.take(i) + v19 + reste.drop(i)
    }

    /** The checks of [CONTROLES] among [ids] not yet seen green in the kept run ([feux]: last light per step). */
    fun aControler(ids: List<String>, feux: Map<String, Feu?>): List<String> = CONTROLES.filter { it in ids && feux[it] != Feu.VERT }

    /** The other steps of [ids] the kept run never played (all of them without a kept run), in their order. */
    fun jamaisJoues(ids: List<String>, feux: Map<String, Feu?>): List<String> =
        ids.filter { it !in PREALABLES && it != DERNIERE && it !in CONTROLES && feux[it] == null }

    /**
     * « Contrôler puis découvrir » (Benjamin, 2026-12-04): the checks not yet seen green, then only the scenarios
     * never played, the screen-off step last; [choisir] keeps that order. « Tout tester » still plays everything.
     */
    fun controlerPuisDecouvrir(ids: List<String>, feux: Map<String, Feu?>): Set<String> =
        (aControler(ids, feux) + jamaisJoues(ids, feux) + listOf(DERNIERE).filter { it in ids }).toSet()

    /** Lot BOUTONS-V37: a fix check (v15, v16, v19) or a recette control the robot plays ([RecetteRobot.PREFIXE_ID]). */
    fun estControle(id: String): Boolean = id in CONTROLES || id.startsWith(RecetteRobot.PREFIXE_ID)

    /**
     * « Jamais testés » (lot BOUTONS-V37, Benjamin 2026-12-17: « uniquement les tests jamais effectués »): the steps of
     * [ids] never played on this phone ([feux] null), the checks and the opening apart.
     */
    fun jamaisTestes(ids: List<String>, feux: Map<String, Feu?>): Set<String> =
        ids.filter { it !in PREALABLES && !estControle(it) && feux[it] == null }.toSet()

    /**
     * « À recontrôler » (lot BOUTONS-V37): the checks of fixes and of the recette not seen green yet, and the steps
     * red or not conclusive last time. Orange (passed with a remark) and green are in neither button.
     */
    fun aRecontroler(ids: List<String>, feux: Map<String, Feu?>): Set<String> =
        ids.filter { it !in PREALABLES && ((estControle(it) && feux[it] != Feu.VERT) || feux[it] == Feu.ROUGE || feux[it] == Feu.GRIS) }.toSet()

    /** The home's counter: « À contrôler : n vérifiés, m à revoir · Jamais joués : k ». */
    fun texteControler(ids: List<String>, feux: Map<String, Feu?>): String {
        val revoir = aControler(ids, feux).size
        val verifies = CONTROLES.count { it in ids } - revoir
        return "À contrôler : $verifies vérifiés, $revoir à revoir · Jamais joués : ${jamaisJoues(ids, feux).size}"
    }

    /**
     * What every subset needs first, run unseen in the checklist: the studio opened in front. Without it a retest
     * started from BenStudio Test's screen drove the studio stopped under it (v6 run, 2026-11-12: five steps failed
     * in 15 s, « nothing tagged launch », « top_projects is not there once »).
     */
    val PREALABLES = listOf("ouverture")

    /** The steps offered in the checklist: all but the [PREALABLES]. */
    fun proposees(etapes: List<Etape>): List<Etape> = etapes.filter { it.name !in PREALABLES }

    /**
     * The steps to tick by default: red (a failed or crashed step is red), not conclusive. A green, orange or undone
     * step is not. A step of [nouveaux] never played ([derniere] does not have it) is ticked too.
     */
    fun parDefaut(derniere: Map<String, Feu?>, etapes: List<Etape>, nouveaux: Set<String> = emptySet()): Set<String> =
        etapes.map { it.name }.filter { derniere[it] == Feu.ROUGE || derniere[it] == Feu.GRIS || (it in nouveaux && it !in derniere) }.toSet()

    /** The tests added by lot A2 (the phone's trials, the load tests): ticked until a run has played them. */
    val NOUVEAUX: Set<String> = setOf(
        Epreuves.PERTE, Epreuves.KIT, Epreuves.ENDURANCE, Epreuves.FUITE, Epreuves.FROID, Epreuves.BRUTAL, Epreuves.VIDEO, Epreuves.TAMPON, Epreuves.IMAGES,
    ) + CHARGE

    /** The load tests (the scenarios that repeat a gesture). */
    val CHARGE: Set<String> get() = setOf("jouer_arreter_10", "fond_reprise_5", "changer_partie_10", "quitter_en_jouant")

    /**
     * « Tout tester »'s steps then every scenario « Tout tester » does not already have (the same id runs once,
     * its « Tout tester » version): what the checklist offers.
     */
    fun avecScenarios(tout: List<Etape>, scenarios: List<Etape>): List<Etape> {
        val ids = tout.map { it.name }.toSet()
        val avec = tout + scenarios.filter { it.name !in ids }
        // Tour 10's checks and the fixes' since v14 are offered whatever pack built [scenarios]: the run plays them
        // through [Scenarios]. A stand-in only for a control missing from the list, once (v18: a real one is never hidden).
        val vus = avec.map { it.name }.toSet()
        val t10 = ScenariosTour10.LISTE.filter { it.id !in vus }.map { s ->
            Etape(s.id, s.label, s.maxMs) { error("contrôle du tour 10 joué hors de sa liste") }
        }
        val fix = (ScenariosV19.LISTE + ScenariosV15.LISTE + ScenariosV16.LISTE).distinctBy { it.id }.filter { it.id !in vus && t10.none { e -> e.name == it.id } }.map { s ->
            Etape(s.id, s.label, s.maxMs) { error("contrôle joué hors de sa liste") }
        }
        return avec + t10 + fix
    }

    /** The checklist's title for [id]. */
    fun groupe(id: String): String = when {
        id.startsWith("v15_fix_") || id.startsWith("v16_fix_") || id.startsWith("v19_fix_") -> A_CONTROLER
        id.startsWith("t10_fix_") -> CORRECTIFS_T10
        id.startsWith("t10_") -> PARCOURS
        id in CHARGE -> "Charge"
        id.startsWith("style") -> "Styles"
        id.startsWith("partie") || id == "structure" -> "Parties"
        id.startsWith("effet") || id == "annuler_effet" -> "Effets"
        id.startsWith("export") -> "Exports"
        id.startsWith("guide") -> "Guide"
        id.startsWith("pad") || id == "live" -> "Live"
        id in NOUVEAUX -> "Épreuves du téléphone"
        else -> "Autres"
    }

    /** The tour 10 journeys by user level. */
    const val PARCOURS = "Parcours par niveau"

    private const val CORRECTIFS_T10 = "Anciennes réparations"

    /** The tour 10 checks in [feux] (by step): how many are green, how many are not (red, grey, never played). */
    fun correctifs(feux: Map<String, Feu?>): Pair<Int, Int> {
        val verts = ScenariosTour10.CORRECTIFS.count { feux[it] == Feu.VERT }
        return verts to ScenariosTour10.CORRECTIFS.size - verts
    }

    /** The home's line: « Anciennes réparations : n confirmées, m à revoir ». */
    fun texteCorrectifs(feux: Map<String, Feu?>): String =
        correctifs(feux).let { (n, m) -> "Anciennes réparations : $n confirmées, $m à revoir" }

    /** The fixes-since-v14 checks in [feux] (by step): how many are green, how many are not (red, grey, never played). */
    fun correctifsV15(feux: Map<String, Feu?>): Pair<Int, Int> {
        val verts = ScenariosV15.CORRECTIFS.count { feux[it] == Feu.VERT }
        return verts to ScenariosV15.CORRECTIFS.size - verts
    }

    /** The home's line: « Réparations récentes : n confirmées, m à revoir ». */
    fun texteCorrectifsV15(feux: Map<String, Feu?>): String =
        correctifsV15(feux).let { (n, m) -> "Réparations récentes : $n confirmées, $m à revoir" }

    /** The groups' order on the checklist. */
    val GROUPES = listOf(A_CONTROLER, CORRECTIFS_T10, PARCOURS, "Styles", "Charge", "Parties", "Effets", "Live", "Exports", "Guide", "Épreuves du téléphone", "Autres")

    /**
     * [etapes] reduced to the [PREALABLES] then [choisies]: the checks of [CONTROLES] first (their order), the others
     * in their order, [DERNIERE] last whatever the order was.
     */
    fun choisir(etapes: List<Etape>, choisies: Set<String>): List<Etape> {
        val kept = etapes.distinctBy { it.name }.filter { it.name in choisies || it.name in PREALABLES }
        val first = kept.filter { it.name in PREALABLES }
        val rest = kept.filter { it.name !in PREALABLES }
        val parNom = rest.associateBy { it.name }
        val controles = CONTROLES.mapNotNull { parNom[it] }
        return first + controles + rest.filter { it.name != DERNIERE && it.name !in CONTROLES } + rest.filter { it.name == DERNIERE }
    }

    /** How many steps Benjamin chose in [etapes] (the [PREALABLES] are not his). */
    fun choisies(etapes: List<Etape>): Int = etapes.count { it.name !in PREALABLES }

    /**
     * The lights to tick from when no run was kept by this version ([Robot]'s derniere.tsv): the last saved
     * logbook, whatever run or version wrote it ([lignes]), read for [etapes]; else the newest report zip's
     * logbook ([rapports]); else nothing.
     */
    fun repli(lignes: List<Carnet.Ligne>, rapports: List<File>, etapes: List<Etape>): Map<String, Feu?> {
        val from = lignes.ifEmpty {
            rapports.filter { it.isFile }.sortedByDescending { it.lastModified() }.firstNotNullOfOrNull { zip ->
                runCatching {
                    java.util.zip.ZipFile(zip).use { z -> z.getEntry("carnet.tsv")?.let { e -> z.getInputStream(e).use { Carnet.lire(it.readBytes().toString(Charsets.UTF_8)) } } }
                }.getOrNull()?.takeIf { it.isNotEmpty() }
            }.orEmpty()
        }
        return Rapport.feux(from, etapes).filterValues { it != null }
    }

    /** « Retest : N étapes » for the report's header. */
    fun entete(n: Int) = "Retest : $n étape" + if (n > 1) "s" else ""

    /** The last run kept: [ancienne] with what [lines] say of [etapes] (a retest only replaces the steps it ran). */
    fun fusion(ancienne: Map<String, Feu?>, nouvelle: Map<String, Feu?>): Map<String, Feu?> = ancienne + nouvelle.filterValues { it != null }

    private fun mot(f: Feu?) = f?.mot ?: "-"

    fun ecrire(file: File, feux: Map<String, Feu?>) {
        file.parentFile?.mkdirs()
        file.writeText(feux.entries.joinToString("\n") { (k, v) -> "$k\t${mot(v)}" }, Charsets.UTF_8)
    }

    fun lire(file: File): Map<String, Feu?> = runCatching {
        file.readLines(Charsets.UTF_8).mapNotNull { l -> l.split('\t').takeIf { it.size == 2 && it[0].isNotBlank() }?.let { it[0] to Feu.of(it[1]) } }.toMap()
    }.getOrDefault(emptyMap())

    /** The chosen ids, one per line. */
    fun ecrireChoix(file: File, ids: Collection<String>) {
        file.parentFile?.mkdirs()
        file.writeText(ids.joinToString("\n"), Charsets.UTF_8)
    }

    fun lireChoix(file: File): Set<String>? = if (!file.isFile) null else runCatching { file.readLines(Charsets.UTF_8).filter { it.isNotBlank() }.toSet() }.getOrNull()
}
