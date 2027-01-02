package com.pocketstudio.app.instruments

import com.pocketstudio.model.i18n.tr

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import com.pocketstudio.app.learn.spot
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.SoundTile
import com.pocketstudio.ui.TileGrid
import com.pocketstudio.ui.FoldSection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Lot C18T-62: the models that shape their own decay (the six-operator FM, the strings, the drums): the module never
 * reads [OWN_DECAY_KNOBS] for them. « Voix parlée » is not one: it reads them unless a word is being said.
 */
private val OWN_DECAY_MODELS = setOf(2, 3, 4, 7, 19, 20, 21, 22, 23)

/** « Déclin » and « Couleur » ([PlaitsPatch.PARAMS], counted from 1). */
private val OWN_DECAY_KNOBS = 4..5

/** Plaits: pick one of 24 models by family, then shape it with the module's knobs. */
@Composable
internal fun PlaitsPanel(ui: InstrumentUi) {
    val p = ui.plaits
    Text(
        tr("24 modèles de synthèse du module Plaits (Mutable Instruments) : du son analogique à la FM façon DX7, des cordes aux percussions."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
    )
    PlaitsPatch.FAMILIES.forEach { (family, models) ->
        val look = SoundLooks.of(family)
        // Tour 9, series 3, N8: a melody's sound showed drum buttons up front; the drums start folded (open on a drum sound).
        val drums = family == "Batterie" && p.model !in models
        FoldSection(tr(family), color = look.color, foldKey = "Plaits : $family", spacing = 8.dp, subtle = true, startFolded = drums) {
            TileGrid(models.size) { k, m ->
                val model = models[k]
                SoundTile(
                    title = tr(PlaitsPatch.MODELS[model]), icon = look.icon, accent = look.color, selected = p.model == model,
                    onClick = { ui.setPlaitsModel(model) }, subtitle = SoundLooks.PLAITS_HINTS.getOrNull(model),
                    modifier = m.testTag("plaits_model_$model"),
                )
            }
        }
    }
    val values = p.engineValues()
    PlaitsPatch.PARAMS.indices.forEach { i ->
        val param = i + 1
        val on = param !in OWN_DECAY_KNOBS || p.model !in OWN_DECAY_MODELS
        if (!on && param == OWN_DECAY_KNOBS.first) {
            Text(
                tr("Ce modèle a son propre déclin : « Déclin » et « Couleur » n'y changent rien."),
                Modifier.testTag("plaits_own_decay"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
        // « Analogique + filtre »: its filter's knobs named as the synth's (« Coupure », « Résonance »).
        val label = PlaitsPatch.labelOf(p.model, param)
        // The synth knob this one stands for, when a tutorial's step names it (techno Pro: the « Lead filtré »'s filter).
        val asked = PlaitsPatch.synthParamOf(p.model, param)?.takeIf { it in com.pocketstudio.app.tuto.TutoHints.knobs }
        val body = @Composable {
            // A long press on the name: « Automatiser » (phase 37).
            val automate = ui.automatePlaits?.takeIf { on && param in com.pocketstudio.model.AutoTarget.PLAITS_PARAMS }
            com.pocketstudio.app.synth.AutomatableKnob(automate?.let { a -> { a(param) } }, "plaits_knob_$param", Modifier.fillMaxWidth()) {
                val off = Neon.TextSecondary.copy(alpha = 0.5f)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = if (on) Color.Unspecified else off)
                    Text("${(values[param] * 100).roundToInt()}", style = MonoStyle, color = if (on) Neon.Cyan else off)
                }
            }
            ProSlider(value = values[param], onValueChange = { ui.setPlaitsParam(param, it) }, label = tr(label), valueText = "${(values[param] * 100).roundToInt()}", modifier = Modifier.testTag("plaits_param_$param"), enabled = on)
        }
        if (asked != null) {
            // Dashed and found by the step's ring and « Montre-moi », as the synth's own knob would be.
            // Tour 9, T22: the step's other knobs (« Résonance », drawn over « Coupure ») kept in sight with this one.
            val others = com.pocketstudio.app.tuto.TutoHints.knobs.filter { it != asked }.map { "synth_knob_$it" }
            Column(Modifier.fillMaxWidth().spot("synth_knob_$asked", revealFrom = others).then(com.pocketstudio.app.tuto.tutoDashed()).padding(6.dp).testTag("tuto_knob_$asked")) { body() }
        } else body()
    }
}
