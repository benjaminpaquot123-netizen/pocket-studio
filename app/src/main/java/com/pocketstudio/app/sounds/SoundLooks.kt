package com.pocketstudio.app.sounds

import com.pocketstudio.model.i18n.tr

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Texture
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SynthPatch
import kotlin.math.roundToInt

/** The icon and colour of a family of sounds: the same family looks the same on every screen. */
data class SoundLook(val icon: ImageVector, val color: Color)

object SoundLooks {
    private val BASS = Color(0xFFFF8A65)
    private val LEAD = Color(0xFFFFCA28)
    private val PAD = Color(0xFFBA68C8)
    private val PLUCK = Color(0xFF4DB6AC)
    private val KEYS = Color(0xFF4FC3F7)
    private val FX = Color(0xFFF06292)
    private val DRUMS = Color(0xFF81C784)
    private val KICK = Color(0xFFFF8A65)
    private val SNARE = Color(0xFFFFD54F)
    private val CLAP = Color(0xFFF48FB1)
    private val HAT = Color(0xFF81D4FA)
    private val OPEN_HAT = Color(0xFF4DD0E1)
    private val PERC = Color(0xFFCE93D8)
    private val TOM = Color(0xFFA5D6A7)
    private val VOICE = Color(0xFF9575CD)
    private val WIND = Color(0xFF90A4AE)

    /** By the family's name as the app shows it (synth library, Plaits, General MIDI, packs). */
    fun of(family: String): SoundLook = when (family.lowercase().trim()) {
        "basses", "basse", "bass" -> SoundLook(Icons.Filled.Waves, BASS)
        "basses 808", "808" -> SoundLook(Icons.Filled.Speaker, BASS)
        "leads", "lead", "synthé lead" -> SoundLook(Icons.Filled.Bolt, LEAD)
        "stabs et hoovers", "stab" -> SoundLook(Icons.Filled.FlashOn, LEAD)
        "nappes", "pad", "synthé nappe" -> SoundLook(Icons.Filled.Cloud, PAD)
        "pluck", "plucks" -> SoundLook(Icons.Filled.Grain, PLUCK)
        "claviers", "keys", "pianos", "orgues" -> SoundLook(Icons.Filled.Piano, KEYS)
        "percussions mélodiques", "mallet" -> SoundLook(Icons.Filled.Notifications, KEYS)
        "effets", "fx", "effets synthé" -> SoundLook(Icons.Filled.AutoAwesome, FX)
        "voix", "vocal" -> SoundLook(Icons.Filled.RecordVoiceOver, VOICE)
        "boucles", "loop" -> SoundLook(Icons.Filled.Loop, PLUCK)
        "bruitages", "foley" -> SoundLook(Icons.Filled.Vibration, FX)
        "cymbales", "ride" -> SoundLook(Icons.Filled.BlurOn, OPEN_HAT)
        // Each drum family in its pad's colour (Rythme tab), so they tell apart at a glance.
        "batterie", "kits", "kits de batterie" -> SoundLook(Icons.Filled.Adjust, DRUMS)
        "kicks", "kick" -> SoundLook(Icons.Filled.Adjust, KICK)
        "caisses claires", "snare" -> SoundLook(Icons.Filled.TripOrigin, SNARE)
        "claps", "clap" -> SoundLook(Icons.Filled.FrontHand, CLAP)
        "charleys fermés", "hat" -> SoundLook(Icons.Filled.BlurOn, HAT)
        "charleys ouverts", "open_hat" -> SoundLook(Icons.Filled.BlurOn, OPEN_HAT)
        "percussions", "perc" -> SoundLook(Icons.Filled.Album, PERC)
        "toms", "tom" -> SoundLook(Icons.Filled.Album, TOM)
        "analogiques" -> SoundLook(Icons.Filled.Tune, BASS)
        "fm" -> SoundLook(Icons.Filled.Hub, KEYS)
        "textures" -> SoundLook(Icons.Filled.Texture, PAD)
        "physiques" -> SoundLook(Icons.Filled.Vibration, PLUCK)
        "guitares", "cordes solo", "ensembles" -> SoundLook(Icons.Filled.LibraryMusic, PLUCK)
        "cuivres", "anches", "flûtes" -> SoundLook(Icons.Filled.Air, WIND)
        "ethnique" -> SoundLook(Icons.Filled.Public, VOICE)
        "favoris" -> SoundLook(Icons.Filled.Star, LEAD)
        "sample", "échantillon" -> SoundLook(Icons.Filled.GraphicEq, BASS)
        "classiques" -> SoundLook(Icons.Filled.Waves, LEAD)
        "sales" -> SoundLook(Icons.Filled.Bolt, FX)
        "doux" -> SoundLook(Icons.Filled.Cloud, PAD)
        else -> SoundLook(Icons.Filled.MusicNote, KEYS)
    }

    /** V2-180 (lot P-06): the wave the synth's « Onde » button lights for a sound between two waves, the closest of its three. */
    private fun buttonWave(patch: SynthPatch): com.pocketstudio.ui.WaveShape =
        com.pocketstudio.ui.WaveShape.ofSynth(listOf(0f, 0.5f, 1f).minBy { kotlin.math.abs(it - patch.get(SynthPatch.OSC1_WAVE)) })

    /** The wave a sound is drawn with (a synth's first oscillator, the 303's), null: no wave to draw. */
    fun waveOf(sound: Any?): com.pocketstudio.ui.WaveShape? = when (sound) {
        is SynthPatch -> buttonWave(sound)
        is AcidSound -> com.pocketstudio.ui.WaveShape.ofAcid(sound.waveform)
        else -> null
    }

    /**
     * A wave's word (decision of 2026-11-04): in the Mode simple ([plain], its words on) how it sounds,
     * « Brillant » (saw), « Creux » (square), « Doux » (triangle); in the Pro the wave's own name.
     */
    fun waveWord(shape: com.pocketstudio.ui.WaveShape, plain: Boolean = com.pocketstudio.model.i18n.I18n.everyday): String = when (shape) {
        com.pocketstudio.ui.WaveShape.Saw -> if (plain) tr("Brillant") else tr("Scie")
        com.pocketstudio.ui.WaveShape.Square -> if (plain) tr("Creux") else tr("Carré")
        com.pocketstudio.ui.WaveShape.Triangle -> if (plain) tr("Doux") else tr("Triangle")
    }

    /** A few words on a synth patch: its wave (an ear word in the Mode simple), its unison, how it sounds over time. */
    fun describe(patch: SynthPatch): String {
        val parts = mutableListOf(waveWord(buttonWave(patch)))
        val voices = 1 + (patch.get(SynthPatch.UNISON) * 6).roundToInt()
        if (voices > 1) parts += com.pocketstudio.app.ui.voicesLabel(voices)
        parts += when {
            patch.get(SynthPatch.A_ATTACK) > 0.35f -> tr("monte doucement")
            patch.get(SynthPatch.A_SUSTAIN) < 0.2f -> tr("court")
            else -> tr("tenu")
        }
        return parts.joinToString(" · ")
    }

    /**
     * The Mode simple's two words on a synth patch (Remix testers: « Scie · 5 voix · te… »): how it
     * sounds (bright, hollow, soft), then thick when several voices play it, else how it lasts.
     */
    fun describePlain(patch: SynthPatch): String {
        val colour = waveWord(buttonWave(patch), plain = true)
        val second = when {
            patch.get(SynthPatch.UNISON) * 6 >= 0.5f -> tr("épais")
            patch.get(SynthPatch.A_ATTACK) > 0.35f -> tr("monte doucement")
            patch.get(SynthPatch.A_SUSTAIN) < 0.2f -> tr("court")
            else -> tr("tenu")
        }
        return "$colour · $second"
    }

    /**
     * The line under a Plaits sound: what its model does (its hint), not the model's name, which only repeated the sound's
     * name (DIALOG-116, Arabic « باص تناظري تناظري »; the key « Analogique » stays the Plaits panel's).
     */
    fun describe(patch: PlaitsPatch): String =
        com.pocketstudio.model.SoundLibrary.PLAITS.firstOrNull { it.sound == patch }?.name?.let { describe(tr(it), patch) } ?: hint(patch)

    private fun hint(patch: PlaitsPatch) = PLAITS_HINTS.getOrNull(patch.model).orEmpty()

    /**
     * The line under a named Plaits sound: its hint, less the name's words it starts with (« طبل كبير تناظري » under
     * « طبل كبير » says « تناظري »), or ends with when one word is left (« Analog kick » under « Kick » says « Analog »).
     */
    fun describe(name: String, patch: PlaitsPatch): String {
        val said = words(name).map(::bare).toSet()
        var line = words(hint(patch))
        line = line.dropWhile { bare(it) in said }
        val trimmed = line.dropLastWhile { bare(it) in said }
        if (trimmed.size == 1) line = trimmed
        return line.joinToString(" ").replaceFirstChar { it.uppercase() }.ifBlank { hint(patch) }
    }

    private fun words(text: String) = text.split(' ').filter { it.isNotBlank() }

    private fun bare(word: String) = word.trimEnd(',', '،').lowercase()

    fun describe(sound: AcidSound): String =
        waveWord(com.pocketstudio.ui.WaveShape.ofAcid(sound.waveform)) + if (sound.drive > 0.6f) " · " + tr("saturé") else if (sound.resonance > 0.75f) " · " + tr("piquant") else ""

    /** One line about each of Plaits' 24 models, in PlaitsPatch.MODELS order. */
    val PLAITS_HINTS: List<String> get() = listOf(
        tr("Deux oscillateurs et un filtre"), tr("Rond ou mordant, façon Casio CZ"), tr("Les sons du DX7, série 1"),
        tr("Les sons du DX7, série 2"), tr("Les sons du DX7, série 3"), tr("Une onde qui se promène"),
        tr("Cordes des années 70"), tr("Les jeux vidéo 8 bits"), tr("Le synthé classique"), tr("Doux à très saturé"),
        tr("Cloches et métal"), tr("Des voyelles qui chantent"), tr("Orgue et harmoniques"), tr("Sons numériques des années 80"),
        tr("Un accord entier par touche"), tr("Un robot qui parle"), tr("Un essaim de scies, très large"),
        tr("Souffle et vent filtrés"), tr("Poussière et crépitements"), tr("Guitare, harpe, cordes pincées"),
        tr("Marimba, cloches, bois"), tr("Kick analogique"), tr("Caisse claire analogique"), tr("Charley analogique"),
    )
}
