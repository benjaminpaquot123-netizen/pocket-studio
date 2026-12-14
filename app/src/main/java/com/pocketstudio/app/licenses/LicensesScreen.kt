package com.pocketstudio.app.licenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.R
import com.pocketstudio.ui.Neon

/**
 * « Licences » (LOT-AUDIT-0-1): the open source bricks the app is made of and their licences.
 * Its place in the menus is wired by AppRoot (lot L17); this file only draws the list.
 */
@Composable
fun LicensesScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Neon.Background).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.licenses_back), tint = Neon.TextPrimary)
            }
            Text(stringResource(R.string.licenses_title), style = MaterialTheme.typography.titleLarge, color = Neon.TextPrimary)
        }
        Text(
            stringResource(R.string.licenses_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = Neon.TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)) {
            items(LicensesData.ENTRIES, key = { it.name }) { e ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(e.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Neon.TextPrimary)
                    Text(e.licence, style = MaterialTheme.typography.bodyMedium, color = Neon.Cyan)
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Neon.Outline)
            }
        }
    }
}

/** The open source bricks of the app and their licences, as THIRD_PARTY.md lists them (LicensesListTest keeps both in step). */
object LicensesData {
    data class Entry(val name: String, val licence: String)

    val ENTRIES: List<Entry> = listOf(
        Entry("Oboe", "Apache-2.0"),
        Entry("DaisySP", "MIT"),
        Entry("libsamplerate", "BSD-2-Clause"),
        Entry("Signalsmith Stretch", "MIT"),
        Entry("Signalsmith Linear", "MIT"),
        Entry("TinySoundFont", "MIT"),
        Entry("GeneralUser GS", "Licence libre de S. Christian Collins (usage sans restriction, copie à héberger soi-même)"),
        Entry("FluidR3 GM", "MIT (Frank Wen)"),
        Entry("MuseScore General", "MIT (S. Christian Collins, dérivée de FluidR3)"),
        Entry("ONNX Runtime", "MIT"),
        Entry("HT-Demucs v4", "MIT"),
        Entry("demucs.onnx", "MIT"),
        Entry("Eigen", "MPL-2.0"),
        Entry("Basic Pitch (Spotify)", "Apache-2.0"),
        Entry("Stable Audio Open Small (Stability AI)", "Stability AI Community License (LICENSE et NOTICE fournis avec le modèle)"),
        Entry("HIIR (Laurent de Soras)", "WTFPL v2 (license.txt)"),
        Entry("Airwindows ClipOnly2 (Chris Johnson)", "MIT"),
        Entry("x42 dpl.lv2 (Fons Adriaensen, Robin Gareus)", "GPL-3.0-or-later"),
        Entry("Suivi de tempo par programmation dynamique (D. P. W. Ellis, « Beat Tracking by Dynamic Programming », *J. New Music Research* 36(1), 2007)", "Méthode seulement, aucun code copié"),
        Entry("Détection d'attaques (J. P. Bello et al., « A Tutorial on Onset Detection in Music Signals », 2005 ; S. Dixon, « Onset Detection Revisited », 2006)", "Méthode seulement, aucun code copié"),
        Entry("Profils de tonalité de Krumhansl et Kessler (1982)", "Données d'une publication scientifique"),
        Entry("Packs styles", "Sorties du modèle, licence Stability AI Community (« Powered by Stability AI »)"),
        Entry("Packs « Sélection » (sel_*, 2026-11-28) : sons choisis par Benjamin", "CC0-1.0 (batterie maison drum_synth.py, boucles maison, sons CC0 listés par auteur dans chaque pack.json) ; GPL-3.0-or-later (basses et synthés rendus par le synthé libre Surge XT) ; licence Stability AI Community (sub et basses générées par Stable Audio Open, « Powered by Stability AI », mention dans la Bibliothèque)"),
        Entry("Freesound : 8 voix courtes (« yeah », « skrrt », « brrr », « kick it ») de unfa (155893), riippumattog (872174), bogenseeberg (475444), Artmasterrich (345424), JapanYoshiTheGamer (384981), elliottdj (685910), melisandepope (572602), jackieAZ (400630)", "CC0-1.0 (vérifiée sur chaque page)"),
        Entry("Kenney audio (Kenney Vleugels) : RPG Audio, Impact Sounds, Interface Sounds, Casino Audio, UI Audio, Digital Audio, Sci-fi Sounds, Voiceover Pack, Music Jingles", "CC0-1.0 (vérifiée sur chaque page et dans License.txt)"),
        Entry("Sons de fête de Pocket Studio (klaxons, sirènes, lasers, montées, chutes, sifflet)", "Originaux, à nous (synthèse maison : oscillateurs, bruit, filtres, écho ; aucun enregistrement ni extrait de disque)"),
        Entry("Kenney Voiceover Pack (8 voix : « Go go go! », « Ready », « Level up! »…)", "CC0-1.0"),
        Entry("OpenGameArt : rubberduck (100 CC0 SFX, 100 CC0 SFX #2, 100 CC0 metal and wood SFX, 75 CC0 breaking/falling/hit, 40 CC0 water/splash/slime, 25 CC0 bang/firework, 50 CC0 retro/synth, 80 CC0 RPG SFX), OwlishMedia (Sound Effects Pack, 87 Clickety Clips), Vinrax (Snap of the fingers sounds), Aj_ (Ping pong sounds), scorcher24 (Scorchers Foley Sounds), unicaegames (Keyboard Soundpack #1), AntumDeluge (Thwack Sounds)", "CC0-1.0 (vérifiée sur chaque page)"),
        Entry("VCSL (Versilian Community Sample Library, Versilian Studios)", "CC0-1.0"),
        Entry("Salamander Grand Piano V3 (Alexander Holm ; SFZ : kinwie)", "CC BY 3.0 Unported (fichier LICENSE du dépôt ; vérifiée le 2026-10-24)"),
        Entry("Splendid Grand Piano (Akai ; SFZ : kinwie, Peter Eastman)", "Domaine public (Akai, 2000 ; README du dépôt)"),
        Entry("VS Chamber Orchestra : Community Edition (Versilian Studios)", "CC0-1.0 (fichier LICENSE)"),
        Entry("T5 tokenizer (Google)", "Apache-2.0"),
        Entry("Plaits + stmlib (Mutable Instruments)", "MIT"),
        Entry("Open303", "MIT"),
        Entry("The Endless Acid Banger (David Whiting)", "CC BY 4.0"),
        Entry("Jetpack Compose (BOM)", "Apache-2.0"),
        Entry("Inter (Google Fonts, v20)", "SIL OFL 1.1"),
        Entry("AndroidX Activity / Lifecycle / Core", "Apache-2.0"),
        Entry("AndroidX Core SplashScreen", "Apache-2.0"),
        Entry("kotlinx.serialization", "Apache-2.0"),
        Entry("Hilbert IIR d'Olli Niemitalo", "domaine public (publication libre de l'auteur)"),
        Entry("kotlinx.coroutines", "Apache-2.0"),
        Entry("Material 3 et Material Icons Extended (Compose)", "Apache-2.0"),
        Entry("Kotlin (bibliothèque standard, plugins Compose et serialization)", "Apache-2.0"),
        Entry("libc++ du NDK Android (libc++_shared.so)", "Apache-2.0 avec exception LLVM"),
    )

    /** A THIRD_PARTY.md usage that keeps the brick out of the app (tests, CI, bench). */
    fun notShipped(usage: String): Boolean = usage.lowercase().let {
        "tests uniquement" in it || "ci seulement" in it || "banc de mesure" in it
    }
}
