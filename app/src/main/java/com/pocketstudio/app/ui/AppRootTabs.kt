package com.pocketstudio.app.ui

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.vector.ImageVector
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first

// The tabs and the tools' pages. Out of AppRoot.kt (lot decoupe-approot).

/** « Apprendre mes pads » ends with its page: left on, every key was learnt and none played. The pads learnt before stay. */
@Composable
internal fun EndPadLearning(onPage: Boolean, midiVm: com.pocketstudio.app.midi.MidiViewModel) {
    LaunchedEffect(onPage) { if (!onPage && midiVm.state.value.learningPads != null) midiVm.learnPads(false) }
}

internal fun synthBackOn(showTimeline: Boolean, guideOpen: Boolean, guideSpot: List<String>?, helpLabels: Boolean): Boolean =
    !showTimeline && !guideOpen && guideSpot == null && !helpLabels

enum class AppTab(val icon: ImageVector) {
    Rythme(Icons.Filled.GridView),
    Acide(Icons.Filled.GraphicEq),
    Synthe(Icons.Filled.Piano),
    Mixeur(Icons.Filled.Equalizer),
    Audio(Icons.Filled.Mic),
    Morceau(Icons.Filled.QueueMusic),
    Outils(Icons.Filled.Tune),
    /** Phase 36: the Live page, a space of its own (out of the creation path). */
    Live(Icons.Filled.Apps),
    /** Phase 36, Mode simple: « Envoyer », the « Fini ? » page (checks, Partager, WAV). */
    Envoyer(Icons.Filled.Share);

    /** The screen's name in the interface's language (the spaces and the Mode simple's tabs have their own: [Space], [SimpleTab]). */
    val label: String get() = when (this) {
        Rythme -> tr("Rythme")
        Acide -> tr("Acid 303")
        Synthe -> tr("Synthé")
        Mixeur -> tr("Mixeur")
        Audio -> tr("Audio")
        Morceau -> tr("Morceau")
        Outils -> tr("Outils")
        Live -> tr("Live")
        Envoyer -> tr("Partager")
    }
}

internal enum class ToolPage {
    // Help first: where a lost beginner looks.
    Aide, Reglages, Recette, Midi, Fond, Latence, Son;

    val label: String get() = when (this) {
        Aide -> tr("Aide")
        Reglages -> tr("Réglages")
        Recette -> tr("Recette")
        Midi -> "MIDI"
        Fond -> tr("Lecture en arrière-plan")
        Latence -> tr("Latence")
        Son -> tr("Son de test")
    }

    companion object {
        /** Outils opens on Aide the first time, then on the page last chosen ([saved]: its name). */
        fun initial(saved: String?): ToolPage = entries.firstOrNull { it.name == saved } ?: Aide

        private const val PREFS = "tools"
        private const val KEY = "page"

        fun load(context: android.content.Context): ToolPage =
            initial(context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).getString(KEY, null))

        fun save(context: android.content.Context, page: ToolPage) =
            context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).edit().putString(KEY, page.name).apply()
    }
}
