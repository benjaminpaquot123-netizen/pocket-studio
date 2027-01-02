package com.pocketstudio.app.instruments

import com.pocketstudio.ui.pressScale
import com.pocketstudio.model.i18n.tr

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.RootNote
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.WithHelp
import java.util.Locale
import kotlin.math.roundToInt

/** The room beside the names of « Bibliothèque » and « Un fichier ». */
private val SOURCE_PADDING = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

/** The glide time of each track's sound (« track|file »), to give it back when « Glisse (808) » comes on again. */
@Composable
internal fun rememberGlides(): MutableMap<String, Float> {
    val context = LocalContext.current.applicationContext
    return remember(context) { Glides(context) }
}

/** On the phone, by project (N-1-75-1): there after the app was closed, and never given to another project. */
private class Glides(private val context: Context) : AbstractMutableMap<String, Float>() {
    private val prefs = context.getSharedPreferences("glides", Context.MODE_PRIVATE)
    private fun own(key: String) = "${CurrentProject.get(context)}|$key"

    override fun get(key: String): Float? = own(key).let { if (prefs.contains(it)) prefs.getFloat(it, 0f) else null }
    override fun containsKey(key: String) = prefs.contains(own(key))
    override fun put(key: String, value: Float): Float? = get(key).also { prefs.edit().putFloat(own(key), value).apply() }

    /** This project's, a copy: the panel only reads and puts one at a time. */
    override val entries: MutableSet<MutableMap.MutableEntry<String, Float>>
        get() = own("").let { mine -> prefs.all.filterKeys { it.startsWith(mine) }.map { (k, v) -> k.removePrefix(mine) to v as Float }.toMap(HashMap()).entries }
}

/**
 * The track plays a sound across the keys: which sound, its note, glide, loop and envelope. [glides]: the times set
 * (C18T-75, C18-rythme-229: switched off to compare, the glide came back at its first value).
 */
@Composable
internal fun SampledPanel(ui: InstrumentUi, glides: MutableMap<String, Float> = rememberGlides(), trackKey: String = "") {
    val s = ui.sampled
    val glideKey = "$trackKey|${s.file}"
    val chipColors = pillColors()
    // The pads' page has another name in each mode (C18T-91A, C18-rythme-291).
    val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
    WithHelp(Glossary.SAMPLED) {
        Text(
            if (s.file == null) tr("N'importe quel son, même une seconde de ta voix : chaque touche le rejoue plus grave ou plus aigu.") + " " +
                if (simple) tr("Prends-le dans la bibliothèque, dans un fichier, ou d'un pad avec « Jouer ce sample au clavier » dans Rythme.")
                else tr("Prends-le dans la bibliothèque, dans un fichier, ou d'un pad avec « Jouer ce sample au clavier » dans Batterie.")
            else tr("« %s » sur tout le clavier.", s.shownName),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
    val library = tr("  Bibliothèque")
    val file = tr("  Un fichier")
    val choose = @Composable { modifier: Modifier ->
        Button(onClick = ui.chooseSample, contentPadding = SOURCE_PADDING, modifier = modifier.pressScale().testTag("sampled_choose")) {
            Icon(Icons.Filled.LibraryMusic, contentDescription = null)
            Text(library)
        }
    }
    val import = @Composable { modifier: Modifier ->
        OutlinedButton(onClick = ui.importSample, contentPadding = SOURCE_PADDING, modifier = modifier.testTag("sampled_import")) {
            Icon(Icons.Filled.FolderOpen, contentDescription = null)
            Text(file)
        }
    }
    // C18-langues-02: « Bibliothè » and « Un fichi » were cut: one under the other when a name does not fit in half the width.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.labelLarge
        val density = LocalDensity.current
        val fits = remember(maxWidth, library, file, style, density) {
            val room = with(density) { ((maxWidth - 8.dp) / 2 - 24.dp - 24.dp).toPx() }
            listOf(library, file).all { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width <= room }
        }
        if (fits) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { choose(Modifier.weight(1f)); import(Modifier.weight(1f)) }
        else Column { choose(Modifier.fillMaxWidth()); import(Modifier.fillMaxWidth()) }
    }
    ui.sampledMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber) }
    if (s.file == null) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Note d'origine"), style = MaterialTheme.typography.bodyMedium)
        HelpDot(Glossary.ROOT_NOTE)
        Box(Modifier.weight(1f))
        IconButton(onClick = { ui.editSampled(null) { it.copy(root = (it.root - 1f).coerceAtLeast(0f), fittedFrom = null) } }, modifier = Modifier.testTag("root_down")) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Un demi-ton plus bas"))
        }
        Text(RootNote.name(s.root, com.pocketstudio.app.settings.englishNotes()), style = MonoStyle, color = Neon.Cyan, modifier = Modifier.testTag("root_note"))
        IconButton(onClick = { ui.editSampled(null) { it.copy(root = (it.root + 1f).coerceAtMost(127f), fittedFrom = null) } }, modifier = Modifier.testTag("root_up")) {
            Icon(Icons.Filled.Add, contentDescription = tr("Un demi-ton plus haut"))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        FilterChip(
            selected = s.glide > 0f,
            onClick = {
                if (s.glide > 0f) glides[glideKey] = s.glide
                val back = glides[glideKey] ?: SampledPatch.SLIDE
                ui.editSampled(null) { it.copy(glide = if (it.glide > 0f) 0f else back) }
            },
            label = { Text(tr("Glisse (808)")) }, colors = chipColors, modifier = Modifier.testTag("sampled_glide"),
        )
        HelpDot(Glossary.GLIDE)
        FilterChip(
            selected = s.loop,
            onClick = { ui.editSampled(null) { it.copy(loop = !it.loop) } },
            label = { Text(tr("En boucle")) }, colors = chipColors, modifier = Modifier.testTag("sampled_loop"),
        )
    }
    Text(
        if (s.glide > 0f) tr("Une seule note à la fois : tiens une touche et appuie sur une autre, la note glisse.")
        else tr("Plusieurs notes à la fois : les accords marchent."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
    )
    if (s.glide > 0f) {
        Seconds(tr("Temps de glisse"), s.glide, 0.01f..0.5f, "sampled_glide_time") { v ->
            glides[glideKey] = v  // here too: « Annuler » may be what switches it off
            ui.editSampled("glide") { it.copy(glide = v) }
        }
    }
    Seconds(tr("Attaque"), s.attack, 0f..1f, "sampled_attack") { v -> ui.editSampled("attack") { it.copy(attack = v) } }
    Seconds(tr("Relâchement"), s.release, 0f..2f, "sampled_release") { v -> ui.editSampled("release") { it.copy(release = v) } }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Volume"), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(com.pocketstudio.model.i18n.percent((s.gain * 100).roundToInt()), style = MonoStyle, color = Neon.Cyan)
    }
    ProSlider(value = s.gain / 2f, onValueChange = { v -> ui.editSampled("gain") { it.copy(gain = v * 2f) } }, label = tr("Volume"), valueText = com.pocketstudio.model.i18n.percent((s.gain * 100).roundToInt()), modifier = Modifier.testTag("sampled_gain"))
}

@Composable
private fun Seconds(label: String, value: Float, range: ClosedFloatingPointRange<Float>, tag: String, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(tr("%.2f s", value), style = MonoStyle, color = Neon.Cyan)
    }
    ProSlider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range, label = label, valueText = tr("%.2f s", value), modifier = Modifier.testTag(tag))
}
