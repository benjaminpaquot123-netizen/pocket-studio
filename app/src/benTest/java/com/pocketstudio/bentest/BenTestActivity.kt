package com.pocketstudio.bentest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.ui.ScrollHintBox
import com.pocketstudio.ui.rememberScrollHint
import com.pocketstudio.app.AppInfo
import com.pocketstudio.app.MainActivity
import com.pocketstudio.ui.LocalFolding
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.SectionLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * BenStudio Test's own screen, made anew by lot BENTEST-NEUF (Benjamin, 2026-12-29: « tu fais uniquement des paquets de
 * 50 à cliquet avec un vert quand c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les
 * vert »): the packs ([PaquetsListe]) and one « Générer le rapport ». A touch on a pack plays it: the robot first, over
 * the real studio, then one simple question at a time for what only Benjamin can judge.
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
                val reponses by Robot.reponses.collectAsStateWithLifecycle()
                var refresh by remember { mutableIntStateOf(0) }
                // The microphone's checks wait for its answer; refused, they are « passées ».
                val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                    refresh++
                    if (EcouteMicro.reponseMicro()) Robot.microEnAttente?.let { (n, ids) -> Robot.jouer(application, n, ids) }
                }
                val askAll = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { dit ->
                    refresh++
                    // Refused for good, Android shows nothing any more: the way that is left, said.
                    if (dit.any { (p, oui) -> !oui && !shouldShowRequestPermissionRationale(p) }) {
                        Toast.makeText(this, "Si la fenêtre ne revient plus : réglages du téléphone, Applications, BenStudio Test, Autorisations.", Toast.LENGTH_LONG).show()
                    }
                }
                val granted = remember(refresh) { PERMISSIONS.map { (p, label) -> Triple(p, label, autorise(p)) } }
                // REMIX-PRET: the separated songs, read again each time this screen comes back (from the Remix too).
                var chansons by remember { mutableStateOf(emptyList<String>()) }
                LaunchedEffect(Unit) {
                    this@BenTestActivity.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        refresh++
                        chansons = withContext(Dispatchers.IO) { runCatching { ChansonsRemix.noms(this@BenTestActivity) }.getOrDefault(emptyList()) }
                    }
                }
                BenTestScreen(
                    etat = etat,
                    granted = granted,
                    actions = BenTestActions(
                        allow = { askAll.launch(PERMISSIONS.map { it.first }.filterNot(::autorise).toTypedArray()) },
                        jouer = { n, ids -> Robot.jouer(application, n, ids) },
                        jouerMicro = { n, ids ->
                            Robot.microEnAttente = n to ids
                            EcouteMicro.demarrer(
                                autorise = autorise(Manifest.permission.RECORD_AUDIO),
                                demander = { ask.launch(Manifest.permission.RECORD_AUDIO) },
                                lancer = { Robot.jouer(application, n, ids) },
                            )
                        },
                        arreter = Robot::arreter,
                        repondre = { id, r, texte -> Robot.repondre(this, id, r, texte) },
                        refaire = { Robot.refaire(this, it) },
                        preparerRemix = { ChansonsRemix.ouvrir(this) },
                        studio = { startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)) },
                        answer = Robot::answer,
                        annonce = { withContext(Dispatchers.IO) { Robot.annonce(this@BenTestActivity) } },
                        send = ::send,
                    ),
                    reponses = reponses,
                    chansonsRemix = chansons,
                )
            }
        }
    }

    private fun autorise(p: String) = ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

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

    /**
     * « 37.7.44 abc1234 »: the app's number ([AppInfo], as every report) and its short commit (MS29-04). « Moteur seul »
     * has no button any more (lot BENTEST-NEUF); its files and this line stay ready for it.
     */
    @Suppress("unused")
    internal fun versionMoteurSeul(): String {
        val id = resources.getIdentifier("bentest_commit", "string", packageName)
        val commit = if (id != 0) getString(id) else ""
        return MoteurSeul.version(AppInfo.versionName, commit)
    }

    private fun send() {
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) { runCatching { Robot.share(this@BenTestActivity) }.getOrDefault(false) }
            if (!ok) Toast.makeText(this@BenTestActivity, "Le rapport n'a pas pu être préparé.", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        /** What the robot cannot accept by itself: the microphone (it listens to the phone, later steps) and the notifications. */
        val PERMISSIONS = listOf(Manifest.permission.RECORD_AUDIO to "le micro", Manifest.permission.POST_NOTIFICATIONS to "les notifications")
    }
}

class BenTestActions(
    /** Every permission still missing, asked in one go. */
    val allow: () -> Unit = {},
    /** The pack's number and the checks the robot plays now. */
    val jouer: (Int, List<String>) -> Unit = { _, _ -> },
    /** The same for the microphone's checks, once their sentence is read: the microphone asked for if needed. */
    val jouerMicro: (Int, List<String>) -> Unit = { _, _ -> },
    /** « Arrêter après ce contrôle ». */
    val arreter: () -> Unit = {},
    /** Benjamin's answer to a check, with the reason of a « passé » when the screen knows it. */
    val repondre: (String, Recette.Reponse, String) -> Unit = { _, _, _ -> },
    /** A green pack played again: its answers are forgotten. */
    val refaire: (PaquetsListe.Paquet) -> Unit = {},
    /** REMIX-PRET: opens the app's Remix to import and split the two example songs. */
    val preparerRemix: () -> Unit = {},
    /** Opens the studio, to do the gesture asked. */
    val studio: () -> Unit = {},
    /** Benjamin's answer to the robot's own question. */
    val answer: (Boolean) -> Unit = {},
    /** What the report would hold, null when no pack is green; it throws when it cannot be read. */
    val annonce: suspend () -> Robot.Annonce? = { null },
    /** The report sent, once announced. */
    val send: () -> Unit = {},
)

private val GROS = 56.dp

/** How long a new screen takes no touch: the second touch of a double one falls within it, a check read first does not. */
private const val REPIT_NS = 500_000_000L

/**
 * D1 (grave) of the simulation: two quick touches on « ✅ Ça marche » answered two checks, the second unread. Each time
 * [ecran] changes, the touches of the next half second go nowhere, nor does a finger down since the screen before, whenever
 * it is lifted. TalkBack's own activation is no touch: it always goes through.
 */
@Composable
private fun Modifier.unToucherParEcran(ecran: Any): Modifier {
    val pret = remember(ecran) { mutableStateOf(false) }
    LaunchedEffect(ecran) {
        val debut = withFrameNanos { it }
        while (withFrameNanos { it } - debut < REPIT_NS) Unit
        pret.value = true
    }
    val courant by rememberUpdatedState(pret)
    return pointerInput(Unit) {
        awaitPointerEventScope {
            // The screen each finger was put down on.
            val poses = mutableMapOf<PointerId, Any>()
            while (true) {
                val e = awaitPointerEvent(PointerEventPass.Initial)
                e.changes.forEach {
                    if (it.changedToDown()) {
                        poses[it.id] = courant
                        if (!courant.value) it.consume()
                    } else if (it.changedToUp() && (poses.remove(it.id) !== courant || !courant.value)) it.consume()
                }
            }
        }
    }
}

/** A window over the home, under the same rule as a screen; its buttons or « Retour » shut it, never a touch beside it. [bouge]: it opens, or it closes. */
@Composable
private fun Fenetre(
    bouge: () -> Unit, fermer: () -> Unit, titre: String, confirmer: @Composable () -> Unit,
    renoncer: (@Composable () -> Unit)? = null, texte: @Composable () -> Unit,
) {
    DisposableEffect(Unit) {
        bouge()
        onDispose { bouge() }
    }
    AlertDialog(
        onDismissRequest = fermer, title = { Text(titre) }, text = texte, confirmButton = confirmer, dismissButton = renoncer,
        modifier = Modifier.unToucherParEcran(titre), properties = DialogProperties(dismissOnClickOutside = false),
    )
}

/** The screen, from [etat] and [reponses] alone ([granted]: each permission, its words, given or not). */
@Composable
fun BenTestScreen(
    etat: Robot.Etat, granted: List<Triple<String, String, Boolean>>, actions: BenTestActions,
    reponses: Robot.Reponses = Robot.Reponses(),
    chansonsRemix: List<String> = emptyList(),
    paquets: List<PaquetsListe.Paquet> = PaquetsListe.TOUS,
) {
    // The pack on screen, null on the home; the robot's own when it works (after a turn, or a relaunch).
    var ouvert by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(etat.running, etat.paquet) { if (etat.running && etat.paquet != null) ouvert = etat.paquet }
    val notes = reponses.notes
    val aLaMain = reponses.aLaMain.keys
    val manque = buildSet {
        add(Paquets.Besoin.MICRO)
        add(Paquets.Besoin.PRESENCE)
        if (!ChansonsRemix.pretes(chansonsRemix)) add(Paquets.Besoin.REMIX)
        if (LocalDensity.current.fontScale < ScenariosTour10.GRANDE_POLICE) add(Paquets.Besoin.POLICE)
    }
    val paquet = paquets.firstOrNull { it.numero == ouvert }?.takeUnless { Paquets.avancement(it.ids, notes).fini }
    // The last answer given: the home again, where the pack is green.
    LaunchedEffect(paquet == null, etat.running) { if (paquet == null && !etat.running) ouvert = null }
    BackHandler(enabled = paquet != null && !etat.running) { ouvert = null }
    // Each screen opens at its top.
    val defile = androidx.compose.runtime.key(etat.running, etat.question, paquet?.numero, paquet?.let { Paquets.prochaine(it.ids, notes, aLaMain) }) { rememberScrollState() }
    val question = etat.question
    val accueil = question == null && !etat.running && paquet == null
    val controle = paquet?.takeIf { !etat.running }?.let { Paquets.prochaine(it.ids, notes, aLaMain) to Paquets.aPreparer(it.ids, notes, aLaMain, manque)?.first }
    // The check whose answer is awaited, when nothing else comes before it in the pack.
    val aRepondre = controle?.first?.takeIf { controle.second == null && Paquets.aJouer(paquet.ids, notes, aLaMain, manque).isEmpty() }
    // The home behind a window that opens or closes counts as a new screen too.
    var fenetres by remember { mutableIntStateOf(0) }
    val ecran = listOf(etat.running, etat.question, paquet?.numero, controle, fenetres)
    Column(Modifier.fillMaxSize().background(Neon.Background).safeDrawingPadding().unToucherParEcran(ecran)) {
    // A question's words under fixed answers: the fold says when more lies below ("↓ La suite"), and stops saying it at the bottom.
    val suite = question != null || aRepondre != null
    val mots: @Composable (Modifier) -> Unit = { m ->
    Column(
        m.verticalScroll(defile).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(BenTestVersion.TITRE, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_titre"))
        when {
            question != null -> Text(question, style = MaterialTheme.typography.titleLarge, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_question"))
            etat.running -> EnCours(etat, paquets.firstOrNull { it.numero == etat.paquet }, notes, actions.arreter)
            paquet != null -> PaquetOuvert(paquet, reponses, manque, chansonsRemix, actions, retour = { ouvert = null })
            else -> Accueil(paquets, notes, granted, actions, fenetre = { fenetres++ }, toucher = { p ->
                ouvert = p.numero
                Paquets.aJouer(p.ids, notes, aLaMain, manque).takeIf { it.isNotEmpty() }?.let { actions.jouer(p.numero, it) }
            })
        }
    }
    }
    if (suite) ScrollHintBox(rememberScrollHint(defile), Modifier.weight(1f).fillMaxWidth(), bottom = 4.dp) { mots(Modifier.fillMaxSize()) }
    else mots(Modifier.weight(1f).fillMaxWidth())
        // Always in sight at the bottom, whatever the length of the packs' list (its own scroll: a very big text stays reachable).
        // The answers too: whole on the screen at every question, only the words above them scroll.
        when {
            question != null -> BarreReponses(oui = { actions.answer(true) }, non = { actions.answer(false) })
            aRepondre != null -> BarreReponses(
                oui = { actions.repondre(aRepondre, Recette.Reponse.OUI, "") },
                non = { actions.repondre(aRepondre, Recette.Reponse.NON, "") },
                passer = { actions.repondre(aRepondre, Recette.Reponse.PASSE, "") },
            )
        }
        if (accueil) Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) { BoutonRapport(actions) { fenetres++ } }
    }
}

/** The answers to the question on screen, under it and never scrolled away; [passer] only for a check of the pack. */
@Composable
private fun BarreReponses(oui: () -> Unit, non: () -> Unit, passer: (() -> Unit)? = null) {
    // A thin side padding: in a very big text, no word of a button is cut in two.
    val marges = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    HorizontalDivider(color = Neon.SurfaceHigh)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Same height for both, even when a big text needs more lines in one of them.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = oui, contentPadding = marges, modifier = Modifier.heightIn(min = GROS).fillMaxHeight().weight(1f).testTag("bentest_oui")) { Text("✅ Ça marche", textAlign = TextAlign.Center) }
            Button(onClick = non, contentPadding = marges, modifier = Modifier.heightIn(min = GROS).fillMaxHeight().weight(1f).testTag("bentest_non")) { Text("❌ Ça ne marche pas", textAlign = TextAlign.Center) }
        }
        if (passer != null) OutlinedButton(onClick = passer, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_passer")) { Text("Passer") }
    }
}

/** The robot at work: which test, and how to stop. */
@Composable
private fun EnCours(etat: Robot.Etat, paquet: PaquetsListe.Paquet?, notes: Map<String, Recette.Note>, arreter: () -> Unit) {
    paquet?.let { TitrePaquet(it, notes) }
    Text(
        if (etat.presence) "Le robot travaille… Reste près du téléphone, il va te poser des questions."
        else "Le robot travaille… Pose le téléphone, il revient ici tout seul.",
        color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_consigne"),
    )
    if (etat.total > 0) {
        Text("Test ${etat.numero} sur ${etat.total}", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_compteur"))
        LinearProgressIndicator(progress = { etat.numero.toFloat() / etat.total }, modifier = Modifier.fillMaxWidth().testTag("bentest_compteur_barre"), color = Neon.Cyan, trackColor = Neon.SurfaceHigh, drawStopIndicator = {})
    }
    etat.step?.let { Text("Étape : $it", color = Neon.Cyan, modifier = Modifier.testTag("bentest_step")) }
    var arrete by remember { mutableStateOf(false) }
    if (arrete) Text("Le robot s'arrête à la fin de ce contrôle. Tu reprendras là.", color = Neon.Amber, modifier = Modifier.testTag("bentest_arret_demande"))
    else OutlinedButton(onClick = { arrete = true; arreter() }, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_arreter")) { Text("Arrêter après ce contrôle", textAlign = TextAlign.Center) }
}

@Composable
private fun TitrePaquet(p: PaquetsListe.Paquet, notes: Map<String, Recette.Note>) {
    Text("Paquet ${p.numero} : ${p.sujet}", style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_paquet_titre"))
    Text(Paquets.avancement(p.ids, notes).ligne(), color = Neon.TextSecondary)
}

/** A pack stopped, or waiting for something of Benjamin: what to prepare, or the next question. */
@Composable
private fun PaquetOuvert(
    p: PaquetsListe.Paquet, reponses: Robot.Reponses, manque: Set<Paquets.Besoin>, chansons: List<String>, actions: BenTestActions, retour: () -> Unit,
) {
    val notes = reponses.notes
    val aLaMain = reponses.aLaMain.keys
    TitrePaquet(p, notes)
    val aJouer = Paquets.aJouer(p.ids, notes, aLaMain, manque)
    val prep = Paquets.aPreparer(p.ids, notes, aLaMain, manque)
    val id = Paquets.prochaine(p.ids, notes, aLaMain)
    when {
        aJouer.isNotEmpty() -> {
            Text("Le robot a encore ${Paquets.pluriel(aJouer.size, "contrôle")} à jouer.", color = Neon.TextPrimary)
            Button(onClick = { actions.jouer(p.numero, aJouer) }, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_lancer")) { Text("Continuer") }
        }
        prep != null -> Preparation(p, prep.first, prep.second, chansons, actions)
        id != null -> Question(p, id, reponses, actions)
    }
    OutlinedButton(onClick = retour, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_retour")) { Text("Retour aux paquets") }
}

/** What the robot needs before its next checks: said simply, with a way to pass them. */
@Composable
private fun Preparation(p: PaquetsListe.Paquet, besoin: Paquets.Besoin, ids: List<String>, chansons: List<String>, actions: BenTestActions) {
    val n = Paquets.pluriel(ids.size, "contrôle")
    when (besoin) {
        Paquets.Besoin.REMIX -> {
            // PETITS-V37: how long the run lasts is the scenarios' own time, never a figure written by hand.
            val minutes = (Scenarios.TOUTES.filter { it.id in ids }.sumOf { it.estimeS } + 30) / 60
            Text(
                "Il reste $n du Remix (environ ${Paquets.pluriel(minutes, "minute")}, sans toi). Le robot a besoin de tes 2 chansons d'exemple, déjà séparées.",
                color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_remix_phrase"),
            )
            Text(ChansonsRemix.etat(chansons), color = Neon.Amber, modifier = Modifier.testTag("bentest_remix_etat"))
            Button(onClick = actions.preparerRemix, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_preparer_remix")) { Text("Ouvrir le Remix") }
        }
        Paquets.Besoin.POLICE -> Text(
            // V25-07: the checks that wait for the big font are named.
            "Il reste $n à jouer avec la grande police. ${ScenariosTour10.REGLAGE_POLICE}, puis reviens ici.\n" +
                Scenarios.TOUTES.filter { it.id in ids }.joinToString("\n") { "• " + Scenarios.phrase(Scenarios.clair(it.label)) },
            color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_police"),
        )
        Paquets.Besoin.PRESENCE -> {
            Text(
                "Il reste $n à faire à deux. Reste près du téléphone : le robot joue, puis te demande un geste ou ce que tu entends. Tu as environ une minute pour répondre à chaque fois.",
                color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_presence_phrase"),
            )
            Button(onClick = { actions.jouer(p.numero, ids) }, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_lancer")) { Text("Je suis là, on y va") }
        }
        Paquets.Besoin.MICRO -> {
            Text(EcouteMicro.PHRASE, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_micro_phrase"))
            Button(onClick = { actions.jouerMicro(p.numero, ids) }, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_lancer")) { Text("Commencer l'écoute") }
        }
    }
    OutlinedButton(
        onClick = { ids.forEach { actions.repondre(it, Recette.Reponse.PASSE, Paquets.raisonPasse(besoin)) } },
        modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_preparation_passer"),
    ) { Text(if (ids.size == 1) "Passer ce contrôle" else "Passer ces $n", textAlign = TextAlign.Center) }
}

/** One question at a time: the gesture and what should happen; its answers are in [BarreReponses], under it. */
@Composable
private fun Question(p: PaquetsListe.Paquet, id: String, reponses: Robot.Reponses, actions: BenTestActions) {
    val c = Paquets.controle(id) ?: return
    val toutes = Paquets.questions(p.ids, reponses.aLaMain.keys)
    Text("Question ${toutes.indexOf(id) + 1} sur ${toutes.size} · ${c.zone}", color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_question_compteur"))
    CompositionLocalProvider(LocalFolding provides false) {
        NeonCard {
            SectionLabel("Le geste")
            Text(c.geste, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_geste"))
            SectionLabel("Ce que tu dois voir")
            Text(c.attendu, color = Neon.TextPrimary, modifier = Modifier.testTag("bentest_attendu"))
        }
    }
    (reponses.aLaMain[id] ?: RecetteRobot.raison(c))?.takeIf { it.isNotBlank() }?.let {
        Text("Le robot ne peut pas juger : $it" + if (c.enAttente && "en attente" !in it) " (en attente de ses valeurs)" else "", color = Neon.TextSecondary, modifier = Modifier.testTag("bentest_raison"))
    }
    OutlinedButton(onClick = actions.studio, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_studio")) { Text("Ouvrir BenStudio pour essayer", textAlign = TextAlign.Center) }
}

/** The home: the permissions still missing, the packs, and one « Générer le rapport ». */
@Composable
private fun Accueil(
    paquets: List<PaquetsListe.Paquet>, notes: Map<String, Recette.Note>, granted: List<Triple<String, String, Boolean>>, actions: BenTestActions,
    fenetre: () -> Unit, toucher: (PaquetsListe.Paquet) -> Unit,
) {
    var aRefaire by remember { mutableStateOf<PaquetsListe.Paquet?>(null) }
    Text("Touche un paquet : le robot le joue, puis il te pose ses questions.", color = Neon.TextSecondary)
    granted.filterNot { it.third }.takeIf { it.isNotEmpty() }?.let { manquantes ->
        OutlinedButton(onClick = actions.allow, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_allow_micro_notifications")) {
            Text("Autoriser " + manquantes.joinToString(" et ") { it.second }, textAlign = TextAlign.Center)
        }
    }
    paquets.forEach { p ->
        val a = Paquets.avancement(p.ids, notes)
        CartePaquet(p, a) { if (a.fini) aRefaire = p else toucher(p) }
    }
    aRefaire?.let { p ->
        Fenetre(
            fenetre, fermer = { aRefaire = null }, titre = "Le paquet ${p.numero} est fait",
            confirmer = { TextButton(onClick = { aRefaire = null; actions.refaire(p) }, modifier = Modifier.testTag("bentest_refaire")) { Text("Le refaire") } },
            renoncer = { TextButton(onClick = { aRefaire = null }, modifier = Modifier.testTag("bentest_garder")) { Text("Le garder") } },
        ) { Text("Le refaire efface ses ${p.ids.size} réponses. Les autres paquets ne bougent pas.") }
    }
}

@Composable
private fun CartePaquet(p: PaquetsListe.Paquet, a: Paquets.Avancement, toucher: () -> Unit) {
    CompositionLocalProvider(LocalFolding provides false) {
        val etat = (if (a.fini) "Fait" else a.ligne()) + if (a.rates > 0) ", ${a.rates} ❌" else ""
        NeonCard(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = toucher).testTag("bentest_paquet_${p.numero}").semantics { stateDescription = etat }, accent = if (a.fini) Neon.Acid else Neon.TextSecondary) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Paquet ${p.numero}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (a.fini) Neon.Acid else Neon.TextPrimary, modifier = Modifier.weight(1f))
                if (a.fini) Text("✓ Fait", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.Acid, modifier = Modifier.semantics(mergeDescendants = true) {}.testTag("bentest_paquet_${p.numero}_fait"))
            }
            Text(p.sujet, color = Neon.TextPrimary)
            Text(
                a.ligne() + if (a.rates > 0) " · ${a.rates} ❌" else "",
                color = if (a.faits > 0 && !a.fini) Neon.Amber else Neon.TextSecondary, modifier = Modifier.semantics(mergeDescendants = true) {}.testTag("bentest_paquet_${p.numero}_avancement"),
            )
            if (!a.fini && a.faits > 0) LinearProgressIndicator(progress = { a.faits.toFloat() / a.total }, modifier = Modifier.fillMaxWidth(), color = Neon.Amber, trackColor = Neon.SurfaceHigh, drawStopIndicator = {})
        }
    }
}

/** « Générer le rapport »: what goes is said first; nothing green, nothing made. */
@Composable
private fun BoutonRapport(actions: BenTestActions, fenetre: () -> Unit) {
    var demande by remember { mutableStateOf(false) }
    var lu by remember { mutableStateOf(false) }
    var annonce by remember { mutableStateOf<Robot.Annonce?>(null) }
    var erreur by remember { mutableStateOf(false) }
    LaunchedEffect(demande) {
        if (demande) {
            val r = runCatching { actions.annonce() }
            annonce = r.getOrNull()
            erreur = r.isFailure
            lu = true
        }
    }
    fun fermer() { demande = false; lu = false }
    Button(onClick = { demande = true }, modifier = Modifier.fillMaxWidth().heightIn(min = GROS).testTag("bentest_generer_rapport")) { Text("Générer le rapport") }
    if (!lu) return
    val a = annonce
    if (a == null) Fenetre(
        fenetre, ::fermer, if (erreur) "Rapport illisible" else "Aucun paquet vert",
        confirmer = { TextButton(onClick = ::fermer, modifier = Modifier.testTag("bentest_rapport_ok")) { Text("OK") } },
    ) {
        if (erreur) Text("Le téléphone n'a pas pu lire tes réponses. Ferme l'appli, rouvre-la, puis réessaie.", modifier = Modifier.testTag("bentest_rapport_erreur"))
        else Text("Le rapport ne prend que les paquets finis. Finis-en un, puis reviens ici.", modifier = Modifier.testTag("bentest_rapport_vide"))
    } else Fenetre(
        fenetre, ::fermer, "Ce qui part",
        confirmer = { TextButton(onClick = { fermer(); actions.send() }, modifier = Modifier.testTag("bentest_rapport_envoyer")) { Text("Envoyer") } },
        renoncer = { TextButton(onClick = ::fermer, modifier = Modifier.testTag("bentest_rapport_annuler")) { Text("Annuler") } },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(a.texte, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("bentest_rapport_annonce"))
            if (a.detail.isNotBlank()) Text(a.detail)
            if (a.extraits > 0) Text("Avec ${Paquets.pluriel(a.extraits, "extrait")} de 2 s du micro, autour d'un problème entendu.", modifier = Modifier.testTag("bentest_extraits"))
            Text("Les paquets pas finis n'y sont pas.")
        }
    }
}
