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
import androidx.compose.ui.Alignment
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
 * notifications, two touches), the reprise's checklist by parts, the robot's tests, the run's progress, its question,
 * and one « Générer le rapport » at the bottom (lot C). The real studio opens over it while the robot works.
 */
class BenTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Lot MENU-TEST-1215 (M3): the first start of this version wipes the old reports and results, once.
        Robot.nettoyerUneFois(this)
        garderJournal()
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
                // The checklist's answers, on the phone's disk after each touch: Benjamin can stop at any time.
                var notes by remember { mutableStateOf(runCatching { Robot.recette(this@BenTestActivity).lire().filterValues { it.version == BenTestVersion.NOM } }.getOrDefault(emptyMap())) }
                // Lot H, H2: the robot's answers on the recette appear once its run ends.
                LaunchedEffect(etat.running) { if (!etat.running) runCatching { notes = Robot.recette(this@BenTestActivity).lire().filterValues { it.version == BenTestVersion.NOM } } }
                // REMIX-PRET: the separated songs, read again each time BenTest Studio comes back (from the Remix too).
                var chansons by remember { mutableStateOf(emptyList<String>()) }
                LaunchedEffect(Unit) {
                    this@BenTestActivity.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        chansons = withContext(Dispatchers.IO) { runCatching { ChansonsRemix.noms(this@BenTestActivity) }.getOrDefault(emptyList()) }
                    }
                }
                // « Moteur seul »: the engine alone, its own screen over the menu while it plays and after.
                val moteurSeul by MoteurSeul.etat.collectAsStateWithLifecycle()
                if (moteurSeul.visible) MoteurSeulEcran(moteurSeul, retour = MoteurSeul::fermer)
                else BenTestScreen(
                    etat = etat,
                    candidats = candidats,
                    // Lot BOUTONS-V37: the failed ones are counted in the two home buttons.
                    rates = 0,
                    granted = PERMISSIONS.map { (p, label) -> Triple(p, label, granted[p] == true) },
                    chansonsRemix = chansons,
                    actions = BenTestActions(
                        allow = { p -> ask.launch(p) },
                        start = { Robot.start(application, Robot.ECLAIR) },
                        startTout = { Robot.start(application, Robot.TOUT) },
                        startScenarios = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.RAPIDE) },
                        startScenariosComplets = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.COMPLET) },
                        startRates = { Robot.start(application, Robot.SCENARIOS, paquet = Scenarios.RATES) },
                        startRecette = { Robot.start(application, Robot.SCENARIOS, paquet = RecetteRobot.PAQUET) },
                        startRemix = { Robot.start(application, Robot.SCENARIOS, paquet = ScenariosRemix.PAQUET) },
                        preparerRemix = { ChansonsRemix.ouvrir(this@BenTestActivity) },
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
                        startMoteurSeul = { MoteurSeul.lancer(this@BenTestActivity, lifecycleScope, versionMoteurSeul()) },
                        startMoteurSeulLong = { MoteurSeul.lancer(this@BenTestActivity, lifecycleScope, versionMoteurSeul(), long = true) },
                        resume = { Robot.start(application) },
                        answer = Robot::answer,
                        reset = { Robot.reset(this) },
                        menu = { Robot.retourMenu(this) },
                        send = ::send,
                        noter = { id, r ->
                            val carnet = Robot.recette(this@BenTestActivity)
                            runCatching { carnet.noter(id, r) }
                            // Last answer wins, on disk and here: a failed write or read never loses the answer on screen.
                            notes = runCatching { carnet.lire() }.getOrDefault(notes).filterValues { it.version == BenTestVersion.NOM } + (id to Recette.Note(r, version = BenTestVersion.NOM))
                        },
                    ),
                    notes = notes,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        reprendre(intent)
    }

    /** L-B4b: back after the app stopped in a test: its journal is kept for the report (never while a test runs: it did not stop). */
    private fun garderJournal() {
        val garde = java.io.File(Robot.dir(this), "journal-avant.txt")
        Rapport.journalDAvant = { lines -> Reprise.journalGarde(garde, lines) }
        if (!Robot.etat.value.running) runCatching { Reprise.garderJournal(garde, Robot.carnet(this).lines()) { com.pocketstudio.app.report.AppLog.previous(filesDir) } }
    }

    /** Relaunched by the run's guard after the app died in a step ([Garde]): the run picks up by itself, the next step reopening the studio. */
    private fun reprendre(intent: Intent?) {
        if (intent?.getBooleanExtra(Garde.REPRENDRE, false) != true) return
        intent.removeExtra(Garde.REPRENDRE)
        Robot.start(application)
    }

    /** « 0.9.129 abc1234 »: the app's versionName and its short commit, for « Moteur seul »'s report lines (MS29-04). */
    private fun versionMoteurSeul(): String {
        val id = resources.getIdentifier("bentest_commit", "string", packageName)
        val commit = if (id != 0) getString(id) else ""
        val nom = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()
        return MoteurSeul.version(nom, commit)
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
    /** Lot H, H2: « Lancer la recette par le robot »: the recette's controls it judges alone. */
    val startRecette: () -> Unit = {},
    /** « Remix »: the guided scenarios of the Remix rework ([ScenariosRemix]). */
    val startRemix: () -> Unit = {},
    /** REMIX-PRET: opens the app's Remix to import and split the two example songs. */
    val preparerRemix: () -> Unit = {},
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
    /** « Moteur seul »: 3 fixed songs straight into the engine, no app screen. */
    val startMoteurSeul: () -> Unit = {},
    /** MS-03: the three songs looped for 24 min (the sound stop criterion). */
    val startMoteurSeulLong: () -> Unit = {},
    /** « Reprendre »: the run the logbook holds. */
    val resume: () -> Unit = {},
    val answer: (Boolean) -> Unit = {},
    val reset: () -> Unit = {},
    /** « Retour au menu » (lot H1): the home again, nothing erased. */
    val menu: () -> Unit = {},
    /** « Générer le rapport »: the one report button, every state (lot C). */
    val send: () -> Unit = {},
    /** A checklist answer (lot C). */
    val noter: (String, Recette.Reponse) -> Unit = { _, _ -> },
)

/** The screen, from [etat] alone ([granted]: each permission, its button's words, given or not). */
@Composable
fun BenTestScreen(
    etat: Robot.Etat, granted: List<Triple<String, String, Boolean>>, actions: BenTestActions, candidats: List<Robot.Candidat> = emptyList(),
    /** « Ratés de la dernière fois » (the same list « Refaire les ratés » plays). */
    rates: Int = Scenarios.liste(Scenarios.RATES).size,
    /** The reprise checklist's answers so far, and its parts (lot C). */
    notes: Map<String, Recette.Note> = emptyMap(),
    recette: List<List<Recette.Controle>> = Recette.parties(),
    /** REMIX-PRET: the separated songs on the phone (« Préparer mes 2 chansons » and the Remix run's gate). */
    chansonsRemix: List<String> = emptyList(),
) {
    var liste by remember { mutableStateOf(false) }
    var micro by remember { mutableStateOf(false) }
    // « Écoute au micro » and the checklist stay as their own screens (their tests are outside this batch).
    // The checklist part open (its index), null on the home.
    var partieOuverte by remember { mutableStateOf<Int?>(null) }
    val coches = remember(candidats) { mutableStateMapOf<String, Boolean>().apply { candidats.forEach { put(it.id, it.coche) } } }
    Column(
        Modifier.fillMaxSize().background(Neon.Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(BenTestVersion.TITRE, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_titre"))
        val surAccueil = etat.question == null && !etat.running && etat.interrompu == null && etat.verdict == null && etat.partieFinie == null && !micro && !liste && partieOuverte == null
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
                }
                // The report can always go, even mid-run (V2): « Générer le rapport », at the bottom, in every state.
                val libre = etat.interrompu == null && etat.verdict == null && etat.partieFinie == null
                val ouverte = partieOuverte?.takeIf { libre && it in recette.indices }
                val accueil = libre && !micro && !liste && ouverte == null
                if (ouverte != null) {
                    RecetteEcran(ouverte, recette, notes, actions.noter, ouvrir = { partieOuverte = it }, retour = { partieOuverte = null })
                } else if (libre && micro) {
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
                    AnnoncePolice(coches.filterValues { it }.keys.toSet())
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
                    RecetteCarte(recette, notes, ouvrir = { partieOuverte = it }, robot = actions.startRecette)
                    Accueil(etat, actions, candidats, rates, micro = { micro = true }, liste = { liste = true }, chansonsRemix = chansonsRemix)
                }
                if (!libre || accueil) {
                    var effacer by remember { mutableStateOf(false) }
                    if (accueil) {
                        // MENUS-V19: at the home's bottom, smaller text; « Tout recommencer » once something was played.
                        if (etat.joues > 0 || etat.aRejouer > 0) OutlinedButton(onClick = { effacer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recommencer")) {
                            Text("Tout recommencer", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        // H1: the home again in one touch, nothing erased.
                        OutlinedButton(onClick = actions.menu, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_retour_menu")) { Text("Retour au menu") }
                        OutlinedButton(onClick = { effacer = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recommencer")) { Text("Tout recommencer") }
                    }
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
        // Lot C: the one report button, at the very bottom, whatever the state: every test and every recette part
        // begun (even unfinished) go in it.
        Button(onClick = actions.send, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(top = 8.dp).testTag("bentest_generer_rapport")) {
            Text("Générer le rapport")
        }
    }
}

/** The home's checklist card (lot C): one row per part of 50 at most, how far each went. */
@Composable
internal fun RecetteCarte(parties: List<List<Recette.Controle>>, notes: Map<String, Recette.Note>, ouvrir: (Int) -> Unit, robot: () -> Unit = {}) {
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard(Modifier.testTag("bentest_recette")) {
            SectionLabel("Recette de la reprise")
            Text(
                "Un contrôle à la fois : le geste, puis ce que tu dois voir. Arrête-toi quand tu veux, tu reprends où tu en étais.",
                color = Neon.TextSecondary, style = MaterialTheme.typography.bodySmall,
            )
            // Lot H, H2: how many the robot plays alone, and its button.
            Text(RecetteRobot.resume(parties.flatten()), color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_recette_auto"))
            Button(onClick = robot, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_recette_robot")) {
                Text("Lancer la recette par le robot")
            }
            parties.indices.forEach { i ->
                val fini = Recette.faits(parties[i], notes) == parties[i].size
                OutlinedButton(onClick = { ouvrir(i) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recette_partie_${i + 1}")) {
                    Text(Recette.ligne(i, parties, notes), color = if (fini) Neon.Acid else Neon.TextPrimary)
                }
            }
        }
    }
}

/** One checklist control at a time (lot C): the gesture, what should happen, ✅ ❌ or « Passer », kept after each touch. */
@Composable
internal fun RecetteEcran(
    index: Int, parties: List<List<Recette.Controle>>, notes: Map<String, Recette.Note>,
    noter: (String, Recette.Reponse) -> Unit, ouvrir: (Int) -> Unit, retour: () -> Unit,
) {
    val p = parties[index]
    // Lot H, H2: the robot's controls are not Benjamin's to answer: the next one is the next he judges.
    // A robot's control it could not judge (grey, or never run) can still be answered by hand, on Benjamin's choice.
    var aLaMain by remember(index) { mutableStateOf(false) }
    val c = Recette.prochain(p.filterNot { RecetteRobot.automatique(it) }, notes) ?: if (aLaMain) Recette.prochain(p, notes) else null
    val auRobot = p.count { RecetteRobot.automatique(it) && it.id !in notes }
    Text("Recette · partie ${index + 1} sur ${parties.size}", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_recette_titre"))
    if (c == null) {
        if (auRobot == 0) {
            Text("Partie finie : ${p.size} sur ${p.size}. Ses réponses iront dans le rapport.", color = Neon.Acid, modifier = Modifier.testTag("bentest_recette_partie_finie"))
        } else Text(
            "Partie finie pour toi : ${Recette.faits(p, notes)} sur ${p.size}. Le robot doit encore jouer ${pluriel(auRobot, "contrôle")} : « Lancer la recette par le robot » au menu.",
            color = Neon.Acid, modifier = Modifier.testTag("bentest_recette_attend_robot"),
        )
        if (auRobot > 0) OutlinedButton(onClick = { aLaMain = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recette_a_la_main")) {
            Text("Les répondre moi-même")
        }
        if (index + 1 < parties.size) Button(onClick = { ouvrir(index + 1) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_recette_suivante")) {
            Text("Commencer la partie ${index + 2}")
        }
    } else {
        val n = p.indexOf(c) + 1
        // C2-D6 (v23): the whole checklist's place, as over the studio.
        Pastille.Vue(Pastille.recette(index, parties.map { it.size }, n))
        Text("Contrôle $n sur ${p.size} · ${c.id} · ${c.zone}", color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_recette_compteur"))
        LinearProgressIndicator(progress = { Recette.faits(p, notes).toFloat() / p.size }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
        if (c.enAttente) Text(
            "Contrôle en attente : ses valeurs ne sont pas encore lues. Essaie quand même, sinon « Passer ».",
            color = Neon.Amber, modifier = Modifier.testTag("bentest_recette_en_attente"),
        )
        NeonCard {
            SectionLabel("Le geste")
            Text(c.geste, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_recette_geste"))
            SectionLabel("Ce que tu dois voir")
            Text(c.attendu, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_recette_attendu"))
        }
        RecetteRobot.raison(c)?.let { Text("Ici le robot ne peut pas juger : $it.", color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_recette_raison")) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { noter(c.id, Recette.Reponse.OUI) }, modifier = Modifier.heightIn(min = 56.dp).weight(1f).testTag("bentest_recette_oui")) { Text("✅ Ça marche") }
            Button(onClick = { noter(c.id, Recette.Reponse.NON) }, modifier = Modifier.heightIn(min = 56.dp).weight(1f).testTag("bentest_recette_non")) { Text("❌ Ça ne marche pas") }
        }
        OutlinedButton(onClick = { noter(c.id, Recette.Reponse.PASSE) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recette_passer")) { Text("Passer") }
    }
    OutlinedButton(onClick = retour, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bentest_recette_retour")) { Text("Retour au menu") }
}

/**
 * The home (lot MENUS-V19, Benjamin 2026-12-05: « Pourquoi tester, qu'est-ce qui reste, parce qu'il y a trop de
 * menus »). Lot BOUTONS-V37 (Benjamin 2026-12-17: « Avec les boutons clairs sur uniquement les tests jamais effectués
 * ou recontrôlés uniquement »): two big buttons with their count, « Jamais testés (N) » and « À recontrôler (N) », N
 * being what the run plays; what serves Benjamin (the Remix to import the MP3s, the ear, the microphone) stays shown;
 * the tests that replay green steps fold under « Autres tests », opened with a touch (it replaces lot MENU-TEST-1215's
 * M1, every button always shown, tested by MenuTest1215Test.everyTestHasItsButtonOnTheFirstScreen).
 */
@Composable
private fun Accueil(
    etat: Robot.Etat, actions: BenTestActions, candidats: List<Robot.Candidat>, rates: Int,
    micro: () -> Unit, liste: () -> Unit, chansonsRemix: List<String> = emptyList(),
) {
    val ids = candidats.map { it.id }
    val feux = candidats.associate { it.id to it.feu }
    val jamais = Retest.jamaisTestes(ids, feux)
    val recontroler = Retest.aRecontroler(ids, feux)
    var autres by rememberSaveable { mutableStateOf(false) }
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard(Modifier.testTag("bentest_reste")) {
            SectionLabel("Ce qui reste")
            if (jamais.isEmpty() && recontroler.isEmpty() && rates == 0) {
                Text("Tout est fait : rien de neuf, rien à recontrôler. Les tests déjà verts sont dans « Autres tests ».", color = Neon.Acid, modifier = Modifier.testTag("bentest_reste_fini"))
            }
            Text(
                "Avant : chargeur branché, volume à moitié. Le robot ne joue que ce qui est écrit sur le bouton.",
                color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_controler_prepa"),
            )
            AnnoncePolice()
            Button(
                onClick = { actions.startRetest(jamais) }, enabled = jamais.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(top = 8.dp).testTag("bentest_jamais"),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Jamais testés (${jamais.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Les tests jamais passés sur ce téléphone, les nouveaux compris.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = { actions.startRetest(recontroler) }, enabled = recontroler.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(top = 8.dp).testTag("bentest_controler"),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Text("À recontrôler (${recontroler.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Les corrections à vérifier et les tests rouges ou gris d'avant.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    if (rates > 0) OutlinedButton(onClick = actions.startRates, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("bentest_rates")) {
        Text("Refaire les ratés (${rates})")
    }
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard(Modifier.testTag("bentest_avec_toi")) {
            SectionLabel("Avec toi")
            // REMIX-PRET: the two songs are prepared once in the app's Remix, the run only starts once both are separated.
            AutreTest("Préparer mes 2 chansons", ChansonsRemix.etat(chansonsRemix), "bentest_remix_preparer", actions.preparerRemix)
            var manque by remember { mutableStateOf(false) }
            val pretes = ChansonsRemix.pretes(chansonsRemix)
            AutreTest(
                "Remix", "La refonte du Remix se joue seule avec tes 2 chansons préparées, environ ${ScenariosRemix.MINUTES} minutes.", "bentest_remix",
                { if (pretes) { manque = false; actions.startRemix() } else manque = true },
            )
            if (manque && !pretes) Text(
                "Il manque tes chansons : touche d'abord « Préparer mes 2 chansons ».",
                color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_remix_manque"),
            )
            AutreTest("Questions à l'oreille", "Tu réponds ✅ ou ❌ à ce que tu entends, 10 minutes.", "bentest_oreille", actions.startOreille)
            AutreTest("Écoute au micro", "Le micro écoute le haut-parleur, pièce calme, 5 minutes.", "bentest_micro", micro)
        }
    }
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard {
            Box(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { autres = !autres }.testTag("bentest_autres"),
                contentAlignment = Alignment.CenterStart,
            ) { SectionLabel(if (autres) "Autres tests ▲" else "Autres tests ▼ (déjà verts compris)") }
            if (autres) {
                AutreTest("Tout tester", "Tout, environ 1 heure, sans rien toucher.", "bentest_tout", actions.startTout)
                AutreTest("Scénarios rapides", "Débutant, moyen et pro, environ 7 minutes.", "bentest_scenarios", actions.startScenarios)
                AutreTest("Tests guidés", "Avec toi : casque, économie d'énergie, 5 minutes.", "bentest_guides", actions.startGuides)
                AutreTest("Moteur seul", "3 morceaux de 40 s joués droit dans le moteur, sans écran de l'appli.", "bentest_moteur_seul", actions.startMoteurSeul)
                AutreTest("Moteur seul long", "Les 3 morceaux en boucle pendant 24 min, droit dans le moteur.", "bentest_moteur_seul_long", actions.startMoteurSeulLong)
                AutreTest("Essai éclair", "3 morceaux, 1 export, 1 question, 5 minutes.", "bentest_lancer", actions.start)
                AutreTest("Retester les corrections", "Tu coches toi-même les étapes à refaire.", "bentest_retest", liste)
            }
        }
    }
}

/**
 * V25-07: said before any run, the tests the phone's font leaves grey ([ids], null: all the home can launch); nothing
 * with the big font. The font is read where [ScenariosTour10] reads it, so the two never disagree.
 */
@Composable
private fun AnnoncePolice(ids: Set<String>? = null) {
    val texte = ScenariosTour10.annoncePolice(android.content.res.Resources.getSystem().configuration.fontScale, ids) ?: return
    Text(texte, color = Neon.Amber, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp).testTag("bentest_police"))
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
