package com.pocketstudio.bentest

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel

/** French names of the three songs, as Benjamin reads them. */
internal fun nomMorceau(nom: String) = when (nom) {
    "techno" -> "Techno"
    "acid_techno" -> "Acid techno"
    "pop" -> "Pop"
    else -> nom
}

/** « Moteur seul »'s screen: the songs playing, then each song's lights, and « version d'avant → cette version ». */
@Composable
fun MoteurSeulEcran(etat: MoteurSeul.Etat, long: () -> Unit = MoteurSeul::relancerLong, retour: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Neon.Background).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Moteur seul", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, modifier = Modifier.testTag("moteur_seul_titre"))
        Text(
            if (etat.long) "Les ${MoteurSeul.JOUES.size} morceaux fixes en boucle, ${etat.total * MoteurSeul.SECONDES / 60} min au moins, chacun joué jusqu'au bout, droit dans le moteur, sans aucun écran de l'appli."
            else "${etat.total} morceaux fixes, chacun joué jusqu'au bout (${MoteurSeul.SECONDES} s au moins), droit dans le moteur, sans aucun écran de l'appli.",
            color = Neon.TextSecondary, modifier = Modifier.testTag("moteur_seul_duree"),
        )
        // MS28-06: the long pass starts from here, near the top, so it shows without scrolling.
        if (!etat.enCours) {
            Button(onClick = long, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("moteur_seul_long")) {
                Text("Passe longue : ${MoteurSeul.NOMS_LONG.size / MoteurSeul.JOUES.size} × ${MoteurSeul.SECONDES} s par morceau (~${MoteurSeul.NOMS_LONG.size * MoteurSeul.SECONDES / 60} min)")
            }
        }
        if (etat.enCours) {
            Text(
                "Morceau ${etat.numero} sur ${etat.total} : ${etat.morceau?.let(::nomMorceau) ?: ""}. Pose le téléphone, ne touche à rien.",
                style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("moteur_seul_en_cours"),
            )
            LinearProgressIndicator(progress = { (etat.numero - 1).coerceAtLeast(0).toFloat() / etat.total.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
        }
        etat.erreur?.let { Text(it, color = Neon.RedText, modifier = Modifier.testTag("moteur_seul_erreur")) }
        if (etat.resultats.isNotEmpty() || !etat.enCours) {
            Text(
                etat.versionAvant?.let { "Version d'avant → cette version : $it → ${etat.version}" } ?: "Premier passage sur ce téléphone : rien à comparer encore.",
                color = Neon.TextPrimary, modifier = Modifier.testTag("moteur_seul_versions"),
            )
        }
        etat.resultats.forEach { r -> Carte(r, etat.avant[r.morceau]) }
        if (!etat.enCours) {
            Text("Les résultats sont gardés sur ce téléphone. Touchez Générer le rapport puis envoyez-le.", color = Neon.TextSecondary, modifier = Modifier.testTag("moteur_seul_rapport"))
            Button(onClick = retour, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("moteur_seul_retour")) { Text("Retour au menu") }
        }
    }
}

@Composable
private fun Carte(r: MoteurSeul.Resultat, avant: MoteurSeul.Resultat?) {
    NeonCard(Modifier.testTag("moteur_seul_${r.morceau}")) {
        Row(Modifier.fillMaxWidth()) {
            SectionLabel(nomMorceau(r.morceau))
        }
        Text("${pastille(r.feu)} ${r.feu.mot}", color = couleur(r.feu), modifier = Modifier.testTag("moteur_seul_${r.morceau}_feu"))
        val lignes = listOf(
            Triple("Coupures", r.feuCoupures, Pair(avant?.xruns?.toString(), r.xruns.toString())),
            Triple("Pire bloc", r.feuPireBloc, Pair(avant?.let { Ecoute.pct(it.pireBloc) }, Ecoute.pct(r.pireBloc))),
            Triple("Charge moyenne", r.feuCharge, Pair(avant?.let { Ecoute.pct(it.charge) }, Ecoute.pct(r.charge))),
            Triple("Crête", r.feuCrete, Pair(avant?.let { db(it.crete) }, db(r.crete))),
            Triple("Valeur non finie", r.feuNonFini, Pair(avant?.let { if (it.nonFini) "oui" else "non" }, if (r.nonFini) "oui" else "non")),
            Triple("Latence aller-retour (mesure seule)", r.feuLatence, Pair(avant?.let { latence(it.latenceMs) }, latence(r.latenceMs))),
            Triple("Trous entendus au micro", r.feuTrous, Pair(avant?.let { trous(it.trous) }, trous(r.trous))),
        )
        lignes.forEachIndexed { i, (nom, feu, valeurs) ->
            val (a, ici) = valeurs
            Text(
                "${pastille(feu)} $nom : " + (if (a != null) "$a → $ici" else ici),
                color = if (feu == Feu.VERT) Neon.TextPrimary else couleur(feu),
                modifier = Modifier.testTag("moteur_seul_${r.morceau}_$i"),
            )
        }
    }
}

private fun pastille(f: Feu) = when (f) {
    Feu.VERT -> "🟢"
    Feu.ORANGE -> "🟠"
    Feu.ROUGE -> "🔴"
    Feu.GRIS -> "⚪"
}

@Composable
private fun couleur(f: Feu): Color = when (f) {
    Feu.VERT -> Neon.Acid
    Feu.ORANGE -> Neon.Amber
    Feu.ROUGE -> Neon.RedText
    Feu.GRIS -> Neon.TextSecondary
}

private fun db(v: Float) = Feux.fmt(Ecoute.db(v).toDouble()) + " dB"
private fun latence(ms: Double?) = ms?.let { String.format(java.util.Locale.ROOT, "%.0f ms", it) } ?: "non mesurée"
private fun trous(n: Int?) = n?.toString() ?: "micro non autorisé"
