@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.settings

import com.pocketstudio.ui.named
import com.pocketstudio.ui.pressScale
import com.pocketstudio.model.i18n.tr
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt

class SettingsActions(
    val update: ((AppSettings) -> AppSettings) -> Unit = {},
    val reset: () -> Unit = {},
    val openGuide: () -> Unit = {},
    /** T17-72: the pages that set the sound and the keyboard, found here too (they stay in Plus). */
    val pages: List<SettingsPage> = emptyList(),
)

/** A page Réglages leads to: its name, what it does, its way. */
class SettingsPage(val tag: String, val label: String, val hint: String, val open: () -> Unit)

/** Réglages: look, notes, feel, sound; the same for every project. */
@Composable
fun SettingsScreen(s: AppSettings, version: String, actions: SettingsActions) {
    val chip = pillColors()
    // On a tablet: look and feel on the left, sound and help on the right.
    com.pocketstudio.ui.AdaptivePanes(Modifier.testTag("settings"), spacing = 12.dp, first = {
        NeonCard {
            SectionLabel(tr("Affichage"))
            // Phase 36: the Mode simple or every tool; the project stays the same either way.
            // Owner (2026-10-29): it is the open project's mode (each project keeps its own).
            Text(tr("Mode de ce morceau"), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = s.simpleMode, onClick = { actions.update { it.copy(simpleMode = true) } }, label = { Text(tr("Simple : %d onglets", com.pocketstudio.app.ui.SimpleTab.entries.size)) },
                    colors = chip, modifier = Modifier.testTag("mode_simple"))
                FilterChip(selected = !s.simpleMode, onClick = { actions.update { it.copy(simpleMode = false) } }, label = { Text(tr("Pro : tous les outils")) },
                    colors = chip, modifier = Modifier.testTag("mode_full"))
            }
            Text(tr("Changer de façon de travailler ne change rien à tes morceaux."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            Text(tr("Langue"), style = MaterialTheme.typography.bodyMedium)
            LanguagePicker()
            Text(tr("Thème"), style = MaterialTheme.typography.bodyMedium)
            AppTheme.entries.forEach { t ->
                FilterChip(selected = s.theme == t, onClick = { actions.update { it.copy(theme = t) } }, label = { Text(t.label) },
                    colors = chip, modifier = Modifier.testTag("theme_${t.name}"))
            }
            Text(tr("Taille de l'interface"), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppSettings.UI_SCALES.forEach { scale ->
                    FilterChip(selected = s.uiScale == scale, onClick = { actions.update { it.copy(uiScale = scale) } },
                        label = { Text(com.pocketstudio.model.i18n.percent((scale * 100).roundToInt())) }, colors = chip, modifier = Modifier.testTag("scale_${(scale * 100).roundToInt()}"))
                }
            }
            Text(tr("Noms des notes"), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = !s.englishNotes, onClick = { actions.update { it.copy(englishNotes = false) } }, label = { Text(tr("Do Ré Mi")) }, colors = chip)
                FilterChip(selected = s.englishNotes, onClick = { actions.update { it.copy(englishNotes = true) } }, label = { Text("C D E") }, colors = chip)
            }
        }
        NeonCard {
            SectionLabel(tr("Toucher"))
            Toggle(tr("Vibrations"), tr("Une petite vibration sur les pads et les appuis longs."), s.haptics, "haptics") { v -> actions.update { it.copy(haptics = v) } }
            Toggle(tr("Battre la mesure en Live"), tr("Une petite vibration à chaque temps pendant que la page Live joue."), s.liveBeatHaptics, "live_beat_haptics") { v ->
                actions.update { it.copy(liveBeatHaptics = v) }
            }
            Toggle(tr("Écran toujours allumé pendant la lecture"), tr("L'écran ne s'éteint pas tant que la musique joue."), s.keepScreenOn, "keep_screen") { v ->
                actions.update { it.copy(keepScreenOn = v) }
            }
        }
    }, second = {
        NeonCard {
            SectionLabel(tr("Son"))
            Toggle(tr("Battement à l'ouverture"), tr("Deux battements de cœur en vibration quand l'appli s'ouvre. Rien si le téléphone est en silencieux."), s.introSound, "intro_sound") { v ->
                actions.update { it.copy(introSound = v) }
            }
            Text(tr("Volume du métronome : %d %%", (s.metronomeLevel * 100).roundToInt()), style = MaterialTheme.typography.bodyMedium)
            ProSlider(value = s.metronomeLevel, onValueChange = { v -> actions.update { it.copy(metronomeLevel = v) } }, label = tr("Volume du métronome"), valueText = com.pocketstudio.model.i18n.percent((s.metronomeLevel * 100).roundToInt()), modifier = Modifier.testTag("metronome_level"))
            Text(tr("Décompte avant d'enregistrer"), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0 to tr("Aucun"), 1 to tr("1 mesure"), 2 to tr("2 mesures")).forEach { (bars, label) ->
                    FilterChip(selected = s.recordCountIn == bars, onClick = { actions.update { it.copy(recordCountIn = bars) } }, label = { Text(label) }, colors = chip)
                }
            }
            if (s.recordCountIn == 0) {
                Text(tr("Pour le micro, le décompte dure quand même 1 mesure : ta prise commence pile sur le temps."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            FilterChip(
                selected = s.metronomeInTakes, onClick = { actions.update { it.copy(metronomeInTakes = !it.metronomeInTakes) } },
                label = { Text(tr("Métronome pendant les prises")) }, colors = chip, modifier = Modifier.testTag("metronome_in_takes"),
            )
            Text(tr("Mode du son"), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppSettings.BUFFERS.forEach { (bursts, label) ->
                    FilterChip(selected = s.bufferBursts == bursts, onClick = { actions.update { it.copy(bufferBursts = bursts) } }, label = { Text(label) },
                        colors = chip, modifier = Modifier.testTag("buffer_$bursts"))
                }
            }
            Text(
                tr("« Rapide » répond au doigt sans délai. Si le son craque, passe à « Sûr » : un tout petit peu plus de retard, mais fini les craquements."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
            actions.pages.forEach { p ->
                OutlinedButton(onClick = p.open, modifier = Modifier.fillMaxWidth().testTag("settings_page_${p.tag}")) { Text(p.label) }
                Text(p.hint, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
        }
        NeonCard {
            SectionLabel(tr("Aide"))
            OutlinedButton(onClick = actions.openGuide, modifier = Modifier.fillMaxWidth().testTag("open_guide")) { Text(tr("Revoir la visite rapide")) }
            GlossaryButton("settings_glossary")
            var lexicon by rememberSaveable { mutableStateOf(false) }
            OutlinedButton(onClick = { lexicon = !lexicon }, modifier = Modifier.fillMaxWidth().testTag("open_lexicon")) {
                Text(if (lexicon) tr("Fermer le lexique") else tr("Lexique : les mots de la musique expliqués"))
            }
            if (lexicon) {
                Text(tr("Partout dans l'appli, le petit « ? » à côté d'un mot l'explique aussi."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Glossary.ALL.forEach { h ->
                    Column(Modifier.testTag("lexicon_${h.term}")) {
                        Text(h.term, style = MaterialTheme.typography.titleSmall, color = Neon.Cyan)
                        Text(h.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            // T18-LICENCES: the open source bricks and their licences, over the settings; ← comes back here.
            var licences by rememberSaveable { mutableStateOf(false) }
            OutlinedButton(onClick = { licences = true }, modifier = Modifier.fillMaxWidth().testTag("open_licenses")) { Text(tr("Licences")) }
            if (licences) com.pocketstudio.ui.ScaledDialog(
                onDismissRequest = { licences = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            ) { com.pocketstudio.app.licenses.LicensesScreen(onBack = { licences = false }) }
            // F57, LP-75: the reset asks first, then says what went back to its default and what stayed.
            var asking by rememberSaveable { mutableStateOf(false) }
            var done by rememberSaveable { mutableStateOf(false) }
            val resetContext = androidx.compose.ui.platform.LocalContext.current
            TextButton(onClick = { asking = true }, modifier = Modifier.fillMaxWidth().testTag("settings_reset")) { Text(tr("Remettre les réglages par défaut")) }
            if (asking) {
                com.pocketstudio.ui.ScaledAlertDialog(
                    onDismissRequest = { asking = false },
                    modifier = Modifier.testTag("settings_reset_dialog"),
                    title = { Text(tr("Remettre les réglages par défaut ?")) },
                    text = { Text(tr("L'affichage, les noms des notes, le toucher et le son reprennent leurs réglages de départ. Ta langue, ton mode et tes effets favoris restent.")) },
                    confirmButton = {
                        TextButton(onClick = { asking = false; actions.reset(); NotesChoice.set(resetContext, false); done = true }, modifier = Modifier.testTag("settings_reset_confirm")) { Text(tr("Remettre")) }
                    },
                    dismissButton = { TextButton(onClick = { asking = false }, modifier = Modifier.testTag("settings_reset_cancel")) { Text(tr("Annuler")) } },
                )
            }
            if (done) {
                Text(
                    tr("C'est fait : l'affichage, les noms des notes, le toucher et le son sont revenus à leurs réglages de départ."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.Acid, modifier = Modifier.testTag("settings_reset_done"),
                )
            }
            Text("BenStudio $version", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    })
}

/** « Les mots de la musique, à écouter »: the glossary with a sound for each word (phase 39). */
@Composable
private fun GlossaryButton(tag: String) {
    val learn = com.pocketstudio.app.learn.LocalLearn.current
    androidx.compose.material3.Button(onClick = { learn.open("") }, modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 48.dp).testTag(tag)) {
        androidx.compose.material3.Icon(Icons.Filled.LibraryMusic, contentDescription = null)
        Text("  " + tr("Les mots de la musique, à écouter"))
    }
}

@Composable
private fun Toggle(title: String, hint: String, checked: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onChange, modifier = Modifier.testTag(tag).named(title))
    }
}

class HelpActions(
    val openGuide: () -> Unit = {},
    /** G5: opens the Guide's panel on the song (it took over the « Prochaine étape » card). */
    val showSteps: () -> Unit = {},
    /** « Mon premier morceau » (the old Missions, now the Guide's first cards; null: not offered). */
    val missions: (() -> Unit)? = null,
    /** Testers (lot « tuto 5 »): « J'apprends », the tutorial step by step, from any project (null: not offered). */
    val tuto: (() -> Unit)? = null,
    /** « Reprendre le tuto » of this project (null: none to resume). */
    val resumeTuto: (() -> Unit)? = null,
)

/** How to go on with a song on another device; it names the button of « Partager » as the button reads. */
internal fun otherDeviceHelp(): String =
    tr("Reprendre ton morceau sur un autre appareil : « Partager » › « Sauvegarder le morceau en .zip » (un .zip avec tous ses sons), puis, sur l'autre appareil, Mes projets › « Importer un morceau (.zip) ».")

/** Outils › Aide, the first page of Outils: the guide, the song's steps, and every word explained. */
@Composable
fun HelpPage(actions: HelpActions) {
    com.pocketstudio.ui.ReadingWidth {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("help_page"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeonCard {
                SectionLabel(tr("Aide"))
                actions.resumeTuto?.let { resume ->
                    androidx.compose.material3.Button(onClick = resume, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("help_tuto_resume")) {
                        Text(tr("Reprendre le tuto"))
                    }
                }
                actions.tuto?.let { open ->
                    OutlinedButton(onClick = open, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("help_tuto")) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(tr("J'apprends"), style = MaterialTheme.typography.titleSmall)
                            Text(tr("Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                        }
                    }
                }
                actions.missions?.let { start ->
                    androidx.compose.material3.Button(onClick = start, modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 48.dp).testTag("help_missions")) {
                        Text(tr("Mon premier morceau, avec le Guide"))
                    }
                }
                OutlinedButton(onClick = actions.openGuide, modifier = Modifier.fillMaxWidth().testTag("help_guide")) { Text(tr("Revoir la visite rapide")) }
                OutlinedButton(onClick = actions.showSteps, modifier = Modifier.fillMaxWidth().testTag("help_steps")) { Text(tr("Ouvrir le Guide de mon morceau")) }
                GlossaryButton("help_glossary")
                Text(tr("Le « ? » au bout du bandeau sous la barre du haut étiquette l'écran : un toucher pour voir, un autre pour cacher."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Text(tr("Partout dans l'appli, le petit « ? » à côté d'un mot l'explique aussi."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                // Audit ultra round 3 (n° 13, seat F d 58): going on with a song on another device was said nowhere.
                Text(otherDeviceHelp(),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("help_other_device"))
            }
            com.pocketstudio.app.retours.RetoursHelpCard()
            NeonCard {
                SectionLabel(tr("Lexique"))
                Glossary.ALL.forEach { h ->
                    Column {
                        Text(h.term, style = MaterialTheme.typography.titleSmall, color = Neon.Cyan)
                        Text(h.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
