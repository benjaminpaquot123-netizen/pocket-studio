package com.pocketstudio.bentest

import android.content.res.Resources
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.bentest.Scenarios.Scenario
import java.util.Locale

/**
 * Tour 10 in « BenStudio Test » (chef, 2026-12-01): a check for each tour 10 fix the robot can see on the real
 * screens ([CONTROLES], one green or red light each, « Correctifs : n vérifiés, m à revoir » on the home), and new
 * scenarios over the five levels ([NEUFS]). Each is a short recipe ([Scenario.geste] « t10|op;op… ») this class
 * plays: gestures on the screen, then one precise reading (a tag there or gone, a text, the engine's numbers).
 *
 * A recipe's light: green when every reading held; red (and the step fails) when one did not; grey (« non
 * concluant ») when the phone cannot play it: a button the robot cannot reach, a font or a screen that is not the
 * one the check is for. What the robot cannot read (a text cut by « … », a size, a colour) is not here: see
 * docs/audits/ultra/sieges/tour-10/bentest.md.
 */
class ScenariosTour10(
    private val j: Journey,
    private val sonde: Sonde,
    private val carnet: Carnet,
    /** The tags on screen (the logbook's list). */
    private val ecran: () -> List<String>,
    /** The text of the node tagged [tag]; null: none. */
    private val texte: (String) -> String?,
    private val auStudio: () -> Unit,
    private val auChoix: () -> Unit,
    private val jouer: () -> String,
    private val arreter: () -> Unit,
    /** Android's back. */
    private val retour: () -> Unit,
    /** true: lying down, false: standing, null: as before. */
    private val orienter: (Boolean?) -> Unit,
    /** Plays one of [Scenarios]' gestures (« style:phonk », « pad:5 »…) under the step's id. */
    private val deleguer: (String, String) -> String,
    private val echellePolice: () -> Float? = { runCatching { Resources.getSystem().configuration.fontScale }.getOrNull() },
    private val largeurDp: () -> Int? = { runCatching { Resources.getSystem().configuration.smallestScreenWidthDp }.getOrNull() },
    private val langue: () -> String = { Locale.getDefault().language },
    /** How long a reading on the screen waits for its answer. */
    private val attenteMs: Long = 3_000,
    /** Every text the screen shows, tagged or not ([InAppDriver.textes]); lot H2b. */
    private val textes: () -> List<String> = { emptyList() },
    /** Where the node tagged [tag] is ([InAppDriver.bornes]); null: none. */
    private val bornes: (String) -> androidx.compose.ui.geometry.Rect? = { null },
    /** Whether the node tagged [tag] is checked or selected ([InAppDriver.coche]); null: it says neither. */
    private val coche: (String) -> Boolean? = { null },
    /** Types a text in the field tagged [tag] ([InAppDriver.saisir]); false: no such field. */
    private val saisir: (String, String) -> Boolean = { _, _ -> false },
    /** The open project as the app holds it ([Appli.projet]); null: not readable here. */
    private val projet: () -> ProjetVu? = { null },
    /** The open project itself, to put back later ([Appli.instantane]); null: not possible here. Lot H3 (G5). */
    private val instantane: () -> Any? = { null },
    /** Puts back a project [instantane] gave; false: not possible here. Lot H3 (G5). */
    private val remettre: (Any) -> Boolean = { false },
    /** REMIX-SURIMP: shows an instruction over the studio ([Banniere.consigne]); null takes it away. */
    private val consigne: (String?) -> Unit = { Banniere.consigne(it) },
) {
    /** The phone cannot play this: a grey light, not a red one. */
    private class Gris(why: String) : Exception(why)

    /** A reading that did not hold: the red light. */
    private class Rouge(why: String) : Exception(why)

    /** A tour 10 scenario's work; null for any other (the delegated gestures fall through to [Scenarios]). */
    fun travail(s: Scenario): (() -> String)? {
        val g = s.geste ?: return null
        if (!s.id.startsWith("t10_") || !g.startsWith(PREFIXE)) return null
        return { jouerRecette(s.id, g.removePrefix(PREFIXE)) }
    }

    /** Plays [recette] as the step [step]: the light in the logbook; throws on a red. */
    fun jouerRecette(step: String, recette: String): String {
        var couche = false
        val x0 = runCatching { sonde.lire().xruns }.getOrDefault(0)
        var tampon0: Int? = null
        val memo = mutableMapOf<String, String>()
        val place = mutableMapOf<String, androidx.compose.ui.geometry.Rect>()
        var projet0: ProjetVu? = null
        var instantane0: Any? = null
        val vu = ArrayList<String>()
        ecranNeuf = false
        try {
            for (op in recette.removePrefix(PREFIXE).split(';').filter { it.isNotBlank() }) {
                val nom = op.substringBefore('=')
                val arg = op.substringAfter('=', "")
                when (nom) {
                    "grand" -> echellePolice().let { if (it == null || it < GRANDE_POLICE) throw Gris(grandePolice(it)) }
                    "tablette" -> largeurDp().let { if (it == null || it < TABLETTE_DP) throw Gris("écran de ${it ?: "?"} dp, pas une tablette") }
                    "fr" -> langue().let { if (it != "fr") throw Gris("téléphone en « $it », pas en français") }
                    "studio" -> { aller("le studio") { auStudio() }; ecranNeuf = true }
                    "choix" -> { aller("l'accueil") { auChoix() }; ecranNeuf = true }
                    "simple" -> aller("le mode Simple") {
                        auStudio()
                        j.tap("top_mode", attenteMs)
                        j.tap("mode_card_simple", attenteMs)
                        j.await("tab_simple_Morceau", attenteMs)
                        ecranNeuf = true
                    }
                    // A button greyed out on purpose (the timeline of an empty song) is grey, not a fault (D11). Since T17-49 its
                    // dimmed half answers the touch with a sentence, no longer disabled: the song without a part tells it.
                    "tap" -> { GRIS_VOULU[arg]?.let { why -> if (j.exists(arg) && (!j.enabledHere(arg) || projet()?.parties == 0)) throw Gris(why) }; toucher(arg) }
                    // Lot H3 (B3): an optional button slow to come (a dialog opening) is waited for up to a second.
                    "tapsi" -> if (attendre(TAPSI_MS) { j.exists(arg) }) toucher(arg)
                    "long" -> {
                        runCatching { j.longPress(arg, attenteToucher()) }.onFailure { if (it is EtapeTropLongue) throw it; throw Gris("« $arg » introuvable (${it.message?.take(80)})") }
                        j.idle(PAUSE_MS)
                    }
                    "unde" -> {
                        val tags = arg.split(',')
                        val t = tags.firstOrNull { j.exists(it) } ?: runCatching { j.awaitAny(*tags.toTypedArray(), timeoutMs = attenteToucher()) }
                            .onFailure { if (it is EtapeTropLongue) throw it }.getOrNull()
                            ?: throw Gris("ni ${tags.joinToString(" ni ")} à l'écran")
                        toucher(t)
                    }
                    // Lot H3 (G4): « tag~why »: the phone is not in the state the check needs (no project yet): grey.
                    "grissi" -> if (j.exists(arg.substringBefore('~'))) throw Gris(arg.substringAfter('~'))
                    // « regex~why »: nothing on screen matches (no part in several pieces in this song): grey (D10).
                    // « regex@ms~why »: a screen that may show the tag a moment late (the import sheet) is waited for first.
                    "grissans" -> arg.substringBefore('~').let { a -> ATTENTE.matchEntire(a)?.let { it.groupValues[1] to it.groupValues[2].toLong() } ?: (a to 0L) }
                        .let { (motif, ms) -> Regex(motif).let { re -> if (!attendre(ms) { ecran().any { re.containsMatchIn(it) } }) throw Gris(arg.substringAfter('~')) } }
                    "pause" -> j.idle(arg.toLong())
                    "paysage" -> { orienter(true); couche = true; j.idle(ROTATION_MS) }
                    "debout" -> { orienter(false); couche = true; j.idle(ROTATION_MS) }
                    "retour" -> { retour(); j.idle(PAUSE_MS); ecranNeuf = true }
                    "jouer" -> runCatching { jouer() }.onFailure { throw Rouge("la lecture ne part pas : ${it.message}") }
                    "arreter" -> arreter()
                    "jouerarreter" -> repeat(arg.toInt()) { i ->
                        runCatching { jouer() }.onFailure { throw Rouge("départ ${i + 1} : la lecture ne part pas (${it.message})") }
                        j.idle(700)
                        arreter()
                        j.idle(300)
                    }
                    "charge" -> vu += charge(arg.toLong())
                    "propre" -> sonde.lire().let {
                        if (it.nonFinite) throw Rouge("le son contient des valeurs fausses (NaN)")
                        if (it.xruns > x0) throw Rouge("${it.xruns - x0} décrochage(s) pendant le scénario")
                        vu += "aucun décrochage"
                    }
                    "sonne" -> if (attendre(3_000) { sonde.lire().let { l -> l.playing && l.peak > 0.001f } }) vu += "le son sort"
                        else throw Rouge("pas de son 3 s après le départ (crête ${sonde.lire().peak})")
                    // A preview (a Pad Live pad, a library sound, the Slice peak) sounds without the transport.
                    "crete" -> if (attendre(3_000) { sonde.lire().peak > 0.001f }) vu += "la pré-écoute sonne"
                        else throw Rouge("pré-écoute muette 3 s après le geste (crête ${sonde.lire().peak})")
                    "ecoute" -> vu += ecouter(arg.substringBefore('@').toLong(), arg.substringAfter('@', ""), x0)
                    "silence" -> vu += attendreSilence()
                    "arret" -> if (attendre(5_000) { !sonde.lire().playing }) vu += "la lecture s'arrête" else throw Rouge("la lecture tourne encore 5 s après l'arrêt")
                    "tampon0" -> tampon0 = sonde.lire().buffer
                    "tampon" -> {
                        val avant = tampon0?.takeIf { it > 0 } ?: throw Gris("le moteur ne dit pas la taille de son tampon")
                        // Only a buffer that grew proves the shrink back; one that never grew checks nothing.
                        val haut = sonde.lire().buffer
                        if (haut <= avant) throw Gris("le tampon n'a pas grandi ($haut trames, $avant avant) : rien à vérifier")
                        if (!attendre(arg.toLong()) { sonde.lire().buffer in 1..avant }) {
                            throw Rouge("le tampon reste à ${sonde.lire().buffer} trames (${avant} avant le passage chargé)")
                        }
                        vu += "le tampon revient à ${sonde.lire().buffer} trames"
                    }
                    "scen" -> { vu += delegue(step, arg).take(120); ecranNeuf = true }
                    "cretes" -> vu += cretes(step, arg)
                    // REMIX-SURIMP: words over the studio while Benjamin does the gestures himself; gone when the recipe ends.
                    "consigne" -> consigne(arg)
                    // « regex~N@ms »: at least N distinct tags matching, anywhere in the screen's tree (a list's cards out of view too).
                    "compte" -> attente(arg).let { (quoi, ms) ->
                        val re = Regex(quoi.substringBefore('~'))
                        val voulu = quoi.substringAfter('~').toInt()
                        val n = { j.tagsMatching(re).toSet().size }
                        if (attendre(ms) { n() >= voulu }) vu += "${n()} « ${re.pattern} »" else throw Rouge("${n()} « ${re.pattern} » sur $voulu attendus")
                    }
                    // « tapexpsans=re~tag »: touch the first tag matching re, only when tag is not there yet (REMIX-PRET:
                    // put a prepared song in the project unless one already is).
                    "tapexpsans" -> if (!j.exists(arg.substringAfter('~'))) {
                        val re = Regex(arg.substringBefore('~'))
                        toucher(j.tagsMatching(re).sorted().firstOrNull() ?: throw Gris("« ${re.pattern} » introuvable"))
                    }
                    "vu" -> attente(arg).let { (tag, ms) -> if (attendre(ms) { j.exists(tag) }) vu += "$tag là" else throw Rouge("« $tag » n'apparaît pas") }
                    "pasvu" -> attente(arg).let { (tag, ms) -> if (attendre(ms) { !j.exists(tag) }) vu += "$tag absent" else throw Rouge("« $tag » est encore à l'écran") }
                    "vuexp" -> Regex(arg).let { re -> if (attendre(attenteMs) { ecran().any { re.containsMatchIn(it) } }) vu += "$arg là" else throw Rouge("rien de « $arg » à l'écran") }
                    "pasvuexp" -> Regex(arg).let { re ->
                        if (attendre(attenteMs) { ecran().none { re.containsMatchIn(it) } }) vu += "$arg absent"
                        else throw Rouge("encore à l'écran : ${ecran().filter { re.containsMatchIn(it) }.take(5)}")
                    }
                    "seules" -> {
                        // Exactly these entries: each one without « ? » is there, nothing else of the page's is.
                        val voulues = arg.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                        val permises = voulues.map { it.removeSuffix("?") }.toSet()
                        val requises = voulues.filterNot { it.endsWith("?") }
                        val entree = Regex("^(tool_|plus_).+")
                        var manque: List<String> = requises
                        var deTrop: List<String> = emptyList()
                        val juste = attendre(attenteMs) {
                            val vues = ecran().filter { entree.matches(it) && it !in PLUS_BOUTONS }.toSet()
                            manque = requises.filter { it !in vues }
                            deTrop = vues.filter { it !in permises }.sorted()
                            manque.isEmpty() && deTrop.isEmpty()
                        }
                        if (!juste) throw Rouge(listOfNotNull(manque.takeIf { it.isNotEmpty() }?.let { "absentes : ${it.joinToString(",")}" }, deTrop.takeIf { it.isNotEmpty() }?.let { "en trop : ${it.joinToString(",")}" }).joinToString(" ; "))
                        vu += "${requises.size} tuiles attendues, aucune en trop"
                    }
                    "memo" -> memo[arg] = texte(arg) ?: throw Gris("« $arg » sans texte")
                    "change" -> memo[arg].let { m -> if (m == null) throw Gris("« $arg » pas noté avant"); if (attendre(attenteMs) { texte(arg) != m }) vu += "$arg : $m → ${texte(arg)}" else throw Rouge("« $arg » reste à « $m »") }
                    "egal" -> memo[arg].let { m -> if (m == null) throw Gris("« $arg » pas noté avant"); if (attendre(attenteMs) { texte(arg) == m }) vu += "$arg revient à « $m »" else throw Rouge("« $arg » à « ${texte(arg)} » au lieu de « $m »") }
                    "sansmots" -> {
                        val re = Regex(arg)
                        val fautes = ecran().mapNotNull { t -> texte(t)?.takeIf { re.containsMatchIn(it) }?.let { "$t : $it" } }
                        if (fautes.isNotEmpty()) throw Rouge("mots à revoir : ${fautes.take(6).joinToString(" | ")}")
                        vu += "aucun de « $arg »"
                    }
                    // Lot H2b: what Benjamin reads, tagged or not; a tag's own words; a place that holds; a box ticked.
                    "lit" -> Regex(arg).let { re -> if (attendre(attenteMs) { textes().any { re.containsMatchIn(it) } }) vu += "« $arg » lu" else throw Rouge("aucun texte « $arg » à l'écran (${textes().take(6)})") }
                    "paslit" -> Regex(arg).let { re ->
                        // Absence must hold after the app has had time to react, not just at the first look.
                        j.idle(PAUSE_MS)
                        if (attendre(attenteMs) { textes().none { re.containsMatchIn(it) } }) vu += "pas de « $arg »"
                        else throw Rouge("encore écrit : ${textes().filter { re.containsMatchIn(it) }.take(4)}")
                    }
                    "texte" -> {
                        val tag = arg.substringBefore('~')
                        val re = Regex(arg.substringAfter('~'))
                        if (attendre(attenteMs) { texte(tag)?.let { re.containsMatchIn(it) } == true }) vu += "$tag : « ${texte(tag)} »"
                        else throw Rouge("« $tag » dit « ${texte(tag)} », pas « ${re.pattern} »")
                    }
                    "saisir" -> {
                        val tag = arg.substringBefore('~')
                        if (!saisir(tag, arg.substringAfter('~'))) throw Gris("pas de champ « $tag » à remplir")
                        j.idle(PAUSE_MS)
                    }
                    // Lot H3 (SEA-01): a node a list hides has clipped (empty) bounds: its place does not read, grey.
                    "pos" -> place[arg] = (bornes(arg) ?: throw Gris("« $arg » introuvable")).also { if (it.isEmpty) throw Gris(horsEcran(arg)) }
                    "fixe" -> {
                        val avant = place[arg] ?: throw Gris("aucune place notée avant « $arg »")
                        val b = bornes(arg) ?: throw Rouge("« $arg » a disparu")
                        if (b.isEmpty) throw Gris(horsEcran(arg))
                        if (kotlin.math.abs(b.left - avant.left) > BOUGE_PX || kotlin.math.abs(b.top - avant.top) > BOUGE_PX) {
                            throw Rouge("« $arg » a bougé : (${avant.left.toInt()},${avant.top.toInt()}) → (${b.left.toInt()},${b.top.toInt()})")
                        }
                        vu += "$arg reste en place"
                    }
                    "coche", "pascoche" -> {
                        val voulu = nom == "coche"
                        if (attendre(attenteMs) { coche(arg) == voulu }) vu += "$arg ${if (voulu) "coché" else "décoché"}"
                        else throw (if (coche(arg) == null) Gris("« $arg » ne dit pas s'il est coché") else Rouge("« $arg » ${if (voulu) "pas coché" else "encore coché"}"))
                    }
                    // The project as the app holds it: its fields read as text (« parties=3 », « tempo=128.0 »…).
                    "projet" -> Regex(arg).let { re ->
                        if (projet() == null) throw Gris("le projet ne se lit pas ici")
                        if (attendre(attenteMs) { projet()?.let { re.containsMatchIn(it.toString()) } == true }) vu += "projet : « $arg »"
                        else throw Rouge("le projet ne dit pas « $arg » (${projet().toString().take(160)})")
                    }
                    "memoprojet" -> {
                        projet0 = projet() ?: throw Gris("le projet ne se lit pas ici")
                        instantane0 = instantane()
                    }
                    "parties" -> {
                        val avant = projet0 ?: throw Gris("aucun projet noté avant")
                        val voulu = avant.parties + arg.toInt()
                        if (attendre(attenteMs) { projet()?.parties == voulu }) vu += "parties : ${avant.parties} → $voulu"
                        else throw Rouge("${projet()?.parties} partie(s), $voulu attendue(s)")
                    }
                    "changeprojet", "egalprojet" -> {
                        val avant = projet0 ?: throw Gris("aucun projet noté avant")
                        val pareil = { p: ProjetVu? -> p?.copy(id = avant.id, dureeS = avant.dureeS, disque = avant.disque) == avant }
                        val voulu = nom == "egalprojet"
                        if (attendre(attenteMs) { pareil(projet()) == voulu }) vu += if (voulu) "le projet n'a pas changé" else "le projet a changé"
                        // Lot H3 (G5): « egalprojet=remise » closes a recipe that only looks: a change is the robot's
                        // doing (a stray touch), grey, and the project noted at « memoprojet » is put back.
                        else if (voulu && arg == REMISE) {
                            val remis = instantane0?.let { s -> runCatching { remettre(s) }.getOrDefault(false) } == true
                            // A recipe that pressed undo checks the undo itself: a project not back is the app's fault.
                            if (recette.contains(";unde=")) throw Rouge("l'annulation ne remet pas le projet comme avant${if (remis) " (remis par le robot)" else ""}")
                            throw Gris("le projet n'est pas revenu comme avant${if (remis) " : il est remis" else " et ne peut pas être remis ici"}")
                        } else throw Rouge(if (voulu) "le projet a changé : ${projet().toString().take(160)}" else "le projet n'a pas changé")
                    }
                    else -> error("étape de recette inconnue : $op")
                }
            }
            val pourquoi = vu.joinToString(" ; ").ifBlank { "fait" }.take(400)
            feu(step, Feu.VERT to pourquoi)
            return "vérifié : $pourquoi"
        } catch (g: Gris) {
            val why = g.message ?: "?"
            feu(step, Feu.GRIS to why)
            carnet.add(Carnet.NOTE, step, "${ToutTester.NON_MESURE};$why")
            return "non mesuré : $why"
        } catch (t: EtapeTropLongue) {
            // Lot H3 (B2): the step's time ran out: the robot's doing (a recipe longer than its budget), never red.
            val why = "$TROP_LONGUE : ${t.message ?: "?"}".take(400)
            feu(step, Feu.GRIS to why)
            carnet.add(Carnet.NOTE, step, "${ToutTester.NON_MESURE};$why")
            return "non mesuré : $why"
        } catch (r: Rouge) {
            // The screen's clues are taken now, before the clean-up goes back to the studio.
            val indices = runCatching { ecran().take(8).joinToString(",") }.getOrDefault("?")
            val why = ("${r.message ?: "?"} [écran : $indices]").take(400)
            feu(step, Feu.ROUGE to why)
            throw IllegalStateException(why)
        } catch (x: Exception) {
            // Anything unplanned is red too, never a step without a light.
            feu(step, Feu.ROUGE to "imprévu : ${x.message ?: x.javaClass.simpleName}".take(400))
            throw x
        } finally {
            runCatching { consigne(null) }
            runCatching { arreter() }
            if (couche) runCatching { orienter(null); j.idle(ROTATION_MS) }
            // v19 (FIX-PADLIVE): a full screen the recipe opened (Pad Live) is closed before the way back to the studio.
            runCatching { if (j.exists("padlive_back")) { j.tap("padlive_back", attenteMs); attendre(attenteMs) { !j.exists("padlive") } } }
            // v21 (D1): a sheet the recipe left open (Partager) is closed, and checked gone, before the next test.
            runCatching { Remise.fermerFeuilles(j, retour) }
            runCatching { auStudio() }
        }
    }

    /** A screen the recipe starts from; not reached: grey (the step before left the app elsewhere). */
    private fun aller(ou: String, go: () -> Unit) {
        runCatching(go).onFailure { if (it is EtapeTropLongue) throw it; throw Gris("$ou ne s'ouvre pas (${it.message?.take(80)})") }
        j.idle(PAUSE_MS)
    }

    /**
     * A known scenario played inside the check: it writes its own light under the same step, so that light is read
     * back (grey stays grey, red or orange is red); its failure is red. V26-03b: an orange that only says the load
     * ([Feux.chargeSeule], worst block 70-150 %) stays orange on its own line and the recipe keeps its own verdict.
     */
    private fun delegue(step: String, geste: String): String {
        val avant = carnet.lines().size
        val dit = runCatching { deleguer(step, geste) }.getOrElse { throw Rouge("« $geste » : ${it.message}") }
        val siens = carnet.lines().drop(avant).filter { it.kind == Carnet.FEU && it.step == step }.map { Feu.of(it.text.substringBefore(';')) to it.text.substringAfter(';') }
        siens.firstOrNull { it.first == Feu.ROUGE || it.first == Feu.ORANGE && !Feux.chargeSeule(it.second) }?.let { throw Rouge("« $geste » : ${it.second}") }
        if (dit.startsWith("non mesuré") || siens.any { it.first == Feu.GRIS }) throw Gris("« $geste » non mesuré : ${dit.take(120)}")
        return dit
    }

    /** T10-PAD6: every listed pad sounds and the last one is not far below its neighbours (peak read from each). */
    private fun cretes(step: String, arg: String): String {
        val rangs = arg.split(',')
        val pics = rangs.map { r ->
            val dit = delegue(step, "pad:$r")
            Regex("crête ([0-9.]+)").find(dit)?.groupValues?.get(1)?.toFloatOrNull() ?: throw Gris("pad $r : crête non lue ($dit)")
        }
        val voisins = pics.dropLast(1).maxOrNull() ?: 0f
        val dernier = pics.last()
        val txt = rangs.zip(pics).joinToString(", ") { (r, p) -> "rang $r : ${String.format(Locale.ROOT, "%.3f", p)}" }
        if (voisins > 0f && dernier < voisins * PAD_RAPPORT) throw Rouge("le dernier pad est bien plus bas que ses voisins ($txt)")
        return "crêtes $txt"
    }

    /** Lot H3 (G1): true right after the screen changed (a way to a screen, a touch, back): the next touch waits longer. */
    private var ecranNeuf = false

    /** How long a touch waits for its button: [ECRAN_NEUF_MS] for the first one on a new screen, else [attenteMs]. */
    private fun attenteToucher(): Long = if (ecranNeuf) maxOf(attenteMs, ECRAN_NEUF_MS) else attenteMs

    /** A touch; a button the robot cannot find is grey: the check did not run, it did not fail. */
    private fun toucher(tag: String) {
        deplier(tag)
        runCatching { j.tap(tag, attenteToucher()) }.onFailure { if (it is EtapeTropLongue) throw it; throw Gris("« $tag » introuvable (${it.message?.take(80)})") }
        j.idle(PAUSE_MS)
        ecranNeuf = true
    }

    /**
     * V16-1: a part's row or ▶ (part_open_N, part_play_N) not on screen while its piece is folded in a group of
     * pieces (« Voir les bouts »): the group that holds it, the last one starting at N or before, is unfolded first.
     */
    private fun deplier(tag: String) {
        val n = PARTIE.matchEntire(tag)?.groupValues?.get(1)?.toIntOrNull() ?: return
        if (j.exists(tag)) return
        val groupe = runCatching { ecran() }.getOrDefault(emptyList())
            .mapNotNull { GROUPE.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
            .filter { it <= n }.maxOrNull() ?: return
        runCatching { j.tap("song_section_open_$groupe", attenteMs) }
        j.idle(PAUSE_MS)
    }

    /** T10-CPU's reading: over [ms], no block costs more than the time it has (the slowest and the mean). */
    private fun charge(ms: Long): String {
        val end = System.currentTimeMillis() + ms
        var pire = 0f
        do {
            val l = sonde.lire()
            pire = maxOf(pire, l.cpu, l.cpuWorst)
            if (l.nonFinite) throw Rouge("le son contient des valeurs fausses (NaN)")
            j.idle(250)
        } while (System.currentTimeMillis() < end)
        // Kept at 100 % (a block over its own time): the rule « at most 1 % of blocks at 50 % or more » is only indicative in v27, and « worst block ≤ 70 % » left the stop criterion (lot R2-bis).
        if (pire >= 1f) throw Rouge("un bloc coûte ${(pire * 100).toInt()} % du temps disponible")
        return "pire bloc ${(pire * 100).toInt()} %"
    }

    /**
     * L-B1, L-R7: listens for [ms], four reads a second, and says red what a single reading misses: the song stops by
     * itself, goes silent, jumps, drops and stays low, drops out. [mode]: « bout » for a preview (the transport never
     * runs), « seule » for one stem alone, which may breathe but not die.
     */
    private fun ecouter(ms: Long, mode: String, xruns0: Int): String {
        val lus = ArrayList<Ecoute.Lu>()
        fun seconde() = lus.size / Ecoute.READS_PER_SECOND
        repeat((ms / LECTURE_MS).toInt()) {
            j.idle(LECTURE_MS)
            val l = sonde.lire()
            if (l.nonFinite) throw Rouge("le son contient des valeurs fausses (NaN) à ${seconde()} s d'écoute")
            if (l.xruns > xruns0) throw Rouge("${l.xruns - xruns0} décrochage(s), entendu à ${seconde()} s d'écoute")
            if (mode != BOUT && !l.playing) throw Rouge("la lecture s'arrête toute seule à ${seconde()} s d'écoute")
            lus += Ecoute.Lu(System.currentTimeMillis(), l.xruns, l.cpu, l.peak, playing = true, lufs = l.lufs, drive = l.drive, lane = l.lane)
        }
        if (mode == SEULE) {
            val muet = lus.takeLastWhile { Ecoute.db(it.peak) < Ecoute.SILENCE_DB }.size / Ecoute.READS_PER_SECOND
            if (muet >= SEULE_MUETTE_S) throw Rouge("la piste seule s'éteint : plus rien pendant les $muet dernières secondes")
        } else {
            Ecoute.alertes(lus).firstOrNull()?.let { throw Rouge("le son ne tient pas : ${it.text()}") }
        }
        if (mode.isEmpty()) baisse(lus)?.let { throw Rouge(it) }
        return "${ms / 1000} s d'écoute sans trou"
    }

    /** The last [BAISSE_S] seconds all far under the loudest one before them; null: the level holds. */
    private fun baisse(lus: List<Ecoute.Lu>): String? {
        val s = Ecoute.secondes(lus)
        if (s.size <= BAISSE_S) return null
        val avant = s.dropLast(BAISSE_S).maxOf { it.peakDb }
        val apres = s.takeLast(BAISSE_S).maxOf { it.peakDb }
        return if (avant - apres >= Ecoute.SAUT_DB) "le son baisse de ${(avant - apres).toInt()} dB et reste bas" else null
    }

    /** L-B2: what played is over: [CALME] quiet reads in a row (a loop's own short hole is not a stop). */
    private fun attendreSilence(): String {
        var calme = 0
        repeat(CALME + SURSIS) {
            j.idle(LECTURE_MS)
            calme = if (Ecoute.db(sonde.lire().peak) < Ecoute.SILENCE_DB) calme + 1 else 0
            if (calme >= CALME) return "le son s'arrête"
        }
        throw Rouge("le son tourne encore ${(CALME + SURSIS) * LECTURE_MS / 1000} s après l'arrêt (crête ${sonde.lire().peak})")
    }

    /** « tag@ms »: a reading that waits [ms] (a screen slow to open the first time), else the usual wait. */
    private fun attente(arg: String): Pair<String, Long> {
        val m = ATTENTE.matchEntire(arg) ?: return arg to attenteMs
        return m.groupValues[1] to m.groupValues[2].toLong()
    }

    private fun attendre(ms: Long, ok: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (true) {
            if (runCatching(ok).getOrElse { if (it is EtapeTropLongue) throw it; false }) return true
            if (System.currentTimeMillis() >= end) return false
            j.idle(100)
            Thread.sleep(10)
        }
    }

    private fun feu(step: String, f: Pair<Feu, String>) = carnet.add(Carnet.FEU, step, f.first.mot + ";" + f.second)

    companion object {
        const val PREFIXE = "t10|"
        /** Lot H3 (G1): the first touch on a new screen waits this long before calling the button missing. */
        const val ECRAN_NEUF_MS = 10_000L
        /** Lot H3 (B3): how long an optional touch (tapsi) waits for its button. */
        const val TAPSI_MS = 1_000L

        /** Why a place cannot be read: the node is out of its list's view. */
        fun horsEcran(tag: String) = "« $tag » est hors de l'écran : sa place ne se lit pas"

        /** « egalprojet=remise »: a change is grey and the project is put back (lot H3, G5). */
        const val REMISE = "remise"
        /** Lot H3 (B2): the grey reason of a step that ran out of time; [Reprise.causeRobot] reads it as the robot's. */
        const val TROP_LONGUE = "à cause du robot : étape trop longue"
        const val GRANDE_POLICE = 1.3f
        const val TABLETTE_DP = 600

        /** The gesture Benjamin does once (v21, D6): Android lets no app set the font size, the robot cannot do it. */
        const val REGLAGE_POLICE = "Réglages du téléphone › Affichage › Taille de la police au maximum"
        const val GESTE_POLICE = "$REGLAGE_POLICE, puis relance ce test"

        /** The grey light of a test meant for the big font, played with [echelle]: what to do to play it. */
        fun grandePolice(echelle: Float?): String = "à faire avec la grande police (police à ${echelle ?: "?"}) : $GESTE_POLICE"

        /** V25-07: whether a scenario is only played with the big font (its recipe asks for it, whichever family wrote it). */
        fun demandeGrandePolice(s: Scenarios.Scenario): Boolean =
            s.geste.orEmpty().substringAfter('|').split(';').any { it.trim() == "grand" }

        /** V25-07: the checklist's controls Benjamin judges himself with the big font (the robot never plays them). */
        private val AVEC_TES_YEUX: List<Recette.Controle>
            get() = RecetteReprise.CONTROLES.filter { it.id !in RecetteRobot.RECETTES && "grande police" in it.geste }

        /**
         * V25-07: what the robot says before it starts when the phone's font ([echelle]) is too small: every test of [ids]
         * (null: all of them, and the checklist's own) that would end grey for it, and the setting. Null: nothing to say.
         */
        fun annoncePolice(echelle: Float?, ids: Set<String>? = null): String? {
            if (echelle != null && echelle >= GRANDE_POLICE) return null
            val tests = Scenarios.TOUTES.filter { (ids == null || it.id in ids) && demandeGrandePolice(it) }.distinctBy { it.id }
            if (tests.isEmpty()) return null
            val yeux = if (ids == null) AVEC_TES_YEUX else emptyList()
            return "Ces tests demandent la grande police ; avec ta police actuelle, ils resteront gris :\n" +
                tests.joinToString("\n") { "• " + Scenarios.phrase(Scenarios.clair(it.label)) } +
                (if (yeux.isEmpty()) "" else "\nEt dans la recette, à juger toi-même :\n" + yeux.joinToString("\n") { "• " + it.geste }) +
                "\nPour les jouer : $REGLAGE_POLICE, puis reviens ici."
        }
        private val PARTIE = Regex("part_(?:open|play)_(\\d+)")
        private val ATTENTE = Regex("(.+)@(\\d+)")
        private val GROUPE = Regex("song_section_open_(\\d+)")
        const val PAUSE_MS = 600L

        /** How far (px) a button may drift and still be « in place ». */
        private const val BOUGE_PX = 4f
        const val ROTATION_MS = 1_500L
        /** The last pad's peak may be lower than its loudest neighbour's, not under this share of it. */
        private const val PAD_RAPPORT = 0.25f

        /** One read of a listening ([ecouter], [attendreSilence]). */
        private const val LECTURE_MS = 1_000L / Ecoute.READS_PER_SECOND
        private const val BOUT = "bout"
        private const val SEULE = "seule"
        /** A stem alone that says nothing this long up to the end is dead, not breathing (seconds). */
        private const val SEULE_MUETTE_S = 6
        /** How long the end stays low to be a drop, not a quiet bar (seconds). */
        private const val BAISSE_S = 4
        /** Quiet reads that make a stop, and the reads left before them for what still rings. */
        private const val CALME = 2 * Ecoute.READS_PER_SECOND
        private const val SURSIS = 5 * Ecoute.READS_PER_SECOND

        /** The recipe's steps (a test checks every recipe uses only these). */
        val OPS = setOf(
            "grand", "tablette", "fr", "studio", "choix", "simple", "tap", "tapsi", "long", "unde", "pause", "paysage", "debout", "retour",
            "jouer", "arreter", "jouerarreter", "charge", "propre", "sonne", "crete", "arret", "tampon0", "tampon", "scen", "cretes",
            "vu", "pasvu", "vuexp", "pasvuexp", "seules", "memo", "change", "egal", "sansmots",
            "lit", "paslit", "texte", "saisir", "pos", "fixe", "coche", "pascoche", "projet", "memoprojet", "parties", "changeprojet", "egalprojet", "grissi", "grissans",
            "consigne", "compte", "tapexpsans", "ecoute", "silence",
        )

        private fun ctrl(code: String, suffixe: String, label: String, oracle: String, estimeS: Int, recette: String) = Scenario(
            "t10_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_") + (if (suffixe.isEmpty()) "" else "_$suffixe"),
            Scenarios.phrase(Scenarios.clair(label)), Scenarios.NIVEAU_MESURE, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle, PREFIXE + recette, code,
        )

        private fun neuf(id: String, niveau: String, label: String, oracle: String, estimeS: Int, recette: String) =
            Scenario("t10_$id", label, niveau, maxOf(60_000L, estimeS * 3_000L), estimeS, oracle, PREFIXE + recette)

        /** The nine heavy styles of T10-CPU. */
        val LOURDS_T10 = listOf("phonk", "liquid_dnb", "reggaeton", "industrial_techno", "drill", "deep_house", "jungle", "grime", "jump_up")

        private const val STUDIO_ONGLETS = "vuexp=^tab_.+"

        /**
         * Lot robot-oracles-1215 (D14): Pad Live touched only once it is there for good: « Que veux-tu faire ? » gone
         * from over it, its pads ready, its opening over (a touch or a Retour sooner went to the page leaving).
         */
        internal const val PADLIVE_PRET = "vu=padlive_title@30000;pasvu=launch_page@5000;pasvu=padlive_busy@20000;pause=800"

        /** How long Pad Live may take to leave after its ← or Retour (« Que veux-tu faire ? » drawn back under it). */
        private const val PADLIVE_FIN = 10_000

        /** Buttons the app greys out on purpose, and why: touching one grey is not a fault (D11, p_g2, p_g10). */
        private val GRIS_VOULU = mapOf("structure_timeline" to "la ligne du temps est grisée : le morceau est vide")
        // BenStudio Test v18 (MISC-23, mo5): with ↶ at the thumb, « Plus » and « Partager » leave the top bar for the
        // thumb bar (thumb_more in Simple, thumb_share in Pro): the checks look for every place they can be.
        private const val PLUS = "unde=tab_Plus,top_more,thumb_more"
        private const val PARTAGER = "unde=top_share,thumb_share"
        private const val AIDE = "studio;$PLUS;tap=tool_Aide;vu=help_page"

        /** The tempo's sheet from the bar (its « + » and « − »: the bar shows them only on wide screens; D8). */
        private const val TEMPO = "tap=top_tempo;vu=tempo_sheet"

        /** The tutorials' choice asks « Simple ou Pro ? » first (mode_step): Pro taken, then its level (D12). */
        private const val TUTO_PRO = "tapsi=mode_card_pro;tapsi=tuto_level_pro;vu=tuto_chooser@10000"

        /**
         * RV-MISC23 (the chef's call: G15 kept, Recette stays in Simple): the tiles of Simple's Plus page, as
         * AppSpaces.simplePlusEntries makes them (private to the app: kept in step by hand); « ? »: shown only when offered.
         */
        const val SIMPLE_PLUS = "plus_home?,plus_projects,plus_files?,plus_voice,plus_library,plus_mine,plus_remix,tool_Aide,tool_Reglages,plus_mode,plus_live,plus_bug?,tool_Recette"

        /** The Plus page's own buttons and its scrolling box (AppSpaces: plus_tiles_*), not entries. */
        private val PLUS_BOUTONS = setOf("plus_back", "plus_leave", "plus_tiles_full", "plus_tiles_compact", "plus_tiles_list")
        private const val ANGLAIS = "Solo on|\\bMute\\b|\\bUndo\\b|\\bRedo\\b"

        /** One check per fix (the acceptance sentence is its oracle). */
        val CONTROLES: List<Scenario> = listOf(
            ctrl("SON-1", "", "jouer et arrêter dix fois", "Quand je lance puis j'arrête la lecture dix fois de suite, je n'entends aucun craquement (aucun décrochage).", 40, "studio;scen=repetition:jouer;propre"),
            ctrl("SON-3", "", "le tampon revient après un style lourd", "Après un passage chargé, le retard du son revient à la normale dans la minute.", 120, "studio;tampon0;scen=style:phonk;tampon=60000"),
        ) + LOURDS_T10.map { st ->
            ctrl("T10-CPU", st, "${st.replace('_', ' ')} sans trou", "Le style ${st.replace('_', ' ')} joue sans trou : aucun bloc ne coûte plus de 100 % du temps disponible.", 60, "scen=style:$st;jouer;charge=8000;propre;arreter")
        } + listOf(
            ctrl("T10-PAD6", "", "le pad 6 s'entend", "Dans le Live, le pad 6 s'entend aussi fort que ses voisins.", 30, "cretes=3,4,5"),
            ctrl("F131", "", "Retour ferme la feuille d'abord", "Retour ferme d'abord la feuille ouverte ; il ne sort du projet qu'en dernier.", 15, "studio;tap=top_tempo;vu=tempo_sheet;retour;pasvu=tempo_sheet;$STUDIO_ONGLETS"),
            ctrl("MISC-23", "", "Plus en Simple : ses seules tuiles", "En mode Simple, Plus montre ses tuiles à lui, Recette comprise, et aucune du mode Pro.", 20, "simple;$PLUS;seules=$SIMPLE_PLUS"),
            ctrl("mo26", "", "pas de Hz ni dB en Simple", "En mode Simple, je ne lis ni Hz, ni dB, ni « mes. », ni « Acid 303 ».", 20, "fr;simple;sansmots=\\b(Hz|dB)\\b|mes\\.|Acid 303;tapsi=tab_simple_Mix;sansmots=\\b(Hz|dB)\\b|mes\\.|Acid 303"),
            ctrl("mo9", "", "aucun mot anglais", "Je ne lis aucun mot anglais dans l'appli en français (Solo on, Mute…).", 20, "fr;studio;sansmots=$ANGLAIS;tap=tab_Mix;sansmots=$ANGLAIS"),
            ctrl("mo4", "", "« morceau », pas « projet »", "Je ne lis jamais « projet » pour mon morceau (sauf « Mes projets »).", 20, "fr;studio;tap=top_projects;vu=projects;sansmots=(?i)(?<!mes )\\bprojets?\\b(?! \\(\\.zip\\)| pour l)"),
            ctrl("mo5", "", "partout « Partager »", "La même action s'appelle partout « Partager » : je ne lis ni « Renvoyer » ni « l'export ».", 15, "fr;studio;$PARTAGER;vu=share_sheet;sansmots=Renvoyer|l'export"),
            ctrl("MISC-17", "", "jamais « tuto Facile »", "Je ne lis pas « tuto Facile » : le mode s'appelle Simple partout.", 15, "fr;$AIDE;sansmots=(?i)tuto facile"),
            ctrl("MISC-05", "", "fermer le choix du mode", "Je peux fermer le choix du mode, la carte Pro est là.", 15, "studio;tap=top_mode;vu=mode_card_pro;vu=mode_switch_close;tap=mode_switch_close;pasvu=mode_switch"),
            ctrl("G-2", "", "reprendre en paysage", "En paysage, la grande carte de l'accueil me laisse rouvrir mon morceau d'une touche.", 20, "choix;paysage;vu=launch_continue;tap=launch_continue;$STUDIO_ONGLETS"),
            ctrl("mo11", "", "titre et Défi du Live", "Je lis le titre et « Défi » en haut des pads du Live.", 25, "choix;tap=launch_padlive;$PADLIVE_PRET;vu=padlive_challenge_open;tap=padlive_back;pasvu=padlive@$PADLIVE_FIN;vu=launch"),
        )

        /** Each check's defects (its id → the codes of PLAN-TOUR-10 and TRI-ECRANS-10). */
        val DEFAUTS: Map<String, List<String>> = CONTROLES.associate { it.id to listOf(it.code) }

        /** The checks the home counts and its button plays. */
        val CORRECTIFS: List<String> = CONTROLES.map { it.id }

        private const val C = Scenarios.NIVEAU_CURIEUX
        private const val M = Scenarios.NIVEAU_MOTIVE
        private const val Y = Scenarios.NIVEAU_MOYEN
        private const val F = Scenarios.NIVEAU_CONFIRME
        private const val P = Scenarios.NIVEAU_PRO

        /** The new scenarios: none plays what [Scenarios.LISTE] plays already. */
        val NEUFS: List<Scenario> = listOf(
            neuf("curieux_aide", C, "Curieux : ouvrir l'Aide", "la page d'Aide s'ouvre", 15, AIDE),
            neuf("curieux_tuto_choix", C, "Curieux : le choix des tutos, puis retour", "le choix des tutos s'ouvre et son bouton retour le ferme", 20, "$AIDE;tap=help_tuto;$TUTO_PRO;tap=tuto_chooser_back;pasvu=tuto_chooser"),
            neuf("curieux_padlive_retour", C, "Curieux : les pads, puis Retour", "Retour depuis les pads ramène à l'accueil", 25, "choix;tap=launch_padlive;$PADLIVE_PRET;retour;pasvu=padlive@$PADLIVE_FIN;vu=launch"),
            neuf("curieux_partager_ferme", C, "Curieux : ouvrir et fermer Partager", "la feuille Partager se ferme par sa croix", 15, "studio;$PARTAGER;vu=share_sheet;tap=share_close;pasvu=share_sheet"),
            neuf("curieux_lecture_pouce", C, "Curieux : le gros bouton lecture", "le gros bouton lance le son et l'arrête", 15, "studio;tap=thumb_play;sonne;tap=thumb_play;arret"),
            neuf("curieux_mode_simple", C, "Curieux : passer en mode Simple", "les onglets du mode Simple apparaissent", 15, "simple;vuexp=^tab_simple_.+"),
            neuf("curieux_mots_accueil", C, "Curieux : l'accueil en français", "aucun mot anglais (project, song, play, start) à l'accueil", 10, "fr;choix;sansmots=(?i)\\b(project|song|play|start)\\b"),
            neuf("curieux_grand_aide", C, "Curieux en grande police : l'Aide", "en grande police, la page d'Aide s'ouvre", 15, "grand;$AIDE"),

            neuf("motive_projets_retour", M, "Débutant motivé : Mes projets, puis Retour", "Retour ferme Mes projets et mène à l'accueil, d'où « Continuer » rend le studio", 20, "studio;tap=top_projects;vu=projects;retour;pasvu=projects;vu=launch;tap=launch_continue;$STUDIO_ONGLETS"),
            neuf("motive_tempo_plus", M, "Débutant motivé : tempo +1 puis −1", "le tempo affiché monte puis revient", 15, "studio;memo=top_tempo;$TEMPO;tap=tempo_plus;change=top_tempo;tap=tempo_minus;egal=top_tempo;retour;pasvu=tempo_sheet"),
            neuf("motive_mix_jouer", M, "Débutant motivé : jouer depuis le Mix", "le son sort avec le Mix à l'écran", 20, "studio;tap=tab_Mix;vu=mixer;jouer;sonne;arreter"),
            neuf("motive_simple_jouer", M, "Débutant motivé : jouer en mode Simple", "le son sort et s'arrête en mode Simple", 20, "simple;jouer;sonne;arreter;arret"),
            neuf("motive_aide_retour", M, "Débutant motivé : l'Aide, puis Retour", "Retour ferme l'Aide", 15, "$AIDE;retour;pasvu=help_page"),
            neuf("motive_tuto_retour", M, "Débutant motivé : le choix des tutos, puis Retour", "Retour ferme le choix des tutos", 20, "$AIDE;tap=help_tuto;$TUTO_PRO;retour;pasvu=tuto_chooser"),
            neuf("motive_grand_partage", M, "Débutant motivé en grande police : Partager", "en grande police, la croix de Partager est là et ferme la feuille", 15, "grand;studio;$PARTAGER;vu=share_close;tap=share_close;pasvu=share_sheet"),

            neuf("moyen_retour_partage", Y, "Moyen : Retour ferme Partager", "Retour ferme la feuille Partager, le studio reste", 15, "studio;$PARTAGER;vu=share_sheet;retour;pasvu=share_sheet;$STUDIO_ONGLETS"),
            neuf("moyen_paysage_jouer", Y, "Moyen : tourner le téléphone en jouant", "le son continue sans décrochage quand on tourne le téléphone", 25, "studio;jouer;paysage;pause=3000;sonne;propre;debout;arreter"),
            neuf("moyen_simple_onglets_jouer", Y, "Moyen : changer d'onglet en Simple en jouant", "le son continue sans décrochage d'un onglet Simple à l'autre", 25, "simple;jouer;tap=tab_simple_Mix;tap=tab_simple_Morceau;sonne;propre;arreter"),
            neuf("moyen_tempo_jouer", Y, "Moyen : le tempo en jouant", "le tempo change pendant la lecture sans décrochage", 25, "studio;memo=top_tempo;jouer;$TEMPO;tap=tempo_plus;tap=tempo_plus;change=top_tempo;sonne;propre;tap=tempo_minus;tap=tempo_minus;egal=top_tempo;retour;arreter"),
            neuf("moyen_mode_ferme", Y, "Moyen : Retour ferme le choix du mode", "Retour ferme le choix du mode", 15, "studio;tap=top_mode;vu=mode_switch;retour;pasvu=mode_switch"),
            neuf("moyen_reprise_accueil", Y, "Moyen : reprendre depuis l'accueil", "la carte de l'accueil rouvre le studio", 20, "choix;tap=launch_continue;$STUDIO_ONGLETS"),
            neuf("moyen_mots_partage", Y, "Moyen : Partager en français", "aucun mot anglais (share, export, file) dans Partager", 15, "fr;studio;$PARTAGER;vu=share_sheet;sansmots=(?i)\\b(share|export|file)\\b"),
            neuf("moyen_tuto_simple", Y, "Moyen : les tutos en mode Simple", "le choix des tutos s'ouvre en mode Simple et Retour le ferme", 25, "simple;$PLUS;tap=tool_Aide;vu=help_page;tap=help_tuto;tapsi=mode_card_simple;tapsi=tuto_level_easy;vu=tuto_chooser@10000;retour;pasvu=tuto_chooser"),

            neuf("confirme_jouer_arreter_20", F, "Confirmé : 20 départs-arrêts rapides", "aucun décrochage et la lecture s'arrête après 20 départs", 40, "studio;jouerarreter=20;propre;arret"),
            neuf("confirme_charge_neurofunk", F, "Confirmé : neurofunk sous charge", "aucun bloc à plus de 100 % pendant 15 s de neurofunk", 75, "scen=style:neurofunk;jouer;charge=15000;propre;arreter"),
            neuf("confirme_charge_hard_techno", F, "Confirmé : hard techno sous charge", "aucun bloc à plus de 100 % pendant 15 s de hard techno", 75, "scen=style:hard_techno;jouer;charge=15000;propre;arreter"),
            neuf("confirme_paysage_retour", F, "Confirmé : Retour en paysage", "en paysage, Retour ferme la feuille du tempo et laisse le studio", 20, "studio;paysage;tap=top_tempo;vu=tempo_sheet;retour;pasvu=tempo_sheet;$STUDIO_ONGLETS;debout"),
            neuf("confirme_simple_en_jouant", F, "Confirmé : passer en Simple en jouant", "le passage en Simple pendant la lecture ne fait aucun décrochage", 25, "studio;jouer;simple;propre"),
            neuf("confirme_partage_jouer", F, "Confirmé : Partager pendant la lecture", "le son continue sans décrochage, feuille Partager ouverte puis fermée", 25, "studio;jouer;$PARTAGER;vu=share_sheet;sonne;tap=share_close;pasvu=share_sheet;sonne;propre;arreter"),
            neuf("confirme_padlive_defi", F, "Confirmé : le Défi des pads", "le Défi s'ouvre et montre ses points", 25, "choix;tap=launch_padlive;$PADLIVE_PRET;tap=padlive_challenge_open;vu=padlive_challenge_dots;tap=padlive_back;pasvu=padlive@$PADLIVE_FIN"),
            neuf("confirme_tablette_live", F, "Confirmé sur tablette : jouer dans le Live", "sur tablette, le Live lance et arrête le son", 25, "tablette;studio;tap=tab_Live;vu=live_screen;tap=live_play;sonne;tap=live_play;arret"),

            neuf("pro_charge_jungle_30s", P, "Pro : 30 s de jungle sous charge", "aucun bloc à plus de 100 % ni décrochage pendant 30 s de jungle", 100, "scen=style:jungle;jouer;charge=30000;propre;arreter"),
            neuf("pro_tablette_paysage", P, "Pro sur tablette : le studio couché", "sur tablette couchée, le studio s'ouvre et joue", 30, "tablette;paysage;studio;$STUDIO_ONGLETS;jouer;sonne;arreter;debout"),
            neuf("pro_grand_mode", P, "Pro en grande police : fermer le choix du mode", "en grande police, la croix du choix du mode est là et le ferme", 15, "grand;studio;tap=top_mode;vu=mode_switch_close;tap=mode_switch_close;pasvu=mode_switch"),
            neuf("pro_grand_reprise", P, "Pro en grande police : reprendre", "en grande police, la carte de l'accueil rouvre le studio", 20, "grand;choix;tap=launch_continue;$STUDIO_ONGLETS"),
            neuf("pro_retour_chaine", P, "Pro : Retour, feuille après feuille", "Retour ferme Partager, puis la feuille du tempo, et laisse le studio", 25, "studio;$PARTAGER;vu=share_sheet;retour;pasvu=share_sheet;tap=top_tempo;vu=tempo_sheet;retour;pasvu=tempo_sheet;$STUDIO_ONGLETS"),
            neuf("pro_jouer_arreter_50", P, "Pro : 50 départs-arrêts rapides", "aucun décrochage et la lecture s'arrête après 50 départs", 80, "studio;jouerarreter=50;propre;arret"),
            neuf("pro_charge_reggaeton_paysage", P, "Pro : reggaeton couché sous charge", "aucun bloc à plus de 100 % pendant 15 s de reggaeton, téléphone couché", 80, "scen=style:reggaeton;paysage;jouer;charge=15000;propre;arreter;debout"),
            neuf("pro_mots_partout", P, "Pro : aucun mot anglais, onglet après onglet", "aucun mot anglais dans le studio, le Mix, les Sons et le Live", 30, "fr;studio;sansmots=$ANGLAIS|\\bShare\\b|\\bSettings\\b|\\bLoading\\b;tap=tab_Mix;sansmots=$ANGLAIS;tap=tab_Sons;sansmots=$ANGLAIS;tap=tab_Live;sansmots=$ANGLAIS"),
        )

        val LISTE: List<Scenario> = CONTROLES + NEUFS
    }
}
