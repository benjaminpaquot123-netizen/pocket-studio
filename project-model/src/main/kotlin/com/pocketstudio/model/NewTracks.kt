package com.pocketstudio.model

/**
 * What a new instrument track is for, chosen under "+ Piste": each kind gets its name (saved in
 * French, translated at display) and a sound suited to it, the style's own when the project's
 * style is known, as the assistant's parts get theirs.
 */
enum class TrackKind(val id: String, val trackName: String, val title: String, val description: String, val family: String) {
    Melody("melody", "Mélodie", "Mélodie (lead)", "Un son aigu pour une petite mélodie", "Leads"),
    Chords("chords", "Accords", "Accords (nappe)", "Des accords tenus pour l'ambiance", "Nappes"),
    Bass("bass", "Basse", "Basse", "Les notes graves sous la batterie", "Basses"),
    /** Phase 38: the studio 808 on a track of its own, gliding between held notes, nothing to download. */
    Bass808("808", "808", "Basse 808", "La basse du trap qui glisse d'une note à l'autre", "Basses"),
    Arp("arp", "Arpège", "Arpège", "Tiens un accord : ses notes une à une", "Pluck"),
    Pluck("pluck", "Pluck", "Pluck / percussif", "Un son court qui claque", "Pluck"),
}

object NewTracks {
    /** A melody written when the style plays an arpeggio rather than a riff: up from the octave, back to the root. */
    const val FALLBACK_RIFF = "O..5..3.5..3..R."

    /** The 808 track's slide between held notes, in seconds (the pads' default). */
    const val GLIDE_808 = 0.08f

    /** The style a project without one borrows its melody's shape from. */
    private const val FALLBACK_STYLE = "pop"

    /** The assistant's part a kind stands for, for its sound and its notes. */
    private fun part(kind: TrackKind) = when (kind) {
        TrackKind.Bass, TrackKind.Bass808 -> StarterWizard.Part.Bass
        TrackKind.Chords -> StarterWizard.Part.Pad
        else -> StarterWizard.Part.Lead
    }

    /** The synth sounds of a library family, as the assistant's parts take them. */
    private fun family(category: String) =
        SoundLibrary.SYNTH.filter { it.category == category }.map { StarterWizard.PartSound(it.name, synth = it.sound) }

    /**
     * The sound of a new [kind] track in [style] (null: none known): the sound the assistant gives
     * that part in the style, else the first of its family. Only sounds that need no file (synth
     * or Plaits): a pack sound would have to be copied into the project first.
     */
    fun sound(kind: TrackKind, style: StarterWizard.Style?): StarterWizard.PartSound {
        val styleSounds = style?.let { StarterWizard.soundsFor(part(kind), it) }.orEmpty().filter { it.sampled == null }
        return when (kind) {
            TrackKind.Arp -> styleSounds.firstOrNull()?.takeIf { style?.melody?.leadPattern?.isBlank() == true }
                ?: family("Pluck").firstOrNull()
            TrackKind.Pluck -> styleSounds.firstOrNull()?.takeIf { s -> SoundLibrary.SYNTH.any { it.name == s.name && it.category == "Pluck" } }
                ?: family("Pluck").firstOrNull()
            TrackKind.Melody -> styleSounds.firstOrNull() ?: family("Leads").firstOrNull()
            TrackKind.Chords -> styleSounds.firstOrNull() ?: family("Nappes").firstOrNull()
            TrackKind.Bass -> styleSounds.firstOrNull() ?: family("Basses").firstOrNull()
            // The 808 plays the engine's own voice; its synth sound is a sub, should the track go back to the synth.
            TrackKind.Bass808 -> family("Basses").firstOrNull { it.name == "Basse sub" }
        } ?: StarterWizard.PartSound("Synthé")
    }

    /**
     * Four bars of melody in [project]'s key (its scale, else [style]'s usual key), on the
     * assistant's chords for that feeling: the style's riff, or [FALLBACK_RIFF] when the style
     * arpeggiates, in the song's own bars ([inBarsOf]). Returns the notes and the key they are in.
     *
     * V1-192: never the line a track already plays, nor one of [written] (asked for before): the
     * other styles' riffs come in turn, in the same key.
     */
    fun melody(project: Project, style: StarterWizard.Style?, written: List<NoteClip> = emptyList()): Pair<NoteClip, Harmony> {
        val s = style ?: StarterWizard.style(FALLBACK_STYLE) ?: StarterWizard.STYLES.first()
        val mood = when (project.harmony.scale) {
            Scale.Major -> StarterWizard.Mood.Happy
            Scale.Minor -> StarterWizard.Mood.Dark
            Scale.Dorian -> StarterWizard.Mood.Future
            else -> s.melody.mood
        }
        val harmony = if (project.harmony.scale != Scale.Off) project.harmony else StarterWizard.harmonyOf(s, mood).copy(lock = false)
        val riffStyle = if (s.melody.leadPattern.isBlank()) s.copy(melody = s.melody.copy(leadPattern = FALLBACK_RIFF)) else s
        val lines = (sequenceOf(riffStyle) + otherRiffs(riffStyle)).map { inBarsOf(StarterWizard.startingNotes(StarterWizard.Part.Lead, it, mood, harmony), project.stepsPerBar) }
        val played = project.instrumentTracks.map { lineOf(it.notes) }.toSet()
        val asked = written.map(::lineOf).toSet()
        val line = lines.firstOrNull { lineOf(it).let { l -> l !in played && l !in asked } }
            ?: lines.firstOrNull { lineOf(it) !in played && lineOf(it) != written.lastOrNull()?.let(::lineOf) }
            ?: lines.first()
        return line to harmony
    }

    /** What makes two melodies the same: when each note starts, and its pitch. */
    private fun lineOf(clip: NoteClip): List<Pair<Int, Int>> = clip.notes.map { it.start to it.pitch }.sortedWith(compareBy({ it.first }, { it.second }))

    /** [style] with the riff of each other style instead of its own; no slide ('/') where its sound does not glide. */
    private fun otherRiffs(style: StarterWizard.Style): Sequence<StarterWizard.Style> =
        StarterWizard.STYLES.asSequence().map { it.melody }
            .filter { it.leadPattern.isNotBlank() && it.leadKind != StarterWizard.LeadKind.Arp && it.leadPattern != style.melody.leadPattern }
            .filter { style.melody.leadGlide || '/' !in it.leadPattern + it.leadAnswer }
            .distinctBy { it.leadPattern }
            .map { m -> style.copy(melody = style.melody.copy(leadPattern = m.leadPattern, leadAnswer = m.leadAnswer, leadKind = m.leadKind, leadOnKey = m.leadOnKey)) }

    /** The assistant writes in 4/4: as many bars of [bar] steps, each one starting as its own (a shorter bar loses its end). */
    private fun inBarsOf(clip: NoteClip, bar: Int): NoteClip {
        val four = 16 * NoteClip.TICKS_PER_STEP
        val ticks = bar * NoteClip.TICKS_PER_STEP
        if (ticks == four) return clip
        val bars = (clip.steps / 16).coerceIn(1, NoteClip.MAX_STEPS / bar)
        fun at(tick: Int) = tick / four * ticks + minOf(tick % four, ticks)
        val notes = clip.notes.filter { it.start % four < ticks && it.start / four < bars }.map { n ->
            val start = at(n.start)
            n.copy(start = start, length = (minOf(at(n.start + n.length), bars * ticks) - start).coerceAtLeast(1), played = null)
        }
        return clip.copy(steps = bars * bar, notes = notes)
    }

    /**
     * [project] with a new [kind] track (null when all eight exist; the first one's place, id 0, when it was deleted and no other is left): its name, its sound, an
     * arpeggiator for [TrackKind.Arp]; with [write], four bars of melody ([melody]) in the scene
     * shown, none of [written]; the project's scale is never changed.
     */
    fun add(project: Project, kind: TrackKind, style: StarterWizard.Style?, write: Boolean = false, written: List<NoteClip> = emptyList()): Project? {
        val sound = sound(kind, style)
        val added = project.addTrackOrFirst(kind.trackName) ?: return null
        val track = added.tracks.firstOrNull { t -> project.tracks.none { it.id == t.id } } ?: added.track(0)
        val line = if (write) melody(project, style, written) else null
        var notes = line?.first ?: track.notes
        if (kind == TrackKind.Arp) notes = notes.copy(performance = notes.performance.copy(arp = ArpMode.UpDown, arpRate = style?.melody?.arpRate ?: NoteClip.TICKS_PER_STEP))
        // The style's line slides where it says '/' (its bass, the riff a Melody track writes).
        val glides = (kind == TrackKind.Bass && style?.melody?.bassGlide == true) ||
            (kind == TrackKind.Melody && write && style?.melody?.leadGlide == true)
        val made = track.copy(
            notes = notes,
            synth = if (glides) sound.synth.with(SynthPatch.GLIDE, StarterWizard.BASS_GLIDE) else sound.synth,
            engine = if (kind == TrackKind.Bass808) InstrumentTrack.ENGINE_808 else if (sound.plaits != null) 1 else 0,
            plaits = sound.plaits ?: track.plaits,
            // The 808 glides from the start: a key pressed while another is held slides to it.
            voice808 = if (kind == TrackKind.Bass808) PadVoice(PadVoice.BASS_808).with(PadVoice.GLIDE, GLIDE_808) else track.voice808,
        ).sanitized()
        // At the level the assistant gives that part (its sound already calibrated): the bass up
        // front, a held pad behind; not louder than the song it joins.
        val held = kind == TrackKind.Chords && (style == null || WizardMix.holds(style, sound))
        // The song's scale stays as it is (DIALOG-101): a song without one keeps none, its melody
        // written in the style's usual key, the one its other parts were made in.
        return WizardMix.withPartLevel(added.withTrack(made), made.id, part(kind), held)
    }
}
