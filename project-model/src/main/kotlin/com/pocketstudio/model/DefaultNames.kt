package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr

/**
 * Names the app gives by itself: a project ("Nouveau projet", the starter beat, a style's or a
 * demo's name), a track ("Piste 3", "Basse", "Canal 10"), a pad's sound ("Morceau 4 mesures").
 * They are saved in French and shown in the interface's language, so a project reads the same
 * whatever the language it was made in. Names saved by older versions in English or Dutch
 * ("Track 2", "New project") are recognised too. Any other name was typed by the user (or comes
 * from a file) and is shown as it is, even when it happens to be a word the app translates: an
 * imported "Bass groove.wav" or "Basse live.wav" is never turned into "Basse groove" or "Bass live".
 */
object DefaultNames {
    /**
     * The acid track's name, the same in every language (Benjamin, 2026-10-29: « Acid 303 », not a
     * brand name). It was « Basse acide » before: a name saved then is shown as this one.
     */
    const val ACID = "Acid 303"

    /** The audio track a take's live pads become (lot RESTES-PADLIVE, LP-10): shown in the interface's language. */
    const val PADS_LIVE = "Pads live"

    /** App names renamed since: the old French one → the one shown now. */
    private val RENAMED = mapOf("Basse acide" to ACID)

    /** Whole names. */
    private val EXACT: Set<String> by lazy {
        (
            listOf(
                "Nouveau projet", "Mon premier rythme", "Mon projet", "Mon morceau", "Mon son",
                "Synthé", "Basse", "Nappe", "Lead", "Batterie", ACID, "Remix", "Piste", "Sample",
                "Son importé", "Morceau 1 mesure", "Voix", SimpleMelody.NAME, StarterWizard.RISER_TRACK, StarterWizard.OLD_RISER_TRACK, StarterWizard.SUB_TRACK, StarterWizard.SUB_DROP_TRACK,
                StarterWizard.COUNTER_TRACK, PADS_LIVE,
                // REP-ASSISTANT, T12-25, T17-108: the other tracks the assistant makes.
                StarterWizard.DOUBLE_TRACK, StarterWizard.TEXTURE_TRACK, StarterWizard.LOOP_TRACK,
            ) + TrackKind.entries.map { it.trackName } + StarterWizard.CHORD_TRACK_NAMES + Demos.ALL.map { it.first } + StarterWizard.STYLES.map { it.name } +
                // The ready-to-play live pads and the party sounds put on a pad (Benjamin's list n° 12).
                LiveStarter.PADS.map { it.name } + PartySounds.ALL.map { it.name } +
                // Audit ultra round 2 (n° 17): a track named after the library sound it plays (« Basse sub »).
                SoundLibrary.SYNTH.map { it.name } + SoundLibrary.PLAITS.map { it.name } + MultiInstruments.KNOWN.map { it.name } +
                // Tour 6 lot 7 (T2): a pad named after its built-in voice (« Rumble », « Kick studio »: the tutorial's kit
                // keeps it), shown as the tutorial's step says it (럼블, ランブル).
                PadVoice.NAMES.filter { it.isNotBlank() }
            ).toSet()
    }

    /** Names with a number. */
    // « Audio %d »: an audio track's own name (audit ultra round 2, n° 20: « Audio 1 » in every language).
    private val NUMBERED = listOf("Piste %d", "Canal %d", "Morceau %d mesures", "Audio %d")

    /** Names with a time of day: a microphone take ("Prise 21:14"), a pad recorded at the mic ("Micro 21:14:05"). */
    private val TIMED = listOf("Prise %s", "Micro %s")

    /**
     * The parts of a separated song, at the start of a pad cut from it ("Batterie · Da Funk", "Voix 2").
     * Lot C18T-66 (C18-rythme-299): the third is « Reste » today, « Autres » in older versions. « Reste » is no whole
     * name of [EXACT]: a track the user called so is never translated; a numbered « Reste 2 » is, on a pad or a track.
     */
    private val STEMS = listOf("Batterie", "Basse", "Reste", "Autres", "Voix")
    private const val REST = "Reste"

    /** The stems as the versions before the dot named them ([oldStemPad]): never « Reste », a name of the user's then. */
    private val OLD_STEMS = STEMS - "Reste"

    /** A drum kit's 16 pads, in pad order, at the end of a pad's sound loaded from a kit ("Standard · Caisse"). */
    val KIT_PADS = listOf(
        "Kick", "Kick 2", "Caisse", "Caisse 2", "Clap", "Charley", "Charley ouvert", "Tom grave",
        "Tom médium", "Tom aigu", "Rim", "Cowbell", "Crash", "Maracas", "Conga", "Tambourin",
    )

    /**
     * The kit's own voice on each of the 16 pads, in pad order: what a pad with no other sound on it shows (the app's
     * DrumKitInfo.names, translated when read). Not whole names of [EXACT]: a track or a file the user called « Rim »
     * is never translated; only [shownPad] reads them, for a pad.
     */
    val KIT_VOICES = listOf(
        "Kick", "Kick 2", "Caisse", "Caisse 2", "Clap", "Charley", "Charley ouvert", "Tom grave",
        "Tom médium", "Tom aigu", "Rim", "Cowbell", "Cymbale", "Shaker", "Conga", "Zap",
    )

    /**
     * Between the two halves of a pad's sound the app names ("Batterie · Da Funk", "Standard · Caisse"):
     * a file name never gets a part translated, only these app-made names do.
     */
    private const val JOIN = " · "

    /** What a piece of a song's cut is, after its part: « Voix · Phrase 2 » ([shownPiece]). */
    private val PIECES = listOf("Phrase %d", "Coup %d", "Bout %d")

    private const val COPY = "%s (copie)"

    /** A copy of the version before the last session (ProjectCatalog.restoreOpening). */
    const val BEFORE_SESSION = "%s (avant la séance)"

    /** Every French text these names are made of (each one needs its translations). */
    val TEXTS: List<String> get() = EXACT.toList() + NUMBERED + TIMED + STEMS + PIECES + KIT_PADS + KIT_VOICES + COPY + BEFORE_SESSION + com.pocketstudio.model.i18n.I18n.EVERYDAY.values

    /** The pad's sound cut from the [stem] part (one of "Batterie", "Basse", "Reste", "Voix") of the separated song [song]. */
    fun stemPad(stem: String, song: String): String = "$stem$JOIN$song".takeWhole(40)

    /**
     * C18-rythme-302: the track made from the [stem] part ("Basse", "Voix") of the song [song], « Basse · Ma chanson ». Its
     * saved name ends with the mark of the app's own names ([FROM_LIBRARY]), so [shown] says it in the interface's language
     * while a « Basse · live » the user typed stays as it is. Two characters are left for the number of a copy (« … 2 »).
     */
    fun stemTrack(stem: String, song: String): String {
        val first = stem + JOIN
        return first + wholeWords(song, InstrumentTrack.MAX_NAME - 2 - FROM_LIBRARY.length - first.length) + FROM_LIBRARY
    }

    /**
     * REV-98: the name an older version gave a pad cut from the stem of [song] (« Batterie Da Funk »,
     * no dot) as [stemPad] writes it today; null for any other name (« Batterie live » stays).
     */
    fun oldStemPad(name: String, song: String): String? {
        if (song.isBlank() || name.contains(JOIN)) return null
        val stem = OLD_STEMS.firstOrNull { name == "$it $song".take(40) } ?: return null
        return stemPad(stem, song)
    }

    /** What the longest pad name leaves to its kit's, the same for the 16 pads (S-n9-2: more than a pack's name can hold). */
    private val KIT_ROOM = PadSample.MAX_NAME - JOIN.length - KIT_PADS.maxOf { it.length }

    /**
     * The sound of pad [pad] (0..15) loaded from the drum kit [kit] (its preset name, as `tr` knows it). Lot C18T-66
     * (C18-rythme-253): a name too long ends with « … » after a whole word, never cut in the middle of one.
     */
    fun kitPad(kit: String, pad: Int): String = "${wholeWords(kit, KIT_ROOM)}$JOIN${KIT_PADS[pad]}"

    /** [name] in [max] characters: of a kit's sound, the kit's name is cut, never the pad's. */
    internal fun fitted(name: String, max: Int): String {
        val pad = name.substringAfterLast(JOIN, "")
        if (name.length <= max || pad !in KIT_PADS) return name.takeWhole(max)
        return wholeWords(name.removeSuffix(JOIN + pad), max - JOIN.length - pad.length) + JOIN + pad
    }

    /**
     * C18T-N9, V1-150: ends the saved name of a sound of the app's put somewhere from the library. It shows nothing (a
     * « word joiner ») and no keyboard types it, so a file the user called « Rim » is never taken for the kit's.
     */
    private const val FROM_LIBRARY = "\u2060"

    /**
     * The name of a sound of the app's (the kit's, a pack's: [fr], as its tile says it) as the library puts it on a pad;
     * a name translated wherever it stands ([isDefault], the assistant's cymbal) needs no mark.
     */
    fun ofLibrary(fr: String): String = if (isDefault(fr) || fr == StarterWizard.RIDE_NAME) fr else fr + FROM_LIBRARY

    /**
     * [text] in at most [max] characters: whole, or its first words and « … » (one word too long: its first letters).
     * V1-127: a parenthesis the cut would leave open goes with its words; a sign that belongs to the last word (Hindi's
     * vowels, an emoji) stays.
     */
    internal fun wholeWords(text: String, max: Int): String {
        if (text.length <= max) return text
        val start = text.takeWhole(max - 1)
        val words = if (text[start.length].isWhitespace()) start else start.substringBeforeLast(' ', "")
        closed(words).ifEmpty { closed(start) }.ifEmpty { null }?.let { return "$it…" }
        // Signs only, or all of it in parentheses: its first words, every parenthesis left open closed again.
        var inside = start.trimEnd()
        while (true) {
            val kept = inside.substringBeforeLast(' ', inside)
            val name = "$kept…" + leftOpen(kept).asReversed().joinToString("") { if (kept[it] == '（') "）" else ")" }
            if (name.length <= max || inside.isEmpty()) return name
            inside = inside.takeWhole(inside.length - 1)
        }
    }

    /** [cut] without the parenthesis its end left open, nor what joined it to the words that are gone. */
    private fun closed(cut: String): String {
        return cut.substring(0, leftOpen(cut).firstOrNull() ?: cut.length).trimEnd { it.isWhitespace() || it in ",;:.-–—_/·&+…«([" }
    }

    /** Where the parentheses [text] opens and never closes stand, in order. */
    private fun leftOpen(text: String): List<Int> {
        val open = ArrayDeque<Int>()
        text.forEachIndexed { i, c -> if (c in "(（") open.addLast(i) else if (c in ")）") open.removeLastOrNull() }
        return open
    }

    /** « Nuit (copie 2) », the only form [ProjectCatalog.copyName] saves for a second copy. */
    private val numberedCopy = Regex("""^(.+) \(copie (\d{1,6})\)$""")

    /**
     * S-assistant-1: names no version ever saved but in French: « Loop » and « Double » are words the user types, never
     * read back as « Boucle » and « Doublure ».
     */
    private val FRENCH_ONLY = setOf(StarterWizard.DOUBLE_TRACK, StarterWizard.TEXTURE_TRACK, StarterWizard.LOOP_TRACK)

    /** The translations (in every language) of the whole names, back to their French. */
    private val fromTranslation: Map<String, String> by lazy {
        val map = HashMap<String, String>()
        Lang.entries.filter { it != Lang.FR }.forEach { lang ->
            val table = I18n.table(lang)
            // S-90-4: in Arabic « Mélodie » and « Lead » are one word: the track the app adds wins.
            (TrackKind.entries.map { it.trackName } + (EXACT - FRENCH_ONLY)).forEach { fr -> table[fr]?.takeIf { it.isNotBlank() && it !in EXACT }?.let { map.putIfAbsent(it, fr) } }
        }
        map
    }

    /** One pattern per language for each numbered name, with the French template it stands for. */
    // At most 6 digits: a longer number typed by the user is not one of ours (and would not fit an Int).
    private val numbered: List<Pair<Regex, String>> by lazy { patterns(NUMBERED, """(\d{1,6})""") }
    private val timed: List<Pair<Regex, String>> by lazy { patterns(TIMED, """(\d{1,2}:\d{2}(?::\d{2})?)""") }
    private val copies: List<Pair<Regex, String>> by lazy { patterns(listOf(COPY, BEFORE_SESSION), "(.+)") }

    private fun patterns(templates: List<String>, arg: String): List<Pair<Regex, String>> =
        templates.flatMap { fr ->
            (listOf(fr) + Lang.entries.mapNotNull { I18n.table(it)[fr]?.takeIf { t -> t.isNotBlank() } }).distinct().map { t ->
                Regex(t.split(Regex("""%(\d\$)?[sd]""")).joinToString(arg) { Regex.escape(it) }) to fr
            }
        }

    /** The parts of a song in every language, back to their French ([shownPiece]). */
    private val stemWords: Map<String, String> by lazy {
        val map = STEMS.associateWithTo(HashMap()) { it }
        Lang.entries.forEach { lang -> STEMS.forEach { fr -> I18n.table(lang)[fr]?.takeIf { it.isNotBlank() }?.let { map.putIfAbsent(it, fr) } } }
        map
    }

    /** « Phrase 1 » in every language; a copy's own number behind (« Phrase 1 2 », [MySounds.freeName]). */
    private val pieces: List<Pair<Regex, String>> by lazy {
        patterns(PIECES, """(\d{1,4})""").map { (r, fr) -> Regex(r.pattern + """( \d{1,4})?""") to fr }
    }

    /**
     * V2-233: the name of a piece of a cut song in the interface's language when the app gave it (« Voix · Phrase 1 »:
     * a part of the song, then what the piece is and its number, in any language); any other name is the user's, as it is.
     */
    fun shownPiece(name: String): String {
        val stem = stemWords[name.substringBefore(JOIN)] ?: return name
        val rest = name.substringAfter(JOIN, "")
        val (match, kind) = pieces.firstNotNullOfOrNull { (r, fr) -> r.matchEntire(rest)?.let { it to fr } } ?: return name
        return tr(stem) + JOIN + tr(kind, match.groupValues[1].toInt()) + match.groupValues[2]
    }

    /** « Kick 2 (pad 5) »: a sound put on pad 5 while another pad shows its name (RhythmViewModel.nameOfItsOwn). */
    private val onItsPad = Regex("""^(.+) \(pad (\d{1,2})\)$""")

    /** A cut of a separated song: « Reste 2 » ([RemixVoice.cutName]). */
    private val stemCut = Regex("""^(.+) (\d{1,4})$""")

    /** Before the name of a frozen track's audio twin (« ❄ Basse »). */
    private const val FROZEN = "❄ "

    private val trailingNumber = Regex("""^(.+) (\d+)$""")

    /** [name] in the interface's language when the app gave it, else as it is; the same in both modes (DIALOG-24). */
    fun shown(name: String): String {
        // Said as the library's tile says it.
        if (name.endsWith(FROM_LIBRARY)) {
            val fr = name.removeSuffix(FROM_LIBRARY)
            // C18-rythme-302: « Basse · Ma chanson » ([stemTrack]), the song's name as it is.
            val first = fr.substringBefore(JOIN)
            return if (first in STEMS && first != fr) tr(first) + fr.removePrefix(first) else tr(fr)
        }
        // S-76-5: « Tom grave · Sélection House », a pack's sound as « Poser » hands it over, its mark before the pack.
        val marked = name.indexOf(FROM_LIBRARY + JOIN)
        if (marked > 0) {
            val first = name.substring(0, marked)
            val rest = name.substring(marked + FROM_LIBRARY.length + JOIN.length)
            return tr(first) + JOIN + tr(rest)
        }
        if (name in EXACT) return I18n.named(name)
        RENAMED[name]?.let { return I18n.named(it) }
        fromTranslation[name]?.let { return I18n.named(it) }
        numbered.forEach { (re, fr) -> re.matchEntire(name)?.groupValues?.get(1)?.toIntOrNull()?.let { return tr(fr, it) } }
        timed.forEach { (re, fr) -> re.matchEntire(name)?.let { return tr(fr, it.groupValues[1]) } }
        // V1-153: the number goes inside the parenthesis of « (copie) », as each language writes it.
        numberedCopy.matchEntire(name)?.destructured?.let { (base, n) -> return tr(COPY, shown(base)).let { it.dropLast(1) + " $n" + it.last() } }
        copies.forEach { (re, fr) -> re.matchEntire(name)?.let { return tr(fr, shown(it.groupValues[1])) } }
        // Lot C18T-66 (C18-rythme-304): a frozen track, saved in the language of that moment.
        if (name.startsWith(FROZEN)) {
            val base = name.removePrefix(FROZEN)
            return if (isDefault(base) || shown(base) != base) FROZEN + shown(base) else name
        }
        // S-66-4: the track of what a separated song has left, its number always there (« Reste » alone is the user's).
        stemCut.matchEntire(name)?.destructured?.let { (base, n) -> if (base == REST) return "${tr("Reste")} $n" }
        // A copy of a default name ("Basse 2"), or "Mon projet 3".
        trailingNumber.matchEntire(name)?.let { m ->
            val (base, n) = m.destructured
            val shownBase = shown(base)
            if (shownBase != base || isDefault(base)) return "$shownBase $n"
        }
        return name
    }

    /** The app's packs (« Sélection House »), as the catalogues name them. */
    private val packs: List<String> by lazy { I18n.table(Lang.EN).keys.filter { it.startsWith(PACK) } }
    private const val PACK = "Sélection "

    /**
     * A kit's name as shown. S-66-4: a pack's that an older version cut when it saved it (« Sélection Reggaeton… », or its
     * first [OLD_KIT_ROOM] letters) is found again when only one pack begins so.
     */
    private fun packShown(kit: String): String {
        val start = kit.removeSuffix("…")
        val cut = start != kit || kit.length == OLD_KIT_ROOM
        val first = (if (cut && start.startsWith(PACK)) packs.singleOrNull { it.startsWith(start) } else null) ?: kit
        return tr(first)
    }

    /** What the versions before « … » kept of a kit's name. */
    private const val OLD_KIT_ROOM = 18

    /** After the name of the pad that doubles one of the assistant's sounds (« Caisse claire (snare) + »). */
    private const val LAYER = " +"

    /** What a layer's pad keeps of that name. */
    private const val LAYER_ROOM = 38

    /** The translations of the assistant's sounds of more than one word (« Clap + » could be a file's), back to their French. */
    private val layerFromTranslation: Map<String, String> by lazy {
        val titles = StarterWizard.Role.entries.map { it.title }
        Lang.entries.flatMap { l -> titles.mapNotNull { fr -> I18n.table(l)[fr]?.takeIf { ' ' in it || '（' in it }?.let { it.takeWhole(LAYER_ROOM) to fr } } }.toMap()
    }

    /** S-t17sons-3 (T17-112): the French of the sound a layer's pad doubles, saved in French or as an older version showed it. */
    private fun layerTitle(name: String): String? {
        if (!name.endsWith(LAYER)) return null
        val said = name.removeSuffix(LAYER)
        return StarterWizard.Role.entries.firstOrNull { it.title.takeWhole(LAYER_ROOM) == said }?.title ?: layerFromTranslation[said]
    }

    private val prepared = java.util.concurrent.atomic.AtomicBoolean()

    /** S-82-6: reads, once and aside, the names of every language: on the screen's thread, the library's first opening froze. */
    fun prepare() {
        if (!prepared.compareAndSet(false, true)) return
        kotlin.concurrent.thread(isDaemon = true, name = "default-names") {
            listOf(EXACT, fromTranslation, numbered, timed, copies, packs, layerFromTranslation, ROLES, stemWords, pieces)
        }
    }

    /** One of [KIT_PADS] as shown: the cymbal, saved « Crash » in a kit's sounds, has the pad's own name, the one the courses say (V1-265). */
    private fun kitWord(rest: String): String = if (rest == "Crash") tr("Cymbale") else tr(rest)

    /**
     * A pad's sound as shown: also "Batterie · <song>" for a part cut from a separated song and
     * "<kit> · Caisse" for a kit's sound, "Caisse · <song>" for the kit cut from a song's drums, "Reste 2" for a cut of
     * its rest, and "Clap (pad 9)" for a sound another pad already shows (lot C18T-66). Only these exact French forms, the ones the app saves, are
     * translated: any other name (an imported file) stays as it is.
     */
    fun shownSample(name: String): String {
        val whole = shown(name)
        if (whole != name || isDefault(name)) return whole
        stemCut.matchEntire(name)?.destructured?.let { (first, n) -> if (first in STEMS) return "${tr(first)} $n" }
        numberedPad(name, ::shownSample)?.let { return it }
        val cut = name.indexOf(JOIN)
        if (cut > 0) {
            val first = name.substring(0, cut)
            val rest = name.substring(cut + JOIN.length)
            if (first in STEMS && rest.isNotEmpty()) return tr(first) + JOIN + rest
            if (rest in KIT_PADS) return packShown(first) + JOIN + kitWord(rest)
            if (first in KIT_PADS && rest.isNotEmpty()) return kitWord(first) + JOIN + rest
        }
        layerTitle(name)?.let { return tr(it) + LAYER }
        // The cymbal the assistant shapes for its pad.
        if (name == StarterWizard.RIDE_NAME) return tr(name)
        return name
    }

    /**
     * C18-rythme-303: « Charley ouvert (pad 9) » in the interface's language, its sound as [show] says it; null for any
     * other name, a sound of the user's included (« Mon truc (pad 9) » stays as it is).
     */
    private fun numberedPad(name: String, show: (String) -> String): String? {
        val (base, n) = onItsPad.matchEntire(name)?.destructured ?: return null
        val shown = show(base)
        val said = when {
            base !in EXACT && base in fromTranslation -> return null
            shown != base || isDefault(base) -> shown
            base in KIT_VOICES || base in KIT_PADS -> kitWord(base)
            // S-66-5: « Snare (pad 9) » may be a file of the user's: only the French words, the ones the app saves, are its own.
            else -> return null
        }
        return "$said (${tr("pad %s", n)})"
    }

    /**
     * V1-150: the name [shown] by pad [lane] where its number is already said (« Pad 5 · Clap », « pad 5 (Clap) »):
     * without the « (pad 5) » that ends it, in French or in the interface's language. Another pad's number stays.
     */
    fun besideItsNumber(shown: String, lane: Int): String {
        val n = "${lane + 1}"
        return listOf(" (${tr("pad %s", n)})", " (pad $n)").firstOrNull { shown.endsWith(it) && shown.length > it.length }?.let { shown.removeSuffix(it) } ?: shown
    }

    /**
     * A pad's sound [name] as the pad itself shows it (Tour 9, F132, seat t9-39: « Drum & bass · Caisse » next to
     * « Claquement de mains »): one of a kit's own sounds (« <kit> · Caisse », [kitPad]) drops the kit's name, as the
     * kit's other pads say theirs, the « Kit : … » chip saying the kit; any other name is [shownSample].
     */
    fun shownOnPad(name: String): String {
        val cut = name.indexOf(JOIN)
        if (cut > 0 && !isDefault(name)) {
            val rest = name.substring(cut + JOIN.length)
            if (rest in KIT_PADS) return kitWord(rest)
        }
        return numberedPad(name, ::shownOnPad) ?: shownSample(name)
    }

    /**
     * The name pad [lane] shows (as the pad screen does): the [sample] put on it ([shownSample]: a file of the user's
     * stays as it is), else its studio voice [voice] (a [PadVoice] kind: « 808 », « Rumble »), else its kit voice
     * ([KIT_VOICES]), in the interface's language and with the Mode simple's words.
     */
    fun shownPad(lane: Int, sample: String?, voice: Int?): String =
        sample?.takeIf { it.isNotBlank() }?.let { shownOnPad(it) }
            ?: voice?.let { kind -> if (kind == PadVoice.BASS_808) "808" else PadVoice.NAMES.getOrNull(kind)?.takeIf { it.isNotBlank() }?.let { tr(it) } }
            ?: KIT_VOICES.getOrNull(lane)?.let { tr(it) } ?: "Pad ${lane + 1}"

    /** The French of a whole default name given in any language ("Bass", "Bas" → "Basse"), or null for any other name. */
    fun french(name: String): String? = if (name in EXACT) name else RENAMED[name] ?: fromTranslation[name]

    /**
     * Audit ultra round 3 (n° 26, seat C c: « Mélodie » became « FM piano », then « Ma mélodie » no longer found the
     * melody and came with another sound): names that say what a track does in the song. A new sound never renames them.
     */
    private val ROLES: Set<String> by lazy {
        setOf(
            TrackKind.Melody.trackName, TrackKind.Chords.trackName, TrackKind.Bass.trackName, TrackKind.Arp.trackName,
            "Lead", "Nappe", "Batterie", "Voix", SimpleMelody.NAME, StarterWizard.COUNTER_TRACK,
            StarterWizard.RISER_TRACK, StarterWizard.OLD_RISER_TRACK, StarterWizard.SUB_TRACK, StarterWizard.SUB_DROP_TRACK,
        )
    }

    /** [name] (in any language) says the track's role in the song (« Mélodie », « Basse »), not its sound. */
    fun isRole(name: String): Boolean = french(name)?.let { it in ROLES } == true

    /**
     * Tour 9, F133 (« 808 808 », « Baixo Baixo pluck »): the sound shown under a track's [name] without the words the
     * name already says, so the two lines never read a word twice. Words compare whole, whatever their case; an
     * empty result means the name says it all.
     */
    fun soundBeside(name: String, sound: String): String {
        val said = words(name).map { it.lowercase() }.toSet()
        return words(sound).filter { it.lowercase() !in said }.joinToString(" ")
    }

    private fun words(text: String): List<String> = text.split(Regex("""\s+""")).filter { it.isNotBlank() }

    /** True when [name] is one of the app's own names (in any language). */
    fun isDefault(name: String): Boolean =
        name in EXACT || name in RENAMED || name in fromTranslation || numbered.any { it.first.matches(name) } || timed.any { it.first.matches(name) }
}

/**
 * At most [max] chars of this name, never cutting a letter in two (relecture tour 1, mineur): an
 * emoji's surrogate pair, a letter and its combining sign (« é » typed as e + ´, Hindi's vowel signs)
 * stay whole or go together.
 */
fun String.takeWhole(max: Int): String {
    if (length <= max) return this
    val it = java.text.BreakIterator.getCharacterInstance()
    it.setText(this)
    val end = it.preceding(max + 1).coerceAtLeast(0)
    return substring(0, end)
}
