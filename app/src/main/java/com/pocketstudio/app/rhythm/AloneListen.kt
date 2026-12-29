package com.pocketstudio.app.rhythm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon

/**
 * « Écouter seul » (bug report, APK 224): what is heard alone, looped. [pads]: drum pads heard alone
 * inside the kit (the rest of the kit and every other track silent); [channels]: track strips heard
 * alone (a whole track, the drums as a whole on strip 0). [parts]: their song keys ([SongPart.plays]),
 * to find a part where they play.
 */
data class AloneTarget(val pads: Set<Int> = emptySet(), val channels: Set<Int> = emptySet(), val parts: Set<String> = emptySet()) {
    val isEmpty: Boolean get() = pads.isEmpty() && channels.isEmpty()

    /**
     * The scene looped: the one shown when the sound plays there, else the first one where it plays
     * (the shown one when it plays nowhere yet). A track plays where it has notes (lot C18T-62: a part
     * where it is silent looped nothing), first of all where the song has it play.
     */
    fun sceneIn(p: Project): Int {
        val scenes = p.allScenes
        fun plays(scene: Int): Boolean {
            val s = scenes.getOrNull(scene) ?: return false
            if (pads.isNotEmpty()) return pads.any { lane -> s.drums.lanes.getOrNull(lane)?.hits?.keys?.any { it < s.drums.steps } == true }
            if (p.song.isEmpty() || parts.isEmpty()) return true
            return p.song.any { part -> parts.any { k -> part.plays(k) && part.sceneFor(k) == scene } }
        }
        val order = listOf(p.scene) + scenes.indices
        if (pads.isEmpty() && parts.isNotEmpty()) {
            val written = order.filter { i -> scenes.getOrNull(i)?.let { s -> parts.any { hasNotes(p, i, s, it) } } == true }
            (written.firstOrNull(::plays) ?: written.firstOrNull())?.let { return it }
        }
        return order.firstOrNull(::plays) ?: p.scene
    }

    /** Every track heard alone was deleted from [p] (C18-rythme-125): nothing is left to hear. */
    internal fun goneFrom(p: Project): Boolean = pads.isEmpty() && parts.isNotEmpty() && parts.all { key ->
        when {
            key == "inst:0" -> p.firstTrackDeleted
            key.startsWith("inst:") -> p.tracks.none { "inst:${it.id}" == key }
            key.startsWith("audio:") -> p.audioTracks.none { "audio:${it.id}" == key }
            else -> false
        }
    }

    /** Whether the track of song key [key] has something to play in [s], scene [scene] of [p] (C18-rythme-126: a take, in the parts it belongs to). */
    private fun hasNotes(p: Project, scene: Int, s: Scene, key: String): Boolean = when {
        key == SongPart.DRUMS -> s.drums.lanes.any { lane -> lane.hits.keys.any { it < s.drums.steps } }
        key == SongPart.ACID -> s.acid.steps.take(s.acid.length).any { it.gate }
        key.startsWith("inst:") -> {
            val id = key.removePrefix("inst:").toIntOrNull()
            (if (id == 0) s.synthNotes else s.trackNotes[id])?.notes?.isNotEmpty() == true
        }
        else -> p.audioTracks.firstOrNull { SongPart.audio(it.id) == key }?.clip?.belongsTo(scene) != false
    }

    companion object {
        /** A track of the Guide ([GuideTrack.key]: "pad:0", "drums", "inst:3"…). */
        fun ofKey(key: String): AloneTarget {
            if (key.startsWith("pad:")) {
                val lane = key.removePrefix("pad:").toIntOrNull()?.takeIf { it in 0 until Mixer.PADS } ?: return AloneTarget()
                return AloneTarget(pads = setOf(lane), parts = setOf(SongPart.DRUMS))
            }
            val ch = GuideTrack.channelOf(key)?.takeIf { it != Mixer.MASTER } ?: return AloneTarget()
            return AloneTarget(channels = setOf(ch), parts = setOfNotNull(GuideTrack.partKey(key)))
        }

        /** A track of « Mes pistes » (its song key: "drums", "acid", "inst:3", "audio:1"). */
        fun ofSongKey(key: String): AloneTarget = when {
            key == SongPart.DRUMS -> ofKey(GuideTrack.DRUMS)
            key == SongPart.ACID -> ofKey(GuideTrack.ACID)
            key.startsWith("inst:") -> AloneTarget(channels = setOfNotNull(key.removePrefix("inst:").toIntOrNull()?.let(InstrumentTrack::mixerChannel)), parts = setOf(key))
            key.startsWith("audio:") -> AloneTarget(channels = setOfNotNull(key.removePrefix("audio:").toIntOrNull()?.let(AudioTrack::mixerChannel)), parts = setOf(key))
            else -> AloneTarget()
        }

        /** Every track of role [role] in [p] (the snare's card: the snare and the clap pads). */
        fun ofRole(p: Project, role: String): AloneTarget {
            val tracks = p.guideTracks().filter { it.role == role && it.channel != Mixer.MASTER }
            val pads = tracks.filter { it.key.startsWith("pad:") }
            // Pads and tracks of one role (a trap's 808 pad and its bass track): the tracks win, a pad alone would hide them.
            val chosen = if (pads.size == tracks.size) pads else tracks.filter { !it.key.startsWith("pad:") }
            return chosen.map { ofKey(it.key) }.fold(AloneTarget()) { a, b -> AloneTarget(a.pads + b.pads, a.channels + b.channels, a.parts + b.parts) }
        }
    }
}

/**
 * What is being heard alone, and from where it was asked ([from]: "card:<id>" for a Guide card, else "").
 * [resume]: the music was playing when it began, so it goes on (the whole mix) when it ends (audit
 * ultra round 2, n° 19, seat B b: « ■ » of a track heard alone stopped everything).
 */
data class AloneListen(val target: AloneTarget, val from: String = "", val resume: Boolean = false)

/** Keeps « Écouter seul » going while this screen shows ([active]); once no screen holds it any more, it stops. */
@Composable
fun HoldAlone(active: Boolean, hold: () -> (() -> Unit)) {
    DisposableEffect(active) {
        val release = if (active) hold() else null
        onDispose { release?.invoke() }
    }
}

/**
 * « ▶ Écouter seul » / « ■ Arrêter »: one touch, the sound alone in a loop; another, everything as it
 * was. [label]: « Écouter seul » or « Écouter seule »; [name]: what is heard, for TalkBack.
 */
@Composable
fun AloneButton(
    on: Boolean, label: String, name: String, tag: String, modifier: Modifier = Modifier, compact: Boolean = false,
    /** Its icon alone (its words for TalkBack): a narrow row keeps its room for the track's name (round 1, n° 41). */
    iconOnly: Boolean = false,
    /** Its words on two lines (« Écouter » over « seule »): a row a little narrow keeps them (review of lot « composants »). */
    twoLines: Boolean = false,
    toggle: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier.heightIn(min = 48.dp).clip(shape)
            .background(if (on) Neon.Cyan else Neon.SurfaceHigh)
            .border(1.dp, if (on) Neon.Cyan else Neon.Outline, shape)
            .clickable(role = Role.Button, onClickLabel = if (on) tr("Arrêter") else label, onClick = toggle)
            .semantics {
                selected = on
                contentDescription = if (on) tr("Arrêter") else tr("Écouter « %s » seul, en boucle", name)
            }
            .padding(horizontal = if (iconOnly) 12.dp else if (compact) 10.dp else 16.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val ink = if (on) Neon.OnAccent else Neon.TextPrimary
        Icon(if (on) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = ink, modifier = Modifier.size(20.dp))
        if (!iconOnly) Text(
            (if (on) tr("Arrêter") else label).let { if (twoLines) it.replaceFirst(' ', '\n') else it },
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = ink, maxLines = if (twoLines) 2 else 1,
        )
    }
}
