package com.pocketstudio.bentest

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pocketstudio.ui.LocalFolding
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.SectionLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * BenStudio Test's own screen (docs/PLAN-TEST-APK.md): the preparation (the microphone and the
 * notifications, two touches), « Lancer l'essai éclair », the run's progress, its question, and
 * « Envoyer le rapport ». The real studio opens over it while the robot works.
 */
class BenTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Robot.look(this)
        reprendre(intent)
        setContent {
            PocketStudioTheme {
                val etat by Robot.etat.collectAsStateWithLifecycle()
                var refresh by remember { mutableIntStateOf(0) }
                // « Écoute au micro » waits for the microphone's answer (kept out of the screen: a turn does not lose it);
                // refused, its steps are « passées ».
                val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                    refresh++
                    if (EcouteMicro.reponseMicro()) Robot.start(application, Robot.MICRO)
                }
                val granted = remember(refresh) { PERMISSIONS.associate { (p, _) -> p to (ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED) } }
                LaunchedEffect(Unit) { Robot.look(this@BenTestActivity) }
                val candidats = remember(etat.running, etat.verdict) { Robot.candidats(this@BenTestActivity) }
                BenTestScreen(
                    etat = etat,
                    candidats = candidats,
                    granted = PERMISSIONS.map { (p, label) -> Triple(p, label, granted[p] == true) },
                    actions = BenTestActions(
                        allow = { p -> ask.launch(p) },
                        start = { Robot.start(application, Robot.ECLAIR) },
                        startTout = { Robot.start(application, Robot.TOUT) },
                        startScenarios = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.RAPIDE) },
                        startScenariosComplets = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.COMPLET) },
                        startRates = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.RATES) },
                        startPartie1 = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.PARTIE_1) },
                        startPartie2 = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.PARTIE_2) },
                        startRetest = { ids -> Robot.start(application, Robot.TOUT, ids) },
                        startOreille = { Robot.start(application, Robot.OREILLE) },
                        startGuides = { Robot.start(application, Robot.GUIDES) },
                        startMicro = {
                            EcouteMicro.demarrer(
                                autorise = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
                                demander = { ask.launch(Manifest.permission.RECORD_AUDIO) },
                                lancer = { Robot.start(application, Robot.MICRO) },
                            )
                        },
                        resume = { Robot.start(application) },
                        answer = Robot::answer,
                        reset = { Robot.reset(this) },
                        send = ::send,
                    ),
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reprendre(intent)
    }

    /** Relaunched by the run's guard after the app died in a step ([Garde]): the run picks up by itself, the next step reopening the studio. */
    private fun reprendre(intent: Intent?) {
        if (intent?.getBooleanExtra(Garde.REPRENDRE, false) != true) return
        intent.removeExtra(Garde.REPRENDRE)
        Robot.start(application)
    }

    private fun send() {
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { Robot.share(this@BenTestActivity) }.getOrDefault(false) }
            if (!ok) android.widget.Toast.makeText(this@BenTestActivity, "Le rapport n'a pas pu être préparé.", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        /** What the robot cannot accept by itself: the microphone (it listens to the phone, later steps) and the notifications. */
        val PERMISSIONS = listOf(Manifest.permission.RECORD_AUDIO to "Autoriser le micro", Manifest.permission.POST_NOTIFICATIONS to "Autoriser les notifications")
    }
}

class BenTestActions(
    val allow: (String) -> Unit = {},
    val start: () -> Unit = {},
    /** « Tout tester » (T1). */
    val startTout: () -> Unit = {},
    /** « Scénarios »: real use by level, a few minutes. */
    val startScenarios: () -> Unit = {},
    /** « Scénarios complets »: all of them (about an hour at most). */
    val startScenariosComplets: () -> Unit = {},
    /** « Refaire les ratés »: only the scenarios failed or not measured last time. */
    val startRates: () -> Unit = {},
    /** « Partie 1 »: every bug fixed since 0.22.1, replayed. */
    val startPartie1: () -> Unit = {},
    /** « Partie 2 »: zones the earlier packs did not cover, one at least per level. */
    val startPartie2: () -> Unit = {},
    /** « Retester les corrections »: the chosen steps' ids. */
    val startRetest: (Set<String>) -> Unit = {},
    /** « Questions à l'oreille » (T3). */
    val startOreille: () -> Unit = {},
    /** « Tests guidés » (lot A2): a headset plugged or unplugged, the battery saver; never in the night's run. */
    val startGuides: () -> Unit = {},
    /** « Écoute au micro » (T1b), once its sentence is read: the microphone asked for if needed, then the run. */
    val startMicro: () -> Unit = {},
    /** « Reprendre »: the run the logbook holds. */
    val resume: () -> Unit = {},
    val answer: (Boolean) -> Unit = {},
    val reset: () -> Unit = {},
    val send: () -> Unit = {},
)

/** The screen, from [etat] alone ([granted]: each permission, its button's words, given or not). */
@Composable
fun BenTestScreen(
    etat: Robot.Etat, granted: List<Triple<String, String, Boolean>>, actions: BenTestActions, candidats: List<Robot.Candidat> = emptyList(),
    /** « Ratés de la dernière fois » (the same list « Refaire les ratés » plays). */
    rates: Int = Scenarios.liste(Scenarios.RATES).size,
) {
    var liste by remember { mutableStateOf(false) }
    var micro by remember { mutableStateOf(false) }
    // « Autres tests », folded by default; kept while « Écoute au micro » or the checklist is open.
    var autres by remember { mutableStateOf(false) }
    val coches = remember(candidats) { mutableStateMapOf<String, Boolean>().apply { candidats.forEach { put(it.id, it.coche) } } }
    Column(
        Modifier.fillMaxSize().background(Neon.Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("BenStudio Test v19", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_titre"))
        val surAccueil = etat.question == null && !etat.running && etat.interrompu == null && etat.verdict == null && etat.partieFinie == null && !micro && !liste
        if (surAccueil) Text(
            "Pourquoi tester : le robot joue l'appli sur ton téléphone, et le rapport dit au chef ce qui marche vraiment. Tes projets ne risquent rien.",
            color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_pourquoi"),
        ) else Text("Le robot teste l'appli tout seul. Tes projets de la vraie appli ne risquent rien.", color = Neon.TextSecondary)
        val question = etat.question
        when {
            question != null -> {
                Text(question, style = MaterialTheme.typography.titleLarge, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_question"))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { actions.answer(true) }, modifier = Modifier.heightIn(min = 56.dp).weight(1f).testTag("bentest_oui")) { Text("✅ Oui") }
                    Button(onClick = { actions.answer(false) }, modifier = Modifier.heightIn(min = 56.dp).weight(1f).testTag("bentest_non")) { Text("❌ Non") }
                }
            }
            etat.running -> {
                Text("Le robot travaille… Pose le téléphone, il revient ici tout seul.", color = Neon.TextPrimary)
                if (etat.total > 0) {
                    Text("Test ${etat.numero} sur ${etat.total}", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_compteur"))
                    LinearProgressIndicator(
                        progress = { etat.numero.toFloat() / etat.total },
                        modifier = Modifier.fillMaxWidth().testTag("bentest_compteur_barre"),
                        color = Neon.Cyan,
                    )
                }
                etat.step?.let { Text("Étape : $it", color = Neon.Cyan, modifier = Modifier.testTag("bentest_step")) }
                EnvoyerMaintenant(actions)
            }
            else -> {
                Text("Préparation", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary)
                granted.forEach { (permission, label, ok) ->
                    if (ok) Text("✓ ${label.removePrefix("Autoriser ")} : autorisé", color = Neon.Acid, modifier = Modifier.testTag("bentest_ok_$permission"))
                    else OutlinedButton(onClick = { actions.allow(permission) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_allow_$permission")) { Text(label) }
                }
                if (etat.joues > 0 || etat.aRejouer > 0) Text(etat.accueil, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_joues"))
                etat.partieFinie?.let {
                    Text(it, style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_partie_finie"))
                    Button(onClick = actions.send, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_envoyer_partie")) { Text("Envoyer le rapport de cette partie") }
                    Button(onClick = actions.resume, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_partie_suivante")) { Text("Partie suivante") }
                }
                etat.interrompu?.let {
                    Text("Le passage s'est arrêté pendant « $it ». Le robot reprendra là, puis passera à la suite.", color = Neon.Amber, modifier = Modifier.testTag("bentest_interrompu"))
                    Button(onClick = actions.resume, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_reprendre")) { Text("Reprendre") }
                }
                etat.verdict?.let {
                    Text((when (etat.passage) { Robot.TOUT -> "Tout tester terminé : "; Robot.SCENARIOS -> "Scénarios terminés : "; Robot.OREILLE -> "Questions à l'oreille terminées : "; Robot.MICRO -> "Écoute au micro terminée : "; Robot.GUIDES -> "Tests guidés terminés : "; else -> "Essai éclair terminé : " }) + it, style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_verdict"))
                    if (etat.extraits > 0) Text(
                        "Le rapport contient ${etat.extraits} extrait" + (if (etat.extraits > 1) "s" else "") + " de 2 s enregistré" + (if (etat.extraits > 1) "s" else "") + " par le micro, autour d'un problème entendu. Rien d'autre du micro.",
                        color = Neon.Amber, modifier = Modifier.testTag("bentest_extraits"),
                    )
                    Button(onClick = actions.send, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_envoyer")) { Text("Envoyer le rapport") }
                }
                // The report can always go, even mid-run (V2); a part or a run over has its own button.
                val libre = etat.interrompu == null && etat.verdict == null && etat.partieFinie == null
                val accueil = libre && !micro && !liste
                if (etat.verdict == null && etat.partieFinie == null && !accueil) EnvoyerMaintenant(actions)
                if (libre && micro) {
                    Text("Écoute au micro", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary)
                    Text(EcouteMicro.PHRASE, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_micro_phrase"))
                    Button(onClick = { micro = false; actions.startMicro() }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_micro_go")) { Text("Commencer") }
                    OutlinedButton(onClick = { micro = false }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_micro_retour")) { Text("Retour") }
                } else if (libre && liste) {
                    Text("Retester les corrections : coche les étapes à refaire", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary)
                    if (coches.none { it.value }) {
                        Text(
                            (if (candidats.none { it.feu != null }) "Aucun passage enregistré sur ce téléphone. " else "") + "Coche les étapes à revoir.",
                            color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_retest_aide"),
                        )
                    }
                    val n = coches.count { it.value }
                    Button(
                        onClick = { actions.startRetest(coches.filterValues { it }.keys.toSet()); liste = false },
                        enabled = n > 0, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_retest_lancer"),
                    ) { Text("Lancer les $n cochées") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { candidats.forEach { coches[it.id] = true } }, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("bentest_retest_tout")) { Text("Tout cocher") }
                        OutlinedButton(onClick = { candidats.forEach { coches[it.id] = false } }, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("bentest_retest_rien")) { Text("Tout décocher") }
                    }
                    // Ticked on opening first (the order is the opening's, so a row never jumps under the finger), then each group.
                    val (dabord, reste) = candidats.partition { it.coche }
                    val sections = listOf("À refaire" to dabord) +
                        reste.groupBy { it.groupe }.toList().sortedBy { (g, _) -> Retest.GROUPES.indexOf(g).let { if (it < 0) Int.MAX_VALUE else it } }
                    sections.filter { it.second.isNotEmpty() }.forEach { (titre, lignes) ->
                        Text(titre, style = MaterialTheme.typography.titleSmall, color = Neon.Cyan, modifier = Modifier.padding(top = 8.dp))
                        lignes.forEach { c ->
                            // The whole row ticks (a finger on the step's name, not only on the small box).
                            Row(
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    .toggleable(value = coches[c.id] == true, role = androidx.compose.ui.semantics.Role.Checkbox, onValueChange = { coches[c.id] = it })
                                    .testTag("bentest_retest_${c.id}"),
                            ) {
                                androidx.compose.material3.Checkbox(checked = coches[c.id] == true, onCheckedChange = null)
                                Text(c.label + (c.feu?.let { " (dernier passage : ${it.mot})" } ?: " (jamais joué)"), color = Neon.TextPrimary)
                            }
                        }
                    }
                    Button(
                        onClick = { actions.startRetest(coches.filterValues { it }.keys.toSet()); liste = false },
                        enabled = n > 0, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_retest_go"),
                    ) { Text(if (n > 0) "Retester $n étape" + (if (n > 1) "s" else "") else "Coche au moins une étape") }
                    OutlinedButton(onClick = { liste = false }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_retest_retour")) { Text("Retour") }
                } else if (libre) {
                    Accueil(etat, actions, candidats, rates, ouvert = autres, ouvrir = { autres = !autres }, micro = { micro = true }, liste = { liste = true })
                }
                if (!libre || accueil) {
                    var effacer by remember { mutableStateOf(false) }
                    if (accueil) {
                        // MENUS-V19: at the home's bottom, smaller text; « Tout recommencer » once something was played.
                        OutlinedButton(onClick = actions.send, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_envoyer_maintenant")) {
                            Text("Envoyer le rapport maintenant", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (etat.joues > 0 || etat.aRejouer > 0) OutlinedButton(onClick = { effacer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recommencer")) {
                            Text("Tout recommencer", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else OutlinedButton(onClick = { effacer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recommencer")) { Text("Tout recommencer") }
                    // V5: the logbook is never lost by one touch.
                    if (effacer) androidx.compose.material3.AlertDialog(
                        onDismissRequest = { effacer = false },
                        title = { Text("Tout effacer ?") },
                        text = { Text("Les tests déjà joués seront perdus.") },
                        confirmButton = { androidx.compose.material3.TextButton(onClick = { effacer = false; actions.reset() }, modifier = Modifier.testTag("bentest_effacer")) { Text("Effacer") } },
                        dismissButton = { androidx.compose.material3.TextButton(onClick = { effacer = false }, modifier = Modifier.testTag("bentest_annuler")) { Text("Annuler") } },
                    )
                }
                etat.message?.let { Text(it, color = Neon.TextSecondary) }
            }
        }
    }
}

/** « Envoyer le rapport maintenant »: the report so far, the run going on (V2). */
@Composable
private fun EnvoyerMaintenant(actions: BenTestActions) {
    OutlinedButton(onClick = actions.send, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_envoyer_maintenant")) { Text("Envoyer le rapport maintenant") }
}

/**
 * The home (lot MENUS-V19, Benjamin 2026-12-05: « Pourquoi tester, qu'est-ce qui reste, parce qu'il y a trop de
 * menus »): what is left, counted, one main button, « Refaire les ratés » only when some failed, the other tests folded.
 */
@Composable
private fun Accueil(
    etat: Robot.Etat, actions: BenTestActions, candidats: List<Robot.Candidat>, rates: Int,
    ouvert: Boolean, ouvrir: () -> Unit, micro: () -> Unit, liste: () -> Unit,
) {
    val ids = candidats.map { it.id }
    val feux = candidats.associate { it.id to it.feu }
    val aControler = Retest.aControler(ids, feux).size
    val jamais = Retest.jamaisJoues(ids, feux).size
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard(Modifier.testTag("bentest_reste")) {
            SectionLabel("Ce qui reste")
            if (aControler == 0 && jamais == 0 && rates == 0) {
                Text("Tout est fait : rien à contrôler, rien de neuf, aucun raté. Tu peux quand même relancer un test plus bas.", color = Neon.Acid, modifier = Modifier.testTag("bentest_reste_fini"))
            } else {
                Text("${pluriel(aControler, "correction")} à contrôler", color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_reste_controler"))
                Text("${pluriel(jamais, "scénario")} jamais ${if (jamais > 1) "joués" else "joué"}", color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_reste_jamais"))
                Text("${pluriel(rates, "raté")} de la dernière fois", color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_reste_rates"))
            }
        }
    }
    Text(
        "Le robot contrôle d'abord les corrections, puis joue seulement ce qu'il n'a jamais joué. Avant : chargeur branché, volume à moitié.",
        color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_controler_prepa"),
    )
    Button(
        onClick = { actions.startRetest(Retest.controlerPuisDecouvrir(ids, feux)) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("bentest_controler"),
    ) { Text("Contrôler puis découvrir", style = MaterialTheme.typography.titleMedium) }
    if (rates > 0) OutlinedButton(onClick = actions.startRates, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_rates")) {
        Text("Refaire les ratés (${rates})")
    }
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClickLabel = if (ouvert) "Replier" else "Déplier", onClick = ouvrir).testTag("bentest_autres"),
            ) {
                Box(Modifier.weight(1f)) { SectionLabel("Autres tests") }
                Text(if (ouvert) "▴" else "▾", color = Neon.TextSecondary)
            }
            if (ouvert) {
                AutreTest("Tout tester", "Tout, environ 1 heure, sans rien toucher.", "bentest_tout", actions.startTout)
                AutreTest("Scénarios rapides", "Débutant, moyen et pro, environ 7 minutes.", "bentest_scenarios", actions.startScenarios)
                AutreTest("Questions à l'oreille", "Tu réponds ✅ ou ❌ à ce que tu entends, 10 minutes.", "bentest_oreille", actions.startOreille)
                AutreTest("Tests guidés", "Avec toi : casque, économie d'énergie, 5 minutes.", "bentest_guides", actions.startGuides)
                AutreTest("Écoute au micro", "Le micro écoute le haut-parleur, pièce calme, 5 minutes.", "bentest_micro", micro)
                AutreTest("Essai éclair", "3 morceaux, 1 export, 1 question, 5 minutes.", "bentest_lancer", actions.start)
                AutreTest("Retester les corrections", "Tu coches toi-même les étapes à refaire.", "bentest_retest", liste)
            }
        }
    }
}

/** One line of « Autres tests »: its name and what it does, short. */
@Composable
private fun AutreTest(titre: String, ligne: String, tag: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(tag)) {
        Column(Modifier.fillMaxWidth()) {
            Text(titre, color = Neon.TextPrimary)
            Text(ligne, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
}

private fun pluriel(n: Int, mot: String) = "$n $mot" + if (n > 1) "s" else ""
