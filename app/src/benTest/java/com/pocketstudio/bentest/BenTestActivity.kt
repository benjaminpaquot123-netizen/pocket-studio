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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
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
fun BenTestScreen(etat: Robot.Etat, granted: List<Triple<String, String, Boolean>>, actions: BenTestActions, candidats: List<Robot.Candidat> = emptyList()) {
    var liste by remember { mutableStateOf(false) }
    var micro by remember { mutableStateOf(false) }
    val coches = remember(candidats) { mutableStateMapOf<String, Boolean>().apply { candidats.forEach { put(it.id, it.coche) } } }
    Column(
        Modifier.fillMaxSize().background(Neon.Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("BenStudio Test", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
        Text("Le robot teste l'appli tout seul. Tes projets de la vraie appli ne risquent rien.", color = Neon.TextSecondary)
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
                if (etat.joues > 0) Text("${etat.joues} test" + (if (etat.joues > 1) "s" else "") + " déjà joué" + (if (etat.joues > 1) "s" else ""), color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_joues"))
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
                if (etat.verdict == null && etat.partieFinie == null) EnvoyerMaintenant(actions)
                val libre = etat.interrompu == null && etat.verdict == null && etat.partieFinie == null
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
                    // « Contrôler puis découvrir » (Benjamin, 2026-12-04): the checks not seen green, then only the never played.
                    val ids = candidats.map { it.id }
                    val feux = candidats.associate { it.id to it.feu }
                    Text(
                        "Contrôler puis découvrir : le robot rejoue d'abord les correctifs à contrôler, puis seulement les scénarios jamais joués, et laisse l'écran s'éteindre à la fin. Chargeur branché, volume à moitié.",
                        color = Neon.TextSecondary,
                    )
                    Text(Retest.texteControler(ids, feux), color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_controler_compte"))
                    Button(
                        onClick = { actions.startRetest(Retest.controlerPuisDecouvrir(ids, feux)) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_controler"),
                    ) { Text("Contrôler puis découvrir") }
                    Text(
                        "Tout tester : environ 1 heure, sans rien toucher. Avant : chargeur branché, pièce calme, « Ne pas déranger » activé, volume à moitié. " +
                            "Le robot joue les 37 styles, fait 4 exports, mesure la latence, suit le Guide, tourne l'écran, puis laisse l'écran s'éteindre.",
                        color = Neon.TextSecondary,
                    )
                    OutlinedButton(onClick = actions.startTout, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_tout")) { Text("Tout tester") }
                    Text("Refaire les ratés : ${Scenarios.liste(Scenarios.RATES).size} scénarios ratés ou non mesurés la dernière fois. Son allumé, volume à moitié, sans couper ni quitter l'appli.", color = Neon.TextSecondary)
                    Button(onClick = actions.startRates, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_rates")) { Text("Refaire les ratés") }
                    Text("Partie 1 : ${Scenarios.liste(Scenarios.PARTIE_1).size} scénarios, environ ${Scenarios.liste(Scenarios.PARTIE_1).sumOf { it.estimeS } / 60} minutes. Le robot rejoue chaque correction depuis la v11 et remesure les trois échecs du rapport 0.22.1-7.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startPartie1, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_partie1")) { Text("Partie 1 : les bugs corrigés") }
                    Text("Partie 2 : ${Scenarios.liste(Scenarios.PARTIE_2).size} scénarios, environ ${Scenarios.liste(Scenarios.PARTIE_2).sumOf { it.estimeS } / 60} minutes. Le robot joue des gestes neufs comme un curieux, un débutant motivé, un moyen, un confirmé et un pro.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startPartie2, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_partie2")) { Text("Partie 2 : tous les niveaux") }
                    Text("Scénarios rapides : ${Scenarios.liste(Scenarios.RAPIDE).size} scénarios, environ 7 minutes, sans rien toucher. Le robot joue comme un débutant, un moyen et un pro : morceau, projet enregistré, break, effet, Live, export, latence, décrochages.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startScenarios, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_scenarios")) { Text("Scénarios rapides") }
                    Text("Scénarios complets : ${Scenarios.LISTE.size} scénarios, de 30 minutes à 1 heure, chargeur branché. En plus : tous les styles, chaque effet, chaque piste, les pads, les tempos extrêmes, les répétitions, le Guide sur 3 styles.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startScenariosComplets, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_scenarios_complets")) { Text("Scénarios complets") }
                    Text("Essai éclair : environ 5 minutes. Le robot fait 3 morceaux, 1 export, visite 5 écrans, puis te pose 1 question.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.start, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_lancer")) { Text("Lancer l'essai éclair") }
                    Text("Questions à l'oreille : environ 10 minutes. Le robot lance les morceaux, une question à la fois s'affiche en haut de l'écran : ✅ ou ❌.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startOreille, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_oreille")) { Text("Questions à l'oreille") }
                    Text("Tests guidés : environ 5 minutes, avec toi. Le robot te demande de brancher ou débrancher ton casque, puis d'allumer l'économie d'énergie.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = actions.startGuides, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_guides")) { Text("Tests guidés") }
                    Text("Écoute au micro : environ 5 minutes, téléphone posé, pièce calme. Le robot écoute le haut-parleur avec le micro.", color = Neon.TextSecondary)
                    OutlinedButton(onClick = { micro = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_micro")) { Text("Écoute au micro") }
                    OutlinedButton(onClick = { liste = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_retest")) { Text("Retester les corrections") }
                    Text(Retest.texteCorrectifs(candidats.associate { it.id to it.feu }), color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_correctifs_compte"))
                    OutlinedButton(onClick = { actions.startRetest(ScenariosTour10.CORRECTIFS.toSet()) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_correctifs")) { Text("Contrôler les correctifs") }
                }
                if (!libre) {
                    var effacer by remember { mutableStateOf(false) }
                    OutlinedButton(onClick = { effacer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recommencer")) { Text("Tout recommencer") }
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
