@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.synth

import com.pocketstudio.ui.pressScale
import com.pocketstudio.app.learn.spot
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pocketstudio.model.i18n.tr

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.Help
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Note
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.NoteNames
import com.pocketstudio.app.settings.KeyLayout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.app.sounds.SoundBrowser
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt

data class SynthActions(
    val noteOn: (Int, Float) -> Unit = { _, _ -> },
    val noteOff: (Int) -> Unit = {},
    val shiftOctave: (Int) -> Unit = {},
    val setParam: (Int, Float) -> Unit = { _, _ -> },
    val applyPreset: (SynthPatch) -> Unit = {},
    val chordOn: (Int) -> Unit = {},
    val chordOff: (Int) -> Unit = {},
    /** Phase 37: « Automatiser » on knob (param) by a long press on its name (null: not offered). */
    val automate: ((Int) -> Unit)? = null,
)

private val EASY: List<Pair<Int, String>> get() = listOf(
    SynthPatch.CUTOFF to tr("Coupure"), SynthPatch.RESONANCE to tr("Résonance"), SynthPatch.FILTER_ENV to tr("Enveloppe du filtre"),
    SynthPatch.A_ATTACK to tr("Attaque"), SynthPatch.A_RELEASE to tr("Relâchement"), SynthPatch.OSC2_DETUNE to tr("Épaisseur (désaccord)"),
    SynthPatch.SUB to tr("Sous-basse"), SynthPatch.UNISON to tr("Unisson (supersaw)"), SynthPatch.UNISON_DETUNE to tr("Écart de l'unisson"),
    SynthPatch.LEVEL to tr("Volume"),
)

/** Every synth parameter a knob can move, with its name (MIDI learn). */
internal val SYNTH_LABELS: List<Pair<Int, String>> get() = EASY + ADVANCED

/**
 * The width and movement settings (phase 34, S4) the assistant sets and its curves move: named for
 * the automation lanes (no knob of their own yet).
 */
internal val S4_LABELS: List<Pair<Int, String>> get() = listOf(
    SynthPatch.WIDTH to tr("Largeur stéréo"), SynthPatch.OCTAVE_DOWN to tr("Doublure à l'octave basse"),
    SynthPatch.DRIVE to tr("Saturation du synthé"), SynthPatch.MONO_BELOW to tr("Graves en mono"),
    SynthPatch.LFO2_SHAPE to tr("Forme du balayage"), SynthPatch.CYCLE_BARS to tr("Cycle lent du filtre"),
    SynthPatch.CYCLE_DEPTH to tr("Profondeur du cycle"), SynthPatch.FORMANT to tr("Formant"), SynthPatch.VOWEL to tr("Voyelle"),
    SynthPatch.MID_LAYER to tr("Couche médium"), SynthPatch.OVERSAMPLE to tr("Suréchantillonnage"),
)

/** A synth knob's name (an automation lane's). */
internal fun synthKnobName(param: Int): String = (SYNTH_LABELS + S4_LABELS).firstOrNull { it.first == param }?.second ?: "?"

private val ADVANCED: List<Pair<Int, String>> get() = listOf(
    SynthPatch.OSC_MIX to tr("Mélange oscillateurs"), SynthPatch.NOISE to tr("Bruit"),
    SynthPatch.F_ATTACK to tr("Filtre : attaque"), SynthPatch.F_DECAY to tr("Filtre : déclin"),
    SynthPatch.F_SUSTAIN to tr("Filtre : maintien"), SynthPatch.F_RELEASE to tr("Filtre : relâchement"),
    SynthPatch.A_DECAY to tr("Volume : déclin"), SynthPatch.A_SUSTAIN to tr("Volume : maintien"),
    SynthPatch.LFO1_RATE to tr("Vibrato : vitesse"), SynthPatch.VIBRATO to tr("Vibrato : profondeur"),
    SynthPatch.LFO2_RATE to tr("Balayage : vitesse"), SynthPatch.SWEEP to tr("Balayage du filtre"),
    SynthPatch.LFO2_SYNC to tr("Balayage calé sur le tempo"), SynthPatch.GLIDE to tr("Glissé entre les notes"),
)

/** The oscillator's waves, each with its drawing and its word (an ear word in the Mode simple, the wave's name in the Pro). */
private val WAVES: List<Pair<Float, String>> get() = listOf(0f, 0.5f, 1f).map { it to com.pocketstudio.app.sounds.SoundLooks.waveWord(com.pocketstudio.ui.WaveShape.ofSynth(it)) }
private val FILTERS: List<Pair<Float, String>> get() = listOf(0f to "Ladder", 0.3f to tr("Passe-bas"), 0.6f to tr("Passe-haut"), 0.9f to tr("Passe-bande"))

/** The piano roll's data, when the screen shows it (null: keyboard only, e.g. in tests). */
class NotesUi(
    val clip: NoteClip,
    val ghosts: List<Note>,
    val playStep: Int,
    val actions: PianoRollActions,
    val harmony: Harmony = Harmony(),
    /** Phase 37: the notes copied in any track or part (null: none). */
    val clipboard: com.pocketstudio.model.NoteClipboard? = null,
    /** Phase 37: the track is frozen (its notes wait for « Dégeler »). */
    val frozen: Boolean = false,
    /** Phase 37: « Accords du morceau » (null: not offered here). */
    val songChords: (() -> Unit)? = null,
    /** Sixteenths in a bar of the time signature: the bars a copy, a paste and the ruler count in. */
    val stepsPerBar: Int = 16,
    /** The play position read where it is drawn (audit 16: not the whole roll redrawn at each step); null: [playStep]. */
    val playStepOf: (() -> Int)? = null,
    /** « Tuto de A à Z »: the notes its step asks for on this track, dotted until written. */
    val hints: List<Note> = emptyList(),
    /** The track's name (said on the tutorial's line over the grid). */
    val trackName: String? = null,
    /** « Copier sur les mesures suivantes » offered over the grid (the motif written), null: not now. */
    val copyMotif: (() -> Unit)? = null,
)

@Composable
fun SynthScreen(
    patch: SynthPatch,
    octave: Int,
    actions: SynthActions,
    modifier: Modifier = Modifier,
    notes: NotesUi? = null,
    startWithNotes: Boolean = false,
    // Tour 10, F131: false while a full-screen layer covers this tab (its own Back goes first).
    backOn: Boolean = true,
    instrument: InstrumentUi? = null,
    browser: SoundBrowserUi? = null,
    transcribe: TranscribeUi? = null,
    tracks: TracksUi? = null,
    play: PlayUi? = null,
    playActions: PlayActions = PlayActions(),
    /** The selected track's effects, in a card under its sound (null: none shown). */
    effects: com.pocketstudio.app.mixer.EffectsUi? = null,
    /** Raised (a new value) to show the Notes view: the timeline's « Ouvrir dans Notes ». */
    notesRequest: Int = 0,
    /**
     * « ● Enregistrer » right above the keys (or the notes): the record bar, given by the app;
     * its argument is true lying down, where a line counts.
     */
    record: (@Composable (compact: Boolean) -> Unit)? = null,
    /**
     * Audit final (08, 01 M10): the Mode simple's Clavier: the keys right under « Enregistrer ma
     * mélodie », no bend nor modulation, and the sound changed from one button (« Changer le son »)
     * rather than the synth's, the instrument's and the effects' settings.
     */
    simple: Boolean = false,
) {
    var advanced by rememberSaveable { mutableStateOf(false) }
    var showNotes by rememberSaveable { mutableStateOf(startWithNotes) }
    // Tour 6, seat A b (P1): a touch on « Notes » asks the grid to frame every note played (not only bar 1), once: the
    // request is the touch's, not the grid's (fresh review: it came back framed again from another tab, the zoom lost).
    var notesAsked by remember { mutableStateOf(false) }
    // T17-33: the same touch, on a phone held upright, brings the grid itself on the screen (it began under the middle),
    // its own tools at the page's top: scrolled past them, « Zoom − + » was out of the finger's reach.
    var gridAsked by remember { mutableStateOf(false) }
    val rollTools = remember { BringIntoViewRequester() }
    // Lot C18T-48 (V1-089: « Je choisis un outil de la grille : il reste choisi, et toucher une note ne l'efface pas. »):
    // the grid's tools are kept while « Clavier » is shown (they came back to « Dessiner », a touch took the note off).
    val rollState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val pickMode: (Boolean) -> Unit = { notes -> showNotes = notes; gridAsked = notes; if (notes) notesAsked = true }
    // Tour 10, F131: Back closes the Notes view first (the keys come back), the screen is left on the next one.
    androidx.activity.compose.BackHandler(enabled = backOn && notes != null && showNotes) { pickMode(false) }
    // Each request once (coming back to the tab later keeps the view chosen since).
    var notesSeen by rememberSaveable { mutableStateOf(0) }
    var rollShownFor by rememberSaveable { mutableStateOf(0) }
    val rollRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(notesRequest) {
        if (notesRequest > notesSeen) {
            showNotes = true
            notesSeen = notesRequest
        }
    }
    // T18-18, V2-132: « Une mélodie au clavier » asked from the Notes: the keys come back, in sight before the first bar.
    val keysRequester = remember { BringIntoViewRequester() }
    val notesKeysRequester = remember { BringIntoViewRequester() }
    // V2-062: ● leads to « Importer des notes »: the Notes, that card open and at the page's top.
    val importRequester = remember { BringIntoViewRequester() }
    var importAsked by remember { mutableStateOf(false) }
    val folds = com.pocketstudio.ui.LocalFoldStore.current
    LaunchedEffect(NotesImportInView.asked) {
        if (!NotesImportInView.take()) return@LaunchedEffect
        folds.setFolded(IMPORT_FOLD, false)
        showNotes = true
        importAsked = true
    }
    // V2-027: the Notes page's own place (a new one each time that page opens, as before), read by the foot too.
    val notesScroll = rememberSaveable(showNotes, saver = androidx.compose.foundation.ScrollState.Saver) { androidx.compose.foundation.ScrollState(0) }
    val topAway = with(LocalDensity.current) { TOP_AWAY.toPx() }
    val farDown by remember(notesScroll, topAway) { androidx.compose.runtime.derivedStateOf { notesScroll.value > topAway } }
    var chordKeys by rememberSaveable { mutableStateOf(false) }
    var chordPads by rememberSaveable { mutableStateOf(false) }
    // The keyboard layout and the note names are the user's, for every project.
    val context = LocalContext.current
    val settings by SettingsStore.state.collectAsState()
    val keyLayout = settings.keyLayout
    val setKeyLayout: (KeyLayout) -> Unit = { l -> SettingsStore.update(context) { it.copy(keyLayout = l) } }
    val english = settings.englishNotes
    val harmony = notes?.harmony ?: Harmony()
    // One finger, one chord of the scale (keyboard "Accords" switch).
    val keyOn: (Int, Float) -> Unit = if (chordKeys) { n, _ -> actions.chordOn(n) } else actions.noteOn
    val keyOff: (Int) -> Unit = if (chordKeys) actions.chordOff else actions.noteOff
    // The keyboard that follows: shown while sounds are being chosen and the real keyboard is out of reach.
    var keyboardInView by remember(showNotes) { mutableStateOf(true) }
    // T17-58: out by the top (the page went down past it), not still under the screen's bottom.
    var keyboardAbove by remember(showNotes) { mutableStateOf(false) }
    var soundsInView by remember(showNotes) { mutableStateOf(false) }
    var floatFolded by rememberSaveable { mutableStateOf(false) }
    // C18T-04 (V1-081): folded by the user's own hand: it stays so until their hand opens it.
    var foldedByHand by rememberSaveable { mutableStateOf(false) }
    val minSoundsPx = with(LocalDensity.current) { 64.dp.toPx() }
    // Audit ultra round 2, n° 25 (seat B c): the floating keyboard has its own room under the page now (it covered the
    // presets and « Unisson »'s value): what is in view is read against the whole screen's box, not the page's shorter
    // window with the keyboard (it would hide itself, then come back, at a sound half in view).
    val box = remember { floatArrayOf(0f, Float.MAX_VALUE) }
    fun seen(c: androidx.compose.ui.layout.LayoutCoordinates): Float {
        val top = c.positionInWindow().y
        return minOf(top + c.size.height, box[1]) - maxOf(top, box[0])
    }
    val trackKeyboard = Modifier.bringIntoViewRequester(keysRequester).onGloballyPositioned {
        keyboardInView = seen(it) >= it.size.height * 0.5f
        keyboardAbove = it.positionInWindow().y < box[0]
    }
    val trackSounds = Modifier.onGloballyPositioned { soundsInView = it.size.height > 0 && seen(it) >= minOf(minSoundsPx, it.size.height * 0.5f) }
    // A tablet by the device (its smaller side at least 600 dp), whatever the rounding of the width given.
    val tablet = isTablet()
    // « Gamme et accords » can send the user down to the track's sound (it is not set note by note).
    val soundRequester = remember { BringIntoViewRequester() }
    // T17-73: « Régler le son de la piste ↓ » goes to the settings, past the list of sounds; to the sound's top without them
    // (an instrument, the Mode simple).
    val settingsRequester = remember { BringIntoViewRequester() }
    // C18T-04 (V1-176): « Gamme et accords ↓ », from the grid to that card in one touch.
    val harmonyRequester = remember { BringIntoViewRequester() }
    var harmonyBelow by remember(showNotes) { mutableStateOf(false) }
    // The foot's own height (two lines in big text), never less than a button's.
    val footLeast = with(LocalDensity.current) { 48.dp.toPx() }
    var harmonyFoot by remember { mutableStateOf(footLeast) }
    val settingsShown = !(simple && tracks != null) && hasSettings(instrument, tracks)
    val glides = com.pocketstudio.app.instruments.rememberGlides()
    val modulates = modulates(instrument, tracks)
    val scope = rememberCoroutineScope()
    // Tour 9, T27: with a tutorial's step naming knobs (« Coupure »), down to those knobs, not to the sound card's top
    // (« Coupure » stayed under the tutorial's panel); else to the track's sound.
    val spots = com.pocketstudio.app.learn.LocalSpots.current
    val toSound: () -> Unit = {
        scope.launch {
            val asked = com.pocketstudio.app.tuto.TutoHints.knobs
            // A page high: the card's top comes to the page's top, not its first line to the bottom.
            if (settingsShown && asked.isEmpty()) settingsRequester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, box[1] - box[0]))
            else soundRequester.bringIntoView()
            if (spots != null && asked.isNotEmpty()) com.pocketstudio.app.learn.revealTargets(spots, asked.sorted().map { "synth_knob_$it" })
        }
    }
    val deviceLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    BoxWithConstraints(modifier.fillMaxSize().testTag("synth").onGloballyPositioned { c -> box[0] = c.positionInWindow().y; box[1] = box[0] + c.size.height }) {
        // Tour 11, T17: a phone's 220 dp cap left the keys in a tablet's bottom third lying down (180 dp of nothing above
        // them); only a box taller than a phone lying down reaches past 220 dp.
        val keyboardHeight = (maxHeight * 0.45f).coerceIn(110.dp, 300.dp)
        // Lying down: the take's card beside the keys may grow up to this (REV-164, L25).
        // (never more than leaves the bars, the chips and the paddings their room above it).
        val sideMax = minOf(maxHeight * 0.65f, maxHeight - 140.dp).coerceAtLeast(keyboardHeight)
        // Audit final (09): the device lying down, not only the box wider than high. An A11 upright
        // at 130 %, or any phone upright with the Guide's panel open, gave a box wider than high and
        // the lying-down branch squeezed two octaves into ~18 dp keys.
        val landscape = deviceLandscape && maxWidth > maxHeight
        // A tablet held upright (an 8.7" one is 600 dp wide): taller keys, and in Notes mode a
        // keyboard under the piano roll to hear and record notes while they are seen.
        val tabletUpright = !landscape && (tablet || maxWidth >= TABLET_WIDTH)
        val rollHeight = notesRollHeight(maxHeight, landscape, tabletUpright, com.pocketstudio.app.tuto.TutoHints.active)
        // A wide tablet held upright: a wider keyboard (three octaves, like lying down).
        val wide = maxWidth >= com.pocketstudio.ui.TWO_PANES_FROM
        val uprightOctaves = if (wide) 3 else 2
        val hasSounds = instrument != null || browser != null
        // Round 1 integration: not on the Mode simple's Clavier, whose sound is one « Changer le son » (a sheet): the
        // following keyboard came over that very button once the thumb's bar made the page shorter.
        LaunchedEffect(KeysInView.asked) {
            if (!KeysInView.take()) return@LaunchedEffect
            // A tablet held upright has a keyboard under the notes, there to record while they are seen: the notes stay.
            val underNotes = tabletUpright && notes != null && showNotes
            if (!underNotes) pickMode(false)
            // Folded one day, it opens: a melody is about to be played on it.
            folds.setFolded(if (underNotes) "Clavier des notes" else "Clavier", false)
            // The keys' page is laid out first.
            kotlinx.coroutines.delay(120)
            (if (underNotes) notesKeysRequester else keysRequester).bringIntoView()
        }
        val follows = hasSounds && ((notes != null && showNotes) || (!landscape && !simple))
        val floatKeys = if (landscape) 96.dp else 120.dp
        // Round 2, n° 25: the floating keyboard is under the page, never over it: no room to keep for it in the page.
        val floatRoom = 0.dp
        // n° 27: the app gives the notes its thumb's bar's room on a big screen ([NotesView]).
        androidx.compose.runtime.DisposableEffect(notes != null && showNotes) {
            NotesView.shown = notes != null && showNotes
            onDispose { NotesView.shown = false }
        }
        // The whole box's size, read inside the page's own box below.
        val screenHigh = maxHeight
        val screenWide = maxWidth
        Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
        // V2-334: a track just added opens at the top of its page, whichever page is shown.
        val sidePage = rememberScrollState()
        val page = rememberScrollState()
        TopForAddedTrack(tracks, notesScroll, sidePage, page)
        if (notes != null && showNotes) {
            Column(
                Modifier.fillMaxSize().verticalScroll(notesScroll).padding(if (landscape) 8.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                tracks?.takeIf { it.showBar }?.let { TrackBar(it) }
                ModeSwitch(showNotes, tracks, notes = notes, onChange = pickMode)
                // C18T-75: the roll's keys, the tablet's keyboard and the floating one play through them too.
                if (simple) play?.takeIf { it.sustain || it.arp.on }?.let { Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { LitPlayChips(it, playActions) } }
                // Testers (lot « tuto 5 »): the track's sound was four screens under the notes, nothing said it was there.
                // Tour 6, seats Bb-7/Bb-8 (H5, H7): a tutorial step on the track's sound brings this button into view by itself.
                androidx.compose.runtime.DisposableEffect(Unit) {
                    com.pocketstudio.app.tuto.TutoHints.soundButtonInSight = true
                    onDispose { com.pocketstudio.app.tuto.TutoHints.soundButtonInSight = false }
                }
                androidx.compose.material3.TextButton(
                    onClick = toSound,
                    modifier = Modifier.heightIn(min = 40.dp).spot(SOUND_BUTTON_SPOT).testTag("synth_to_sound"),
                ) { Text(tr("Régler le son de la piste") + " ↓") }
                record?.invoke(false)
                // Sent to the notes by the tutorial (« Créer la piste Basse »): the grid itself in view.
                // Only for the tutorial's dotted notes: « Ouvrir dans Notes » keeps « Enregistrer » in sight.
                val dotted = notes.hints.isNotEmpty()
                val toolsRoom = with(androidx.compose.ui.platform.LocalDensity.current) { 64.dp.toPx() }
                var rollTall by remember { mutableStateOf(0) }
                LaunchedEffect(notesRequest, dotted) {
                    if (dotted && notesRequest > rollShownFor) {
                        rollShownFor = notesRequest
                        kotlinx.coroutines.delay(120)
                        // With the tools' row just above the grid (APK 228: it was left half under « Partie : A »).
                        rollRequester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, -toolsRoom, 1f, rollTall.toFloat()))
                    }
                }
                // Not under the tutorial (it places its own marks), nor where the whole page has the room (a tablet).
                val toGrid = !tablet && !tabletUpright && !dotted && !com.pocketstudio.app.tuto.TutoHints.active
                // T18-18, V2-134: how much of the page the tools above the grid take.
                val rollAt = remember { floatArrayOf(0f, 0f) }
                val gridSeen = with(LocalDensity.current) { GRID_SEEN.toPx() }
                val numbersRow = with(LocalDensity.current) { 38.dp.toPx() }
                LaunchedEffect(gridAsked) {
                    if (!gridAsked) return@LaunchedEffect
                    if (toGrid) {
                        kotlinx.coroutines.delay(120)
                        // A page high from the first row of tools: that row comes to the page's top.
                        // On a short page those rows left one line of notes in sight: the grid itself then, its bars' numbers first.
                        val page = box[1] - box[0]
                        val left = page - (rollAt[1] - rollAt[0]) - numbersRow
                        val first = if (left < minOf(gridSeen, page / 2)) rollRequester else rollTools
                        first.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, page))
                    }
                    gridAsked = false
                }
                LaunchedEffect(importAsked) {
                    if (!importAsked) return@LaunchedEffect
                    kotlinx.coroutines.delay(120)
                    importRequester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, box[1] - box[0]))
                    importAsked = false
                }
                NeonCard {
                    rollState.SaveableStateProvider("roll") {
                    PianoRoll(
                        notes.clip, notes.ghosts, notes.playStep, notes.actions,
                        modifier = Modifier.bringIntoViewRequester(rollTools).onGloballyPositioned { rollAt[0] = it.positionInWindow().y },
                        gridHeight = rollHeight,
                        frameAllAsked = notesAsked, framed = { notesAsked = false },
                        harmony = notes.harmony,
                        keyOn = keyOn, keyOff = keyOff,
                        // Tour 11, N22: the tutorial's dotted chord, written in one edit, sounded like a chord written by
                        // hand: only stopped (nothing recorded then), the sound's own notes, not the keys' chords.
                        hear = { pitches ->
                            if (notes.playStep < 0) scope.launch {
                                pitches.forEach { actions.noteOn(it, 0.8f) }
                                // Leaving the screen mid-chord cancels the delay: the notes are still let go.
                                try { kotlinx.coroutines.delay(400) } finally { pitches.forEach(actions.noteOff) }
                            }
                        },
                        clipboard = notes.clipboard, frozen = notes.frozen,
                        stepsPerBar = notes.stepsPerBar,
                        playStepOf = notes.playStepOf,
                        hints = notes.hints,
                        gridModifier = Modifier.bringIntoViewRequester(rollRequester).onSizeChanged { rollTall = it.height }
                            .onGloballyPositioned { rollAt[1] = it.positionInWindow().y },
                        trackName = notes.trackName,
                        copyMotif = notes.copyMotif,
                        trackKey = tracks?.selected,
                    )
                    }
                }
                if (tabletUpright) {
                    // A pianist plays what she sees placed (and records it with ●) without leaving the notes.
                    NeonCard(modifier = Modifier.bringIntoViewRequester(notesKeysRequester).testTag("notes_keyboard")) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionLabel(if (chordPads) tr("Pads d'accords") else tr("Clavier"), foldKey = "Clavier des notes")
                            Box(Modifier.weight(1f))
                            OctaveControl(octave, actions)
                        }
                        if (chordPads) ChordPads(harmony, 12 * (octave + 1), actions.noteOn, actions.noteOff, height = 120.dp)
                        else PlayKeys(keyLayout, octave, uprightOctaves, harmony, english, keyOn, keyOff, 120.dp, tag = "notes_keyboard_keys", keyTag = "notes_key")
                    }
                }
                transcribe?.let { Box(Modifier.bringIntoViewRequester(importRequester)) { TranscribeCard(it) } }
                NeonCard(modifier = Modifier.bringIntoViewRequester(harmonyRequester).onGloballyPositioned {
                    // Read against the whole box, not the page the foot shortens: the foot cannot hide and show itself in turn.
                    harmonyBelow = it.positionInWindow().y > box[1] - harmonyFoot
                }) {
                    SectionLabel(tr("Gamme et accords"), help = Glossary.HARMONY, foldKey = "Gamme et accords")
                    notes.songChords?.let { open ->
                        // Phase 37: the song's chords, for every part and track at once.
                        androidx.compose.material3.OutlinedButton(onClick = open, modifier = Modifier.fillMaxWidth().testTag("synth_song_chords")) {
                            Text(tr("Accords du morceau (toutes les parties)"))
                        }
                    }
                    HarmonyPanel(notes.harmony, notes.clip, notes.actions, toSound = toSound)
                }
                // The same sound sections, in the same order, as in Clavier mode.
                SoundArea(trackSounds.bringIntoViewRequester(soundRequester)) {
                    SoundSections(patch, actions, instrument, browser, advanced, effects, simpleSound = tracks?.takeIf { simple }, trackKey = tracks?.selected, settings = settingsShown, glides = glides, settingsModifier = Modifier.bringIntoViewRequester(settingsRequester)) { advanced = it }
                }
                Spacer(Modifier.height(floatRoom))
            }
        } else if (landscape) {
            // Landscape: one compact line (mode, octave), the sound sections scroll (the same ones,
            // in the same order, as upright), and a wide three-octave keyboard stays under the
            // thumbs. A tablet lying down also has the room for the keyboard's layouts.
            val tall = screenHigh >= TALL_LANDSCAPE
            // Lot 2 (audit 35, the Tab A11 lying down): the record bar and the take's card stand
            // beside the keyboard, never above it: after a take they pushed the keys down to 60 dp,
            // off the screen at 130 %. The keyboard keeps its height; two octaves when it is narrower.
            val beside = record != null
            val recordWidth = (screenWide * 0.32f).coerceIn(240.dp, 340.dp)
            val keysWidth = screenWide - 16.dp - if (beside) recordWidth + 8.dp else 0.dp
            val landOctaves = if (keysWidth >= LANDSCAPE_THREE_OCTAVES) 3 else 2
            Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tracks?.takeIf { it.showBar }?.let { TrackBar(it) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Lot 2 review: the switch at its own width, the free room after it (filling the whole
                    // row, it squeezed the others to nothing; weighted to what they left, on a small phone
                    // lying down that was nothing, and « Notes » could not be touched).
                    if (notes != null) ModeSwitch(showNotes, tracks, Modifier, fill = false, notes = notes, onChange = pickMode)
                    if (tall && !chordPads) KeyLayoutChips(keyLayout, setKeyLayout, wideOctaves = landOctaves)
                    Box(Modifier.weight(1f))
                    ChordChip(chordKeys) { chordKeys = it }
                    ChordPadsChip(chordPads) { chordPads = it }
                    OctaveControl(octave, actions)
                }
                Column(Modifier.weight(1f).verticalScroll(sidePage), verticalArrangement = Arrangement.spacedBy(if (tall) 10.dp else 8.dp)) {
                    // C18T-04 (V1-061): in the part that scrolls: above it, the key's choice squeezed the keys.
                    if (tall && !chordPads && keyLayout == KeyLayout.Scale) notes?.actions?.setHarmony?.let { KeyChooser(harmony, english, it) }
                    if (!simple) play?.let { PlayPanel(it, playActions, compact = true, modulates = modulates) }
                    else play?.takeIf { it.sustain || it.arp.on }?.let { Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { LitPlayChips(it, playActions) } }
                    SoundArea(Modifier) { SoundSections(patch, actions, instrument, browser, advanced, effects, simpleSound = tracks?.takeIf { simple }, trackKey = tracks?.selected, settings = settingsShown, glides = glides) { advanced = it } }
                }
                val keys: @Composable () -> Unit = {
                    if (chordPads) {
                        ChordPads(harmony, 12 * (octave + 1), actions.noteOn, actions.noteOff, height = keyboardHeight)
                    } else {
                        PlayKeys(keyLayout, octave, landOctaves, harmony, english, keyOn, keyOff, keyboardHeight)
                    }
                }
                if (record != null) {
                    // The take's card beside the keys: at least the keys' height, up to most of the screen (REV-164, L25:
                    // held to the keys' height, « Garder » sat under the fold of its own scroll after a take); the
                    // settings above give way, the card scrolls only past that.
                    Row(Modifier.fillMaxWidth().heightIn(min = keyboardHeight).testTag("synth_keys_row"), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { keys() }
                        Column(
                            Modifier.width(recordWidth).heightIn(max = sideMax).verticalScroll(rememberScrollState()).testTag("synth_record_side"),
                            verticalArrangement = Arrangement.Center,
                        ) { record(true) }
                    }
                } else {
                    keys()
                }
            }
        } else {
            // Tour 8 (t4-26, a phone at 130 and 200 %): in the Mode simple the big letters made the head (the mode switch,
            // the take's card, the keyboard's title) taller than the room above the Guide's bar, and the keys stood under
            // it. With big letters on a phone the take's card comes first, the keys right under it (as high as the room
            // left allows, never under 110 dp), and the keyboard's title, its chips and the mode switch after them.
            // C18T-92 (T17-24): the app's own size (Réglages › Taille de l'interface) counts as the phone's letters do: it
            // takes the same room, and leaves the density's fontScale at 1. Under 100 % it takes nothing off the phone's letters.
            val bigLetters = simple && !tabletUpright && LocalDensity.current.fontScale * com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f) >= BIG_LETTERS
            var recordTall by remember { mutableStateOf(0) }
            var barTall by remember { mutableStateOf(0) }
            // SYNTH-6 (SONS-32): down in the sound's settings, Back takes the page up to the keys first (it left the
            // project at once); with the keys in sight, Back goes on as before.
            androidx.activity.compose.BackHandler(enabled = backOn && page.value > 0 && !keyboardInView && keyboardAbove) {
                scope.launch { page.animateScrollTo(0) }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(page).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val bar = tracks?.takeIf { it.showBar }
                if (bar != null) Box(Modifier.onSizeChanged { barTall = it.height }) { TrackBar(bar) }
                if (bigLetters) {
                    record?.let { r -> Box(Modifier.onSizeChanged { recordTall = it.height }) { r(false) } }
                    // Tour 9 (F142): the take's card gone, its height goes too (it kept the keys short after a take).
                    val density = LocalDensity.current
                    val above = if (record != null) with(density) { recordTall.toDp() } + 10.dp else 0.dp
                    // Tour 9 (F117, t9-05 at 200 % over the tutorial's panel): the track's bar is above the keys too.
                    // When the room left is under the keys' least height, the page slides by what is missing (the
                    // bar goes up first, the take's card stays), so the whole keys stand in sight.
                    val barRoom = if (bar != null) with(density) { barTall.toDp() } + 10.dp else 0.dp
                    val room = screenHigh - 12.dp - barRoom - above - 6.dp
                    val keysHigh = room.coerceIn(110.dp, 150.dp)
                    val missing = with(density) { (110.dp - room).coerceIn(0.dp, barRoom).roundToPx() }
                    LaunchedEffect(missing) { if (missing > 0 && page.value < missing) page.scrollTo(missing) }
                    Box(trackKeyboard.testTag("synth_keys_first")) {
                        if (chordPads) ChordPads(harmony, 12 * (octave + 1), actions.noteOn, actions.noteOff, height = keysHigh)
                        else PlayKeys(keyLayout, octave, uprightOctaves, harmony, english, keyOn, keyOff, keysHigh)
                    }
                    KeyboardCard(octave, octaves = uprightOctaves, height = keysHigh, actions = actions, harmony = harmony, chordKeys = chordKeys,
                        onChordKeys = { chordKeys = it }, keyOn = keyOn, keyOff = keyOff, play = play, playActions = playActions, modulates = modulates,
                        chordPads = chordPads, onChordPads = { chordPads = it },
                        keyLayout = keyLayout, onKeyLayout = setKeyLayout, english = english, simple = true, keysAbove = true,
                        onHarmony = notes?.actions?.setHarmony)
                    if (notes != null) ModeSwitch(showNotes, tracks, notes = notes, onChange = pickMode)
                } else {
                if (notes != null) ModeSwitch(showNotes, tracks, notes = notes, onChange = pickMode)
                record?.invoke(false)
                KeyboardCard(octave, octaves = uprightOctaves, height = if (tabletUpright) 190.dp else 150.dp, actions = actions, harmony = harmony, chordKeys = chordKeys,
                    onChordKeys = { chordKeys = it }, keyOn = keyOn, keyOff = keyOff, play = play, playActions = playActions, modulates = modulates,
                    chordPads = chordPads, onChordPads = { chordPads = it }, keysModifier = trackKeyboard,
                    keyLayout = keyLayout, onKeyLayout = setKeyLayout, english = english, simple = simple,
                    onHarmony = notes?.actions?.setHarmony)
                }
                // The same sound sections, in the same order, as in Notes mode.
                SoundArea(trackSounds) {
                    SoundSections(patch, actions, instrument, browser, advanced, effects, simpleSound = tracks?.takeIf { simple }, trackKey = tracks?.selected, settings = settingsShown, glides = glides) { advanced = it }
                }
                Spacer(Modifier.height(floatRoom))
            }
        }
        }
        // In Notes mode on an upright tablet the keyboard under the roll is there already.
        val wanted = soundsInView && (showNotes && notes != null && !tabletUpright || !keyboardInView)
        // C18T-04 (V1-176): the grid fills the page, that card is under it: a foot leads there while it is still below. At the
        // foot, not above the grid's tools: the grid keeps its place. Not under the tutorial (it leads by itself), nor on a phone
        // lying down (the page is too short).
        // Nor on a short page over the keyboard that follows, open: both left the sound's settings one line.
        val feet = notes != null && showNotes && !com.pocketstudio.app.tuto.TutoHints.active &&
            !(follows && wanted && !floatFolded && screenHigh < SHORT_PAGE)
        val toHarmony = feet && harmonyBelow && (!landscape || screenHigh >= TALL_LANDSCAPE)
        // T18-18, V2-027: past that card (the sound's settings, on a phone lying down too), the same foot leads back to the
        // page's top. Both ways at once on a page the grid fills: it takes the finger's drags, nothing else shows the way up.
        val toTop = feet && farDown && (!harmonyBelow || screenHigh < SHORT_PAGE)
        if (toHarmony || toTop) Row(Modifier.fillMaxWidth().onSizeChanged { harmonyFoot = maxOf(footLeast, it.height.toFloat()) }, verticalAlignment = Alignment.CenterVertically) {
            if (toTop) androidx.compose.material3.TextButton(
                onClick = { scope.launch { notesScroll.animateScrollTo(0) } },
                modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("synth_to_top"),
            ) { Text(tr("Haut de la page") + " ↑", textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
            if (toHarmony) androidx.compose.material3.TextButton(
                // A page high: the card's top comes to the page's top.
                onClick = { scope.launch { harmonyRequester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, 1f, box[1] - box[0])) } },
                modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("synth_to_harmony"),
            ) { Text(tr("Gamme et accords") + " ↓", textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
        // Testers (lot « tuto 4 »): it opened by itself over the settings the tutorial rings; while the tutorial
        // runs, its panel has the bottom of the screen (the keyboard stays in « Clavier »).
        if (follows && !com.pocketstudio.app.tuto.TutoHints.active) {
            // Lot F49, SONS-36 (a small phone, a foldable between the app's bars): a page too short for the keyboard and
            // the settings both keeps the settings' room; the keyboard comes folded (its « Clavier » button), on a touch.
            val roomy = landscape || screenHigh - floatKeys - FLOAT_HEAD >= SETTINGS_ROOM
            // The next time the real keyboard is out of reach, the floating one returns open on a roomy page, folded on a
            // short one; folded by hand, it stays folded (C18T-04, V1-081: it opened again at each « Lecture »).
            LaunchedEffect(wanted, roomy) { if (!wanted) floatFolded = foldedByHand || !roomy }
            FloatingKeyboard(
                visible = wanted, folded = floatFolded, onFold = { floatFolded = it; foldedByHand = it },
                octave = octave, octaves = if (landscape || wide) 3 else 2, keysHeight = floatKeys, actions = actions, harmony = harmony,
                chordPads = chordPads, keyOn = keyOn, keyOff = keyOff,
                keyLayout = keyLayout, english = english,
            )
        }
        }
    }
}

/**
 * The track's sound under a short title saying it is the track's (the same for all its notes),
 * in one block whose visibility is followed.
 */
@Composable
private fun SoundArea(track: Modifier, content: @Composable () -> Unit) {
    // Round 2, n° 25: « Réglages du son » of the track's menu brings it into view (the synth's settings first when there).
    Column(track.spot(SOUND_AREA_SPOT), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            tr("Le son de la piste (le même pour toutes ses notes)"),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp).testTag("sound_area_title"),
        )
        content()
    }
}

/**
 * T17-58: [content]'s own Back (a sounds' folder closed) only while a part of it is on the screen: under the fold, a
 * Back closed a folder nobody saw and seemed dead.
 */
@Composable
private fun BackWhenSeen(content: @Composable () -> Unit) {
    var seen by remember { mutableStateOf(false) }
    val owner = androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner(enabled = seen)
    val least = with(LocalDensity.current) { 64.dp.toPx() }
    androidx.compose.runtime.CompositionLocalProvider(androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner provides owner) {
        Box(Modifier.onGloballyPositioned { c -> seen = c.size.height > 0 && c.boundsInWindow().height >= minOf(least, c.size.height * 0.5f) }) { content() }
    }
}

/**
 * The synth's own « Réglages du son » card is shown: the track plays that synth (C18-rythme-339: it stayed for a sample,
 * a real instrument or the 808, which it does not change), or will until its sound is loaded.
 */
private fun hasSettings(instrument: InstrumentUi?, tracks: TracksUi?): Boolean = instrument == null || when {
    instrument.current != null -> false
    instrument.synthEngine == InstrumentTrack.ENGINE_SAMPLED -> instrument.sampled.file == null
    instrument.synthEngine == InstrumentTrack.ENGINE_MULTI -> !multiLoaded(instrument, tracks)
    else -> instrument.synthEngine == InstrumentTrack.ENGINE_SYNTH
}

private fun multiLoaded(instrument: InstrumentUi, tracks: TracksUi?): Boolean {
    val pack = tracks?.tracks?.firstOrNull { it.id == tracks.selected }?.multi?.pack ?: return false
    // Its download or its reading still going on: the synth is heard meanwhile.
    val state = instrument.real?.items?.firstOrNull { it.entry.pack == pack }?.state
    return state == null || state == com.pocketstudio.app.instruments.RealState.Ready(loading = false)
}

/**
 * C18T-75 (C18-rythme-345): « Modul. » is heard on the track shown: its own sound or one of its layers is the synth or
 * Plaits (the engine's InstrumentTrack::setExpression gives it to them alone). A sample or a real instrument with
 * nothing chosen yet plays the synth.
 */
private fun modulates(instrument: InstrumentUi?, tracks: TracksUi?): Boolean {
    if (instrument == null) return true
    val track = tracks?.tracks?.firstOrNull { it.id == tracks.selected }
    val own = when {
        instrument.current != null -> false
        instrument.synthEngine == InstrumentTrack.ENGINE_SAMPLED -> instrument.sampled.file == null
        instrument.synthEngine == InstrumentTrack.ENGINE_MULTI -> track != null && track.multi.pack == null
        else -> instrument.synthEngine < InstrumentTrack.ENGINE_SAMPLED
    }
    return own || track?.layers.orEmpty().any { !it.mute && modulates(it.sound) }
}

private fun modulates(sound: LayerSound): Boolean = sound.instrument == null && when (sound.engine) {
    InstrumentTrack.ENGINE_SAMPLED -> sound.sampled.file == null
    InstrumentTrack.ENGINE_MULTI -> sound.multi.pack == null
    else -> sound.engine < InstrumentTrack.ENGINE_SAMPLED
}

/**
 * The track's sound, the same sections in the same order in Clavier and Notes, upright and lying
 * down: the instrument, its ready-made sounds, then the settings (the synth's own).
 */
@Composable
private fun SoundSections(
    patch: SynthPatch,
    actions: SynthActions,
    instrument: InstrumentUi?,
    browser: SoundBrowserUi?,
    advanced: Boolean,
    effects: com.pocketstudio.app.mixer.EffectsUi?,
    /** The Mode simple: the track's sound and « Changer le son » alone (null: every section). */
    simpleSound: TracksUi? = null,
    settingsModifier: Modifier = Modifier,
    trackKey: Any? = null,
    /** The synth's own settings are heard on this track ([hasSettings]). */
    settings: Boolean,
    glides: MutableMap<String, Float>,
    setAdvanced: (Boolean) -> Unit,
) {
    if (simpleSound != null) {
        SimpleSoundCard(simpleSound)
        return
    }
    instrument?.let { BackWhenSeen { InstrumentPanel(it, trackKey, glides) } }
    if (instrument?.current == null) {
        BackWhenSeen { PresetsCard(patch, actions, browser) }
        if (settings) SoundCard(patch, actions, advanced, setAdvanced, settingsModifier)
    }
    // The track's effects, right after its sound, in every mode.
    effects?.let { com.pocketstudio.app.mixer.EffectsCard(it) }
}

@Composable
private fun KeyboardCard(
    octave: Int,
    octaves: Int,
    height: Dp,
    actions: SynthActions,
    harmony: Harmony,
    chordKeys: Boolean,
    onChordKeys: (Boolean) -> Unit,
    keyOn: (Int, Float) -> Unit,
    keyOff: (Int) -> Unit,
    play: PlayUi? = null,
    playActions: PlayActions = PlayActions(),
    modulates: Boolean = true,
    chordPads: Boolean = false,
    onChordPads: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    keyLayout: KeyLayout = KeyLayout.TwoOctaves,
    onKeyLayout: (KeyLayout) -> Unit = {},
    english: Boolean = false,
    /** The Mode simple: the keys first (on a phone at 130 % they sat under the Guide's bar), the ways to play after them, no bend. */
    simple: Boolean = false,
    /** The Mode simple with big letters: the keys stand above the card (the card keeps its title, octave and chips). */
    keysAbove: Boolean = false,
    /** REV-38 (L25): what follows the keys themselves (the keyboard that follows reads them, not the whole card). */
    keysModifier: Modifier = Modifier,
    /** SONS-38 (F17): sets the song's key from the « Gamme » keys (null: not offered). */
    onHarmony: ((Harmony) -> Unit)? = null,
) {
    NeonCard(modifier = modifier) {
        // MISC-12: at 200 % the title and « Octave 4 » do not hold on one line: the octave goes under it, whole.
        // Taille 130 % on a phone: eleven dp short of one line. The second line would cost the keys 28 dp above the
        // thumb's bar: the selector is drawn tight there first.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val tight = maxWidth < TIGHT_OCTAVE
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
                SectionLabel(if (chordPads) tr("Pads d'accords") else tr("Clavier"), help = keyboardHelp(harmony, chordPads), foldKey = "Clavier")
                OctaveControl(octave, actions, tight)
            }
        }
        if (simple && !keysAbove) Box(keysModifier) {
            if (chordPads) ChordPads(harmony, 12 * (octave + 1), actions.noteOn, actions.noteOff, height = height)
            else PlayKeys(keyLayout, octave, octaves, harmony, english, keyOn, keyOff, height)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!chordPads) ChordChip(chordKeys, onChordKeys)
            ChordPadsChip(chordPads, onChordPads)
            if (simple) play?.let { LitPlayChips(it, playActions) }
        }
        if (!chordPads) {
            // Fewer, wider keys for the fingers and to learn: one octave named, or only the notes of the key.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                KeyLayoutChips(keyLayout, onKeyLayout, octaves)
            }
        }
        // C18T-04 (V1-061): the key's choice comes after the keys: above them, it pushed them off the page while recording.
        val chooser: @Composable () -> Unit = { if (!chordPads && keyLayout == KeyLayout.Scale && onHarmony != null) KeyChooser(harmony, english, onHarmony) }
        if (simple) {
            chooser()
            return@NeonCard
        }
        Box(keysModifier) {
            if (chordPads) ChordPads(harmony, 12 * (octave + 1), actions.noteOn, actions.noteOff, height = height)
            else PlayKeys(keyLayout, octave, octaves, harmony, english, keyOn, keyOff, height)
        }
        chooser()
        play?.let { PlayPanel(it, playActions, modulates = modulates) }
    }
}

/** The Mode simple's sound of the track: its name and one « Changer le son » (the same sheet as « Mes pistes »). */
@Composable
private fun SimpleSoundCard(tracks: TracksUi) {
    val t = tracks.tracks.firstOrNull { it.id == tracks.selected } ?: return
    NeonCard(modifier = Modifier.testTag("simple_sound")) {
        SectionLabel(tr("Le son"), foldKey = "Le son (mode simple)")
        // Audit ultra round 1, n° 36 (seat F a): the sound's own name (« Orgue »), not its kind (« Synthé ») once it is changed.
        Text(trackSoundName(t), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.testTag("simple_sound_name"))
        tracks.changeSound?.let { change ->
            androidx.compose.material3.Button(onClick = { change(t.id) }, modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 48.dp).testTag("simple_change_sound")) {
                Text(tr("Changer le son"))
            }
        }
    }
}

/**
 * A landscape screen at least this high keeps the whole sounds card and the keyboard's layouts: a
 * tablet lying down (an 8.7" Galaxy Tab A11 leaves about 470 dp under the bars), not a phone (about 330).
 */
internal val TALL_LANDSCAPE = 440.dp

/** From this font scale a phone's Mode simple Clavier puts the take's card and the keys first (tour 8, t4-26). */
internal const val BIG_LETTERS = 1.15f

/**
 * Tour 9 (F117, t9-05): the keyboard's « ? » says what the keys do (the one beside them was the take's, about
 * recording only): in the song's scale they cannot play a wrong note; else they try notes over the beat.
 */
internal fun keyboardHelp(harmony: Harmony, chordPads: Boolean): com.pocketstudio.ui.Help? = when {
    chordPads -> Glossary.CHORD
    harmony.lock && harmony.scale != com.pocketstudio.model.Scale.Off ->
        com.pocketstudio.ui.Help(tr("Clavier"), tr("Le clavier : joue, il reste dans la gamme du morceau : aucune fausse note possible."))
    else -> com.pocketstudio.ui.Help(tr("Clavier"), tr("Le clavier : joue pour essayer des notes par-dessus le rythme."))
}

/** From this width a screen held upright is a tablet's (an 8.7" one is 600 dp wide). */
internal val TABLET_WIDTH = 600.dp

/** Lying down, a keyboard at least this wide shows three octaves (narrower: two, keys still wide enough for a finger). */
private val LANDSCAPE_THREE_OCTAVES = 600.dp

/** T18-18, V2-134: the grid to be seen at a touch on « Notes » (half the page on a page shorter than twice this). */
private val GRID_SEEN = 200.dp

/** V2-134: on a page shorter than this, the grid asked for fills it, its tools above. */
private val SHORT_PAGE = 430.dp

/** V2-027: scrolled past this, the Notes page's top (its switch) is out of sight. */
private val TOP_AWAY = 120.dp

/** The fold of « Importer des notes » ([TranscribeCard]). */
private const val IMPORT_FOLD = "Importer des notes"

/** Something another screen asks this page to show, once per request (as the pads' [com.pocketstudio.app.rhythm.PadsInView]). */
internal class ShowOnce {
    var asked by androidx.compose.runtime.mutableIntStateOf(0)
        private set
    private var done = 0
    fun ask() { asked++ }
    fun take(): Boolean = (asked != done).also { done = asked }
}

/** T18-18, V2-132: a melody recorded on the keys: the keys in sight. */
internal val KeysInView = ShowOnce()

/** T18-18, V2-062: a melody sung or picked: « Importer des notes » in sight. */
internal val NotesImportInView = ShowOnce()

/**
 * SONS-38 (F17): the key the « Gamme » keys play, set right there (its root, then its scale): the
 * same harmony as « Gamme et accords » in Notes, so the chords and the notes' grid follow it. A root
 * picked without a scale gives its major (the keys always play a key).
 */
@Composable
private fun KeyChooser(harmony: Harmony, english: Boolean, onHarmony: (Harmony) -> Unit) {
    val colors = chipColors()
    Text(tr("Tonique"), style = MaterialTheme.typography.bodySmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (0..11).forEach { i ->
            FilterChip(selected = harmony.scale != Scale.Off && harmony.root == i,
                onClick = { onHarmony(harmony.copy(root = i, scale = if (harmony.scale == Scale.Off) Scale.Major else harmony.scale)) },
                label = { Text(com.pocketstudio.model.NoteNames.key(i, english)) }, colors = colors, modifier = Modifier.testTag("key_root_$i"))
        }
    }
    Text(tr("Gamme"), style = MaterialTheme.typography.bodySmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Scale.entries.filter { it != Scale.Off }.forEach { sc ->
            FilterChip(selected = harmony.scale == sc, onClick = { onHarmony(harmony.copy(scale = sc)) },
                label = { Text(scaleName(sc)) }, colors = colors, modifier = Modifier.testTag("key_scale_${sc.name}"))
        }
        // Lot C18T-48 (V1-005): these keys play the scale alone, the other keyboards only once it is locked.
        if (harmony.scale != Scale.Off) FilterChip(selected = harmony.lock, onClick = { onHarmony(harmony.copy(lock = !harmony.lock)) },
            label = { Text(tr("Verrouiller la gamme")) }, colors = colors, modifier = Modifier.testTag("key_lock"),
            leadingIcon = { androidx.compose.material3.Icon(if (harmony.lock) Icons.Filled.Lock else Icons.Filled.LockOpen, contentDescription = null) })
    }
    // T18-18, V2-057: said here too, as in « Gamme et accords ».
    if (harmony.scale != Scale.Off) Text(
        tr("Changer de gamme ne déplace pas les notes déjà posées."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("key_scale_keeps_notes"),
    )
    if (harmony.scale != Scale.Off && !harmony.lock) Text(
        tr("Verrou éteint : sur les autres claviers, toutes les notes jouent."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
    )
}

/** 2 octaves / 1 octave / Gamme: the keyboard's layouts; the full piano says how many octaves it shows. */
@Composable
private fun KeyLayoutChips(keyLayout: KeyLayout, onKeyLayout: (KeyLayout) -> Unit, wideOctaves: Int) {
    KeyLayout.entries.forEach { l ->
        FilterChip(selected = keyLayout == l, onClick = { onKeyLayout(l) }, label = { Text(l.label(wideOctaves)) }, colors = chipColors(),
            modifier = Modifier.testTag("key_layout_${l.name}"))
    }
}

@Composable
private fun ChordPadsChip(on: Boolean, onChange: (Boolean) -> Unit) {
    FilterChip(selected = on, onClick = { onChange(!on) }, label = { Text(tr("Pads d'accords")) }, colors = chipColors(),
        modifier = Modifier.testTag("chord_pads_switch"))
}

@Composable
private fun ChordChip(on: Boolean, onChange: (Boolean) -> Unit) {
    FilterChip(selected = on, onClick = { onChange(!on) }, label = { Text(tr("Accords")) }, colors = chipColors(),
        modifier = Modifier.testTag("chord_keys"))
}

@Composable
private fun PresetsCard(patch: SynthPatch, actions: SynthActions, browser: SoundBrowserUi?) {
    NeonCard {
        SectionLabel(tr("Sons prêts à jouer"), foldKey = "Sons prêts à jouer")
        if (browser != null) SoundBrowser(steadyFamily(browser))
        // Chips go to a second line rather than squeeze (« Pluck » cut in two on a narrow screen).
        else androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { PresetChips(patch, actions) }
    }
}

/** V2-334: the [pages] at their top when the track chosen is one that was just added; choosing or renaming a track leaves them where they are. */
@Composable
private fun TopForAddedTrack(tracks: TracksUi?, vararg pages: androidx.compose.foundation.ScrollState) {
    val ids = tracks?.tracks.orEmpty().map { it.id }
    val selected = tracks?.selected
    var known by rememberSaveable { mutableStateOf(ids) }
    LaunchedEffect(ids, selected) {
        if (selected in ids && selected !in known) pages.forEach { it.scrollTo(0) }
        known = ids
    }
}

/**
 * SYNTH-6 (SONS-35): a slider moved makes the sound none of the presets: the browser then stays on the family it
 * showed (it opened the track's, changed height, and the sliders under it jumped away from the finger).
 */
@Composable
internal fun steadyFamily(ui: SoundBrowserUi): SoundBrowserUi {
    // Keyed by the track and its family (N-76b-1: two tracks of one family are two): another track starts afresh (never the folder left open for the previous one).
    // [0] the family of the last preset shown, [1] the last favorite shown (RESTES-3: « Favoris » stays open too).
    val last = androidx.compose.runtime.remember(ui.family, ui.owner) { arrayOfNulls<String>(2) } // a plain box: written while composing, read alone
    val preset = ui.sounds.firstOrNull { it.name == ui.current }
    val favorite = ui.favorites.firstOrNull { it.name == ui.current }
    if (preset != null) { last[0] = preset.category; last[1] = null }
    if (favorite != null) { last[0] = null; last[1] = favorite.name }
    if (ui.current != null && (preset != null || favorite != null)) return ui
    // The favorite it came from stays the one marked: the list keeps « Favoris » open and its height.
    val kept = last[1]?.takeIf { n -> ui.favorites.any { it.name == n } }
    val keep = last[0]
    if (kept == null && (keep == null || keep == ui.family)) return ui
    return SoundBrowserUi(
        ui.categories, ui.sounds, ui.favorites, ui.current ?: kept, ui.pick, ui.pickFavorite, ui.deleteFavorite, ui.random, ui.save,
        ui.tag, ui.describe, ui.extras, family = keep ?: ui.family, saveNamed = ui.saveNamed, nextName = ui.nextName, keptAs = ui.keptAs,
        rename = ui.rename, owner = ui.owner,
    )
}

/** The track's sound on the synth screen ([SoundArea]), as a spot. */
/** How long « Annuler » stays in « Vider »'s place (T12-32). */
internal const val UNDO_CLEAR_MS = 8_000L

const val SOUND_AREA_SPOT = "sound_area"

/** The keyboard that follows besides its keys: its handle, its title row and its paddings. */
private val FLOAT_HEAD = 80.dp

/** Lot F49, SONS-36: the page's least room left to the sound's settings when the keyboard that follows opens by itself. */
private val SETTINGS_ROOM = 300.dp

/** « Régler le son de la piste ↓ » at the top of the notes page, as a spot (a tutorial step on the track's sound reveals it). */
const val SOUND_BUTTON_SPOT = "synth_to_sound"

/**
 * Audit ultra round 2, n° 27 (seat B c, a foldable): the piano roll is on the screen. On a big screen the
 * top bar has every button of the thumb's bar: that one then gives the grid its room.
 */
object NotesView {
    var shown by mutableStateOf(false)
}

@Composable
internal fun SoundCard(patch: SynthPatch, actions: SynthActions, advanced: Boolean, setAdvanced: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    // A knob the tutorial names among the advanced ones (« Glissé entre les notes »): they unfold.
    val asked = com.pocketstudio.app.tuto.TutoHints.knobs
    androidx.compose.runtime.LaunchedEffect(asked) { if (ADVANCED.any { it.first in asked }) setAdvanced(true) }
    // The tutorial's « Je le fais » on a sound's settings (« Coupure »…) rings this card.
    NeonCard(modifier = modifier.spot(com.pocketstudio.app.ui.SYNTH_SETTINGS_SPOT)) {
        SectionLabel(tr("Réglages du son"), foldKey = "Réglages du son")
        Text(tr("Forme d'onde"), style = MaterialTheme.typography.bodyMedium)
        ChoiceRow(WAVES, patch.get(SynthPatch.OSC1_WAVE), waves = true) { v ->
            actions.setParam(SynthPatch.OSC1_WAVE, v)
            actions.setParam(SynthPatch.OSC2_WAVE, v)
        }
        // Two or three columns of sliders when the card is wide (tablet), one under the other on a phone.
        com.pocketstudio.ui.AdaptiveColumns(EASY.map { (index, label) ->
            @Composable {
                if (index == SynthPatch.UNISON) {
                    ParamSlider(label, patch.get(index), Glossary.UNISON, com.pocketstudio.app.ui.voicesLabel(1 + (patch.get(index) * 6).roundToInt()), knob(actions, index), index) { actions.setParam(index, it) }
                } else {
                    ParamSlider(label, patch.get(index), shown = synthUnit(index, patch.get(index)), automate = knob(actions, index), index = index) { actions.setParam(index, it) }
                }
            }
        }, minCellWidth = 260.dp, maxColumns = 3)
        TextButton(onClick = { setAdvanced(!advanced) }) {
            Icon(if (advanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
            Text(if (advanced) tr("Masquer les réglages avancés") else tr("Réglages avancés"))
        }
        AnimatedVisibility(visible = advanced) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("Oscillateur 2"), style = MaterialTheme.typography.bodyMedium)
                ChoiceRow(WAVES, patch.get(SynthPatch.OSC2_WAVE), waves = true) { actions.setParam(SynthPatch.OSC2_WAVE, it) }
                ChoiceRow(listOf(0f to tr("Octave −1"), 0.5f to tr("Même octave"), 1f to tr("Octave +1")), patch.get(SynthPatch.OSC2_OCTAVE)) {
                    actions.setParam(SynthPatch.OSC2_OCTAVE, it)
                }
                Text(tr("Type de filtre"), style = MaterialTheme.typography.bodyMedium)
                ChoiceRow(FILTERS, patch.get(SynthPatch.FILTER_TYPE)) { actions.setParam(SynthPatch.FILTER_TYPE, it) }
                com.pocketstudio.ui.AdaptiveColumns(
                    ADVANCED.map { (index, label) -> @Composable { ParamSlider(label, patch.get(index), shown = synthUnit(index, patch.get(index)), automate = knob(actions, index), index = index) { actions.setParam(index, it) } } },
                    minCellWidth = 260.dp, maxColumns = 3, spacing = 4.dp,
                )
            }
        }
    }
}

@Composable
private fun ModeSwitch(
    showNotes: Boolean, tracks: TracksUi?, modifier: Modifier = Modifier.fillMaxWidth(),
    /** « Vider » pushed to the row's end (false: right after the chips, the row's other controls after it). */
    fill: Boolean = true,
    /** The notes shown (the selected track's, in the scene shown): what « Annuler » puts back after « Vider ». */
    notes: NotesUi? = null,
    onChange: (Boolean) -> Unit,
) {
    // Audit ultra round 12, T12-32 (seat Ba: « Leeren » emptied 8 notes, nothing asked): « Vider » still empties at once
    // (ClearTrackTest), then gives its place to « Annuler » a few seconds, for that very track.
    // Kept with the track and the scene it came from; offered only while that track there is still empty (new notes
    // drawn, another scene shown: no « Annuler » that would write over them).
    var undo by remember { mutableStateOf<Triple<Int, String, NoteClip>?>(null) }
    LaunchedEffect(undo) { if (undo != null) { kotlinx.coroutines.delay(UNDO_CLEAR_MS); undo = null } }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        FilterChip(selected = !showNotes, onClick = { onChange(false) }, label = { Text(tr("Clavier")) }, colors = chipColors(),
            modifier = Modifier.testTag("mode_keyboard"))
        FilterChip(selected = showNotes, onClick = { onChange(true) }, label = { Text(tr("Notes")) }, colors = chipColors(),
            modifier = Modifier.spot("mode_notes", tr("Les notes")).testTag("mode_notes"))
        // Empties this track in the scene shown, in one touch (Annuler brings it back): to take the
        // synth out of a copied scene, or start again after trying sounds.
        val clear = tracks?.clear
        val back = undo?.takeIf {
            it.first == tracks?.selected && it.second == tracks?.scene && notes != null && notes.clip.notes.isEmpty()
        }
        if (clear != null && back != null && notes != null) {
            if (fill) androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            TextButton(
                onClick = { notes.actions.replaceClip(back.third, null); undo = null },
                modifier = Modifier.testTag("track_clear_undo"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                com.pocketstudio.ui.WholeWordsText(" " + tr("Annuler"), maxLines = 1, minScale = 0.5f)
            }
        } else if (clear != null) {
            if (fill) androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            TextButton(
                onClick = {
                    notes?.clip?.takeIf { it.notes.isNotEmpty() }?.let { undo = Triple(tracks.selected, tracks.scene, it) }
                    clear(tracks.selected)
                },
                enabled = tracks.hasNotes(tracks.selected),
                modifier = Modifier.testTag("track_clear_button")
                    .semantics { contentDescription = tr("Vider cette piste dans la partie %s", tracks.scene) },
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                // Tour 5, lot « langues » (German at 200 %: « Le / er / en » down the keyboard's side): one line, smaller, whole.
                com.pocketstudio.ui.WholeWordsText(" " + tr("Vider"), maxLines = 1, minScale = 0.5f)
            }
        }
    }
}

/** Under this width, the keyboard's card draws its octave selector tight (a phone at Taille 130 %: 261 dp). */
private val TIGHT_OCTAVE = 290.dp

@Composable
internal fun OctaveControl(octave: Int, actions: SynthActions, tight: Boolean = false) {
    // − Octave 4 + in one dark capsule, like a hardware selector. The number follows Réglages ›
    // Notation: the keyboard starting on middle C is "Octave 3" in Do Ré Mi, "Octave 4" in C D E.
    val english = SettingsStore.state.collectAsState().value.englishNotes
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.25f)),
        verticalAlignment = Alignment.CenterVertically,
        // Tight: the word goes over the empty edge of − and + (15 dp around each sign), which stay 48 dp to the finger.
        horizontalArrangement = Arrangement.spacedBy(if (tight) (-8).dp else 0.dp),
    ) {
        IconButton(onClick = { actions.shiftOctave(-1) }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Octave plus bas"), modifier = Modifier.size(18.dp))
        }
        Text(tr("Octave %d", NoteNames.keyboardOctave(octave, english)), style = MonoStyle, color = Neon.Cyan, maxLines = 1, softWrap = false)
        IconButton(onClick = { actions.shiftOctave(1) }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Add, contentDescription = tr("Octave plus haut"), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun PresetChips(patch: SynthPatch, actions: SynthActions) {
    SynthPatch.PRESETS.forEach { (name, preset) ->
        FilterChip(
            selected = patch.sanitized() == preset.sanitized(),
            onClick = { actions.applyPreset(preset) },
            label = { Text(tr(name)) },
            colors = chipColors(),
            modifier = Modifier.testTag("preset_$name"),
        )
    }
}

@Composable
private fun chipColors() = pillColors()

/** Picks the option whose stored value is closest to [current]. */
@Composable
private fun ChoiceRow(options: List<Pair<Float, String>>, current: Float, waves: Boolean = false, onPick: (Float) -> Unit) {
    val selected = options.minBy { kotlin.math.abs(it.first - current) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected, onClick = { onPick(option.first) }, label = { Text(option.second, maxLines = 1, softWrap = false) }, colors = chipColors(),
                // The wave's drawing beside its word (decorative: TalkBack reads the word).
                leadingIcon = if (waves) { { com.pocketstudio.ui.WaveGlyph(com.pocketstudio.ui.WaveShape.ofSynth(option.first), tint = if (option == selected) Neon.OnAccent else Neon.TextSecondary) } } else null,
            )
        }
    }
}

/** Phase 37: knob [index]'s « Automatiser », when the synth's knobs can be automated ([AutoTarget.SYNTH_PARAMS]). */
private fun knob(actions: SynthActions, index: Int): Pair<Int, () -> Unit>? =
    actions.automate?.takeIf { index in com.pocketstudio.model.AutoTarget.SYNTH_PARAMS }?.let { a -> index to { a(index) } }

@Composable
private fun ParamSlider(
    label: String, value: Float, help: Help? = null, shown: String? = null, automate: Pair<Int, () -> Unit>? = null,
    /** The synth parameter (the tutorial's ring); -1: none. */
    index: Int = -1, onChange: (Float) -> Unit,
) {
    // Testers (lot « tuto 4 »): the knob the tutorial's step names, dashed and ringed by « Je le fais ».
    if (index >= 0 && index in com.pocketstudio.app.tuto.TutoHints.knobs) {
        // Tour 9, T22: the step's other knobs kept in sight with this one by a reveal.
        val others = com.pocketstudio.app.tuto.TutoHints.knobs.filter { it != index }.map { "synth_knob_$it" }
        Column(Modifier.fillMaxWidth().spot("synth_knob_$index", revealFrom = others).then(com.pocketstudio.app.tuto.tutoDashed()).padding(6.dp).testTag("tuto_knob_$index")) {
            ParamSliderBody(label, value, help, shown, automate, onChange)
        }
    } else ParamSliderBody(label, value, help, shown, automate, onChange)
}

@Composable
private fun ParamSliderBody(label: String, value: Float, help: Help?, shown: String?, automate: Pair<Int, () -> Unit>?, onChange: (Float) -> Unit) {
    // A long press on the name: « Automatiser » (phase 37).
    AutomatableKnob(automate?.second, "knob_${automate?.first ?: label}", Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            if (help != null) HelpDot(help)
            Box(Modifier.weight(1f))
            // Audit ultra round 2, n° 25 (seat B c): « Résonance 35 » beside « Coupure 265 Hz »: a knob without a unit says « 35 % ».
            Text(shown ?: com.pocketstudio.model.i18n.percent((value * 100).roundToInt()), style = MonoStyle, color = Neon.Cyan)
        }
    }
    ProSlider(value = value, onValueChange = onChange, label = label, valueText = shown ?: com.pocketstudio.model.i18n.percent((value * 100).roundToInt()))
}

/**
 * Audit ultra round 1, n° 35 (seat D c: « valeurs 0 à 100 sans unité »): a synth knob's value in the engine's own
 * units (engine/src/main/cpp/core/Synth.cpp): the cutoff in Hz (20 Hz × 900^v), the envelopes' times in ms or s
 * (1 ms × 5000^v), the glide in s (0,5 × v²); null for a knob without a unit (shown in %).
 */
internal fun synthUnit(index: Int, v: Float): String? {
    fun seconds(s: Float): String = if (s < 1f) tr("%d ms", (s * 1000f).roundToInt().coerceAtLeast(1))
        else tr("%s s", String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", s))
    return when (index) {
        SynthPatch.CUTOFF -> {
            val hz = 20f * Math.pow(900.0, v.toDouble()).toFloat()
            if (hz >= 1000f) tr("%s kHz", String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", hz / 1000f)) else tr("%d Hz", hz.roundToInt())
        }
        SynthPatch.A_ATTACK, SynthPatch.A_DECAY, SynthPatch.A_RELEASE, SynthPatch.F_ATTACK, SynthPatch.F_DECAY, SynthPatch.F_RELEASE ->
            seconds(0.001f * Math.pow(5000.0, v.toDouble()).toFloat())
        SynthPatch.GLIDE -> if (v <= 0f) tr("Aucun") else seconds(0.5f * v * v)
        else -> null
    }
}

private val BLACK_KEY_AFTER_WHITE = setOf(0, 1, 3, 4, 5)  // C# D# F# G# A# sit after C D F G A
private val WHITE_OFFSETS = listOf(0, 2, 4, 5, 7, 9, 11)

/** Multi-touch piano keyboard: every key handles its own finger. */
@Composable
fun Keyboard(
    firstNote: Int,
    octaves: Int,
    /** Note and velocity: softer near the top of the key, louder at its tip. */
    onNoteOn: (Int, Float) -> Unit,
    onNoteOff: (Int) -> Unit,
    height: Dp = 150.dp,
    harmony: Harmony = Harmony(),
    /** Test tags: several keyboards can be on screen (the floating one). */
    tag: String = "keyboard",
    keyTag: String = "key",
    /** One more white key: the octave ends on its Do, as a scale is sung (Do to Do). */
    topC: Boolean = false,
    /** The name written at the bottom of a white key, if any. */
    label: (Int) -> String? = { null },
) = com.pocketstudio.ui.LeftToRight {
    val whiteCount = 7 * octaves + if (topC) 1 else 0
    BoxWithConstraints(Modifier.fillMaxWidth().height(height).testTag(tag)) {
        val whiteWidth = maxWidth / whiteCount
        // C18T-04 (V1-151): from the height really given (the Live's panel squeezes the 150 dp asked), and never down to
        // the names at the bottom of the white keys.
        val nameRoom = if (label(firstNote) == null) 0.dp else with(androidx.compose.ui.platform.LocalDensity.current) { MaterialTheme.typography.labelMedium.lineHeight.toDp() } + 10.dp
        val blackHeight = minOf(maxHeight * 0.61f, (maxHeight - nameRoom).coerceAtLeast(maxHeight * 0.4f))
        Row(Modifier.fillMaxSize()) {
            for (w in 0 until whiteCount) {
                val note = firstNote + 12 * (w / 7) + WHITE_OFFSETS[w % 7]
                Key(note, isBlack = false, Modifier.width(whiteWidth).fillMaxHeight(), onNoteOn, onNoteOff, harmony, keyTag, label(note))
            }
        }
        for (w in 0 until whiteCount) {
            if (w % 7 !in BLACK_KEY_AFTER_WHITE || w == whiteCount - 1) continue
            val note = firstNote + 12 * (w / 7) + WHITE_OFFSETS[w % 7] + 1
            Key(
                note,
                isBlack = true,
                Modifier.offset(x = whiteWidth * (w + 1) - whiteWidth * 0.32f).width(whiteWidth * 0.64f).height(blackHeight),
                onNoteOn,
                onNoteOff,
                harmony,
                keyTag,
            )
        }
    }
}

@Composable
private fun Key(
    note: Int,
    isBlack: Boolean,
    modifier: Modifier,
    onNoteOn: (Int, Float) -> Unit,
    onNoteOff: (Int) -> Unit,
    harmony: Harmony = Harmony(),
    keyTag: String = "key",
    label: String? = null,
) {
    var down by remember { mutableStateOf(false) }
    // C18T-04 (C18-live-26, C18-notes-01): the gesture outlives a change of track or of « Accords »: read at each touch.
    val playOn by androidx.compose.runtime.rememberUpdatedState(onNoteOn)
    val playOff by androidx.compose.runtime.rememberUpdatedState(onNoteOff)
    val outside = harmony.scale != Scale.Off && !harmony.inScale(note)
    // Scale locked: the keys out of the scale are dark and silent (no wrong note possible).
    val locked = outside && harmony.lock
    val color = when {
        down -> Neon.Cyan
        locked -> if (isBlack) Color(0xFF0E0F11) else Color(0xFF5A5E66)
        isBlack && outside -> Color(0xFF15171A)
        isBlack -> Color(0xFF1C1F24)
        outside -> Color(0xFF9EA2AA)  // out of the scale: greyed, still playable
        // The root in pale accent, as on the scale keys.
        Math.floorMod(note - harmony.root, 12) == 0 && harmony.scale != Scale.Off -> lerp(Neon.Cyan, Color.White, 0.55f)
        else -> Color(0xFFF7F7F3)
    }
    // Keys in relief: lit from above, a darker lip at the bottom; the pressed one glows.
    val shape = RoundedCornerShape(bottomStart = if (isBlack) 5.dp else 7.dp, bottomEnd = if (isBlack) 5.dp else 7.dp)
    val face = if (down) {
        Brush.verticalGradient(listOf(lerp(color, Color.White, 0.35f), color))
    } else if (isBlack) {
        Brush.verticalGradient(0f to lerp(color, Color.White, 0.12f), 0.85f to color, 1f to lerp(color, Color.White, 0.18f))
    } else {
        Brush.verticalGradient(0f to lerp(color, Color.Black, 0.06f), 0.9f to color, 1f to lerp(color, Color.Black, 0.18f))
    }
    Box(
        modifier
            .padding(horizontal = if (isBlack) 0.dp else 1.dp)
            .then(if (down) Modifier.shadow(12.dp, shape, ambientColor = Neon.Cyan, spotColor = Neon.Cyan) else if (isBlack) Modifier.shadow(4.dp, shape) else Modifier)
            .clip(shape)
            .background(face)
            .border(1.dp, if (isBlack) Color.Black.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.22f), shape)
            // SEA-19: the octave said is counted as the selector counts it (« Octave 3 » plays « Do 3 »).
            .playable(com.pocketstudio.app.settings.observedSettings().englishNotes.let { en -> keyedNote(note, en, harmony) + " " + com.pocketstudio.model.NoteNames.octave(note, en) }, enabled = !locked, start = { onNoteOn(note, 0.8f) }, stop = { onNoteOff(note) })
            .pointerInput(note, locked) {
                if (locked) return@pointerInput
                detectTapGestures(onPress = { at ->
                    down = true
                    // Let go on what played it, whatever changed meanwhile: no stuck note.
                    val release = playOff
                    playOn(note, (0.35f + 0.65f * at.y / size.height).coerceIn(0.2f, 1f))
                    try {
                        tryAwaitRelease()
                    } finally {
                        // Also when the gesture is cancelled (octave change, tab switch): no stuck note.
                        down = false
                        release(note)
                    }
                })
            }
            .testTag("${keyTag}_$note"),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (label != null) {
            // Big letters (200 %) on a narrow key: the name shrinks to the key's width rather than be cut.
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                val base = MaterialTheme.typography.labelMedium
                val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                val room = constraints.maxWidth
                val style = remember(label, room, base) {
                    var size = base.fontSize
                    var st = base
                    while (size.value > 6f && measurer.measure(label, st, maxLines = 1, softWrap = false).size.width > room) {
                        size = (size.value * 0.9f).sp
                        st = base.copy(fontSize = size, lineHeight = size * 1.2f)
                    }
                    st
                }
                Text(
                    label, style = style, maxLines = 1, softWrap = false,
                    color = if (down) Neon.OnAccent else Color(0xFF5B6068), modifier = Modifier.padding(bottom = 6.dp),
                )
            }
        }
    }
}

/** The note grid's height in Notes mode, from the page's box ([maxHeight]). */
internal fun notesRollHeight(maxHeight: androidx.compose.ui.unit.Dp, landscape: Boolean, tabletUpright: Boolean, tuto: Boolean): androidx.compose.ui.unit.Dp =
    when {
        // Audit final (09): lying down, the grid takes the height (the tools above scroll away).
        landscape -> (maxHeight - 64.dp).coerceAtLeast(160.dp)
        // Room left for the keyboard under it (once the tools above are scrolled away)…
        // Audit ultra round 2, n° 27 (seat B c, a foldable opened: 300 dp of grid, about 450 px of 1243): … when both
        // fit; else the grid takes the screen as lying down (the keyboard under it, a scroll away).
        // SYNTH-6 (SONS-40, after L03): the keyboard under it only when the grid keeps 16 rows of 28 dp (300 dp left 10).
        tabletUpright -> if (maxHeight - 480.dp >= 448.dp) (maxHeight - 480.dp).coerceAtMost(640.dp) else (maxHeight - 64.dp).coerceAtLeast(300.dp)
        // Audit ultra round 12, T12-18: a phone's 380 dp at most, never taller than the page's box (130 % with the
        // Guide's bar under it: about 220 dp), the roll's tools row a short scroll above it. Not during the tutorial:
        // its panel brings the roll up and frames the dotted notes in 380 dp (Tour6TutoFlechesRollTest, 130 %).
        tuto -> 380.dp
        // SYNTH-6 (SONS-40, « rouleau très petit, notes hors vue »): a tall phone's grid grows with the screen (380 dp:
        // 19 rows, a bass's notes out of sight), 200 dp kept for the floating keyboard, 600 dp at most; still never
        // taller than the page's box (T12-18).
        else -> minOf((maxHeight - 200.dp).coerceIn(380.dp, 600.dp), maxHeight - 48.dp).coerceAtLeast(160.dp)
    }
