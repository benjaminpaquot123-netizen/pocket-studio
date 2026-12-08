package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * « Scénarios »: each scenario's oracle on a made-up studio (the gestures change a project in memory
 * and, when the studio saves, on its « disk »), healthy then with one fault at a time; then the
 * report (scenarios.json, resume.md) read from a made-up logbook.
 */
class ScenariosTest {
    @get:Rule
    val tmp = TemporaryFolder()

    /** A studio as the robot sees it: the tags of the screen it is on, and what a touch changes. */
    private class Studio : JourneyDriver, Sonde, Appli {
        var parties = 4
        var effets = listOf(listOf("PUMP", "EQ", "COMP", "DRIVE"), listOf("PUMP"), emptyList(), emptyList())
        var disque: ProjetVu.Disque? = null
        var where = "studio"
        var tab = "Structure"
        var sheet = ""
        /** The part sheet asks « Retirer la partie du morceau » (CS-7). */
        var removing = false
        var picker = false
        var playing = false
        var xruns = 0
        val touched = ArrayList<String>()

        // The faults.
        var saves = true
        var listed = true
        var breakAdds = true
        /** Touches on an action (an effect chip, a part's button) that the phone loses (report 0.22.1-3). */
        var lostTouches = 0
        /** v21: the touch on « Ajouter un effet » opened the song's rename bar instead, this many times (no effect picker). */
        var renameOnFxAdd = 0
        var renameBar = false
        /** v21: the song ends after this many readings and the transport stops (null: never), unless « Boucler la partie » is on. */
        var songEndsAfter: Int? = null
        var songReads = 0
        var loop = false
        var loopShown = true
        /** The song's length the robot reads (s; 0: not read). */
        var dureeS = 0.0
        /** Touches on a part's button that close its sheet and do nothing (report 0.22.1-6: the button gone, no second try). */
        var closingLosses = 0
        /** The Mix left scrolled down on its export card (report 0.22.1-5): no strip's « ⋯ » on screen, a touch on « Mix » again does nothing. */
        var exportShown = false
        /** v11: « Mix » touched again on the Mix left it on its export card (fixed since: it goes back to the top). */
        var retapKeepsExport = false
        /** The app's journal (AppLog), and whether a part removed writes its line there; [journalOff]: the line's numbers that far off. */
        val journal = StringBuilder()
        var journalLogs = true
        var journalOff = 0
        /** Opening the tempo's sheet nudges the tempo (a curious look must change nothing). */
        var lookNudges = false
        var chipShown = true
        var liveSound = true
        /** The peaks the engine reads in turn while it sounds (a pad's attack starts low), then [level]. */
        val peaks = ArrayDeque<Float>()
        var level = 0.5f
        /** The engine reads NaN while it plays. */
        var nan = false
        /** The engine stops by itself after this many readings while the Live plays (tour 9, C2); null: never. */
        var liveStopsAfter: Int? = null
        private var liveReads = 0
        var liveStops = true
        var reopens = "p1"
        var dropouts = false
        var tempoMoves = true
        var mutes = true
        var undoShown = true
        /** Report 0.22.1: on a narrow phone ↷ (and in Mode simple ↶ too) lives in the thumb's bar, not in the top bar. */
        var redoAtThumb = false
        var undoAtThumb = false
        /** Report 0.22.1, Pro: ↶ and ↷ always shown, greyed while there is nothing to undo or redo; a greyed one takes no touch. */
        var greyedShown = false
        val greyedTaps = ArrayList<String>()
        /** The bar redraws a few frames after the project changed: ↶/↷ stay greyed for this many looks. */
        var greyLag = 0
        private var stale = 0
        var undoWorks = true
        var pads = true
        var copies = true
        var renames = true
        var deletes = true
        var stopsBehind = false
        var canLeave = true

        var tempo = 120.0
        var muets = List(4) { false }
        var solos = List(4) { false }
        var volumes = List(4) { 0.8f }
        var pans = List(4) { 0f }
        var sliders = true
        var livePads = 4
        /** The Live grid tags its cells by track and row: here the drums of each row. */
        fun padTags() = List(livePads) { "live_pad_drums_$it" }
        val others = LinkedHashMap<String, ProjetVu.Disque>()
        var menu: String? = null
        var renaming: String? = null
        var typed = ""
        var behind = false
        var montee = 0
        private val undo = ArrayList<Triple<Int, List<List<String>>, Int>>()
        private val redo = ArrayList<Triple<Int, List<List<String>>, Int>>()

        private var id = "p1"

        private fun save() {
            if (saves) disque = ProjetVu.Disque("Mon morceau", parties, effets, tempo, muets, solos, volumes, pans, montee)
        }

        private fun change(work: () -> Unit) {
            stale = greyLag
            undo += Triple(parties, effets, montee)
            redo.clear()
            work()
            save()
        }

        private fun back(from: ArrayList<Triple<Int, List<List<String>>, Int>>, to: ArrayList<Triple<Int, List<List<String>>, Int>>) {
            if (!undoWorks || from.isEmpty()) return
            stale = greyLag
            to += Triple(parties, effets, montee)
            val (p, e, m) = from.removeAt(from.size - 1)
            parties = p; effets = e; montee = m
            save()
        }

        init { save() }

        private fun screen(): Set<String> = buildSet {
            when (where) {
                "projects" -> {
                    add("projects"); add("projects_back"); if (listed) add("project_p1")
                    (listOf(id) + others.keys).forEach { add("project_menu_$it") }
                    menu?.let { addAll(listOf("texte:Dupliquer", "texte:Renommer", "project_delete_$it")) }
                    if (renaming != null) addAll(listOf("project_name_field", "project_rename_ok"))
                }
                "launch" -> { add("launch"); add("launch_continue") }
                else -> {
                    addAll(listOf("space_bar", "tab_Mix", "tab_Live", "tab_Structure"))
                    if (renameBar) addAll(listOf("rename_project_bar", "rename_project_cancel"))
                    if (loopShown && tab != "Live") add("top_loop_part")
                    if (tab != "Live") addAll(listOf("top_projects", "thumb_play"))
                    if (undoShown) add(if (undoAtThumb) "thumb_undo" else "top_undo")
                    if (undoShown && (greyedShown || redo.isNotEmpty())) add(if (redoAtThumb || undoAtThumb) "thumb_redo" else "top_redo")
                    when (tab) {
                        "Mix" -> {
                            add("mixer")
                            add("export_what_Loop")
                            if (exportShown) addAll(listOf("export_format_Wav", "export_target", "export_fade_None"))
                            else repeat(4) { add("strip_more_$it") }
                            if (sheet.startsWith("strip")) {
                                val ch = sheet.removePrefix("strip").toInt()
                                addAll(listOf("strip_sheet", "strip_sheet_close", "fx_add_$ch", "sheet_mute_$ch", "sheet_solo_$ch", "sheet_volume_$ch", "sheet_pan_$ch"))
                                if (chipShown) effets[ch].indices.forEach { add("fx_chip_${ch}_$it") }
                                if (picker) { add("fx_picker_$ch"); com.pocketstudio.model.EffectType.entries.forEach { add("fx_pick_${ch}_${it.name}") } }
                            }
                        }
                        "Live" -> { addAll(listOf("live_screen", "live_play", "live_stop_all")); if (pads) addAll(padTags()) }
                        else -> {
                            add("top_tempo"); add("structure_parts")
                            if (sheet == "tempo") addAll(listOf("tempo_sheet", "tempo_plus", "tempo_minus", "tempo_half", "tempo_double", "tempo_close"))
                            repeat(parties) { add("part_menu_$it") }
                            if (sheet == "part") addAll(listOf("part_sheet", "part_break_4", "part_buildup_4", "part_ending", "part_insert_1", "part_remove_1", "part_duplicate_1"))
                            // CS-7: « Retirer » asks first, the sheet's own confirmation.
                            if (sheet == "part" && removing) add("part_remove_confirm_1")
                        }
                    }
                }
            }
        }

        override fun count(tag: String, merged: Boolean) = if (tag in screen()) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 5))
        override fun tags(pattern: Regex) = screen().filter { pattern.matches(it) }

        private val UNDO_REDO = setOf("top_undo", "thumb_undo", "top_redo", "thumb_redo")

        override fun enabled(tag: String) = when (tag) {
            "top_undo", "thumb_undo", "top_redo", "thumb_redo" -> if (stale > 0) { stale--; false } else if (tag.endsWith("undo")) undo.isNotEmpty() else redo.isNotEmpty()
            else -> true
        }

        override fun click(tag: String) {
            touched += tag
            if (tag in UNDO_REDO && (stale > 0 || !enabled(tag))) { greyedTaps += tag; return }
            if (closingLosses > 0 && tag.startsWith("part_") && !tag.startsWith("part_menu_")) { closingLosses--; sheet = ""; return }
            if (lostTouches > 0 && (tag.startsWith("fx_pick_") || (tag.startsWith("part_") && !tag.startsWith("part_menu_")))) { lostTouches--; return }
            when {
                tag == "export_what_Loop" -> exportShown = true
                tag.startsWith("tab_") -> { if (tag != "tab_Mix" || !retapKeepsExport) exportShown = false; tab = tag.removePrefix("tab_"); sheet = ""; picker = false }
                tag == "top_projects" -> where = "projects"
                tag == "projects_back" -> where = "launch"
                tag == "launch_continue" -> { where = "studio"; id = reopens }
                tag == "thumb_play" -> { playing = !playing; songReads = 0 }
                tag == "top_loop_part" -> loop = !loop
                tag == "live_play" -> if (!playing) playing = true else if (liveStops) playing = false
                tag.startsWith("part_menu_") -> { sheet = "part"; removing = false }
                tag == "part_break_4" -> { sheet = ""; if (breakAdds) change { parties++ } }
                // A Montée adds its own part before the part and draws its curve there (buildUpWithRoom, tour 12).
                tag == "part_buildup_4" -> { sheet = ""; if (breakAdds) change { montee += 3; parties++ } }
                tag in listOf("part_ending", "part_insert_1", "part_duplicate_1") -> { sheet = ""; if (breakAdds) change { parties++ } }
                tag == "part_remove_1" -> removing = !removing
                tag == "part_remove_confirm_1" -> {
                    sheet = ""
                    removing = false
                    if (breakAdds) change { parties-- }
                    if (breakAdds && journalLogs) journal.append("Partie 2 retirée (${parties + 1 + journalOff} parties → ${parties + journalOff})\n")
                }
                tag == "tempo_half" -> if (tempoMoves && tempo / 2 >= 30.0) { tempo /= 2; save() }
                tag == "tempo_double" -> if (tempoMoves && tempo * 2 <= 300.0) { tempo *= 2; save() }
                tag == "top_tempo" -> { sheet = "tempo"; if (lookNudges) { tempo += 1; save() } }
                tag == "tempo_close" -> sheet = ""
                tag == "tempo_plus" -> if (tempoMoves) { tempo += 1; save() }
                tag == "tempo_minus" -> if (tempoMoves) { tempo -= 1; save() }
                tag.startsWith("sheet_mute_") -> if (mutes) { val ch = tag.removePrefix("sheet_mute_").toInt(); muets = muets.mapIndexed { i, m -> if (i == ch) !m else m }; save() }
                tag.startsWith("sheet_solo_") -> if (mutes) { val ch = tag.removePrefix("sheet_solo_").toInt(); solos = solos.mapIndexed { i, m -> if (i == ch) !m else m }; save() }
                tag == "top_undo" || tag == "thumb_undo" -> back(undo, redo)
                tag == "top_redo" || tag == "thumb_redo" -> back(redo, undo)
                tag.startsWith("live_pad_") -> playing = true
                tag == "live_stop_all" -> playing = false
                tag.startsWith("project_menu_") -> menu = tag.removePrefix("project_menu_")
                tag == "texte:Dupliquer" -> { if (copies) others["c${others.size + 1}"] = disque!!.copy(nom = "Mon morceau (copie)"); menu = null }
                tag == "texte:Renommer" -> { renaming = menu; menu = null }
                tag == "project_rename_ok" -> { val r = renaming!!; if (renames) others[r] = others.getValue(r).copy(nom = typed); renaming = null }
                tag.startsWith("project_delete_") -> { if (deletes) others.remove(tag.removePrefix("project_delete_")); menu = null }
                tag.startsWith("strip_more_") -> sheet = "strip" + tag.removePrefix("strip_more_")
                tag == "strip_sheet_close" -> { sheet = ""; picker = false }
                tag.startsWith("fx_add_") -> if (renameOnFxAdd > 0) { renameOnFxAdd--; renameBar = true } else picker = !picker
                tag == "rename_project_cancel" -> renameBar = false
                tag.startsWith("fx_pick_") -> {
                    val ch = tag.split('_')[2].toInt()
                    val type = tag.split('_').drop(3).joinToString("_")
                    change { effets = effets.mapIndexed { i, e -> if (i == ch) e + type else e } }
                }
            }
        }

        override fun lire(): Sonde.Lecture {
            if (playing && dropouts) xruns++
            if (behind && stopsBehind) playing = false
            if (playing && tab != "Live" && !loop && songEndsAfter != null && ++songReads > songEndsAfter!!) playing = false
            if (playing && tab == "Live" && liveStopsAfter != null && ++liveReads > liveStopsAfter!!) playing = false
            val sound = playing && (tab != "Live" || liveSound)
            return Sonde.Lecture(xruns, 0.2f, if (sound) peaks.removeFirstOrNull() ?: level else 0f, playing && nan, true, playing, cpuWorst = 0.3f, gapWorst = 1f)
        }

        override fun ouvrirStudio() = Unit
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun journalFin(lignes: Int) = journal.toString()
        var shots = false
        override fun capture(file: File): Boolean = shots && runCatching { file.writeText("jpg") }.isSuccess
        override fun demander(question: String, maxMs: Long): Boolean? = null
        override fun projet() = ProjetVu(id, "Mon morceau", parties, effets, disque, tempo, muets, solos, volumes, pans, montee, padTags(), mesuresAvant = List(parties) { it * 8 }, dureeS = dureeS)

        /** A strip sheet's slider set (InAppDriver.regler). */
        fun regler(tag: String, value: Float): Boolean {
            if (!sliders || tag !in screen()) return false
            val ch = tag.substringAfterLast('_').toInt()
            if (tag.startsWith("sheet_volume_")) volumes = volumes.mapIndexed { i, v -> if (i == ch) value else v }
            else pans = pans.mapIndexed { i, v -> if (i == ch) value else v }
            save()
            return true
        }
        override fun projets(): Map<String, ProjetVu.Disque> = buildMap { disque?.let { put(id, it) }; putAll(others) }
        override fun arrierePlan(pendant: () -> Unit): Boolean {
            if (!canLeave) return false
            behind = true
            try { pendant() } finally { behind = false }
            return true
        }
        override fun relancerStudio(): Boolean {
            if (!canLeave) return false
            playing = false; where = "launch"; tab = "Structure"; sheet = ""
            return true
        }
        override fun studioDevant(): Boolean = !behind
    }

    private fun carnet() = Carnet(tmp.newFile())

    private fun scenarios(s: Studio, c: Carnet = carnet(), paquet: String = Scenarios.COMPLET, ecran: () -> List<String> = { emptyList() }) = Scenarios(
        Journey(s), s, s, c, tmp.newFolder(), ecran = ecran,
        ecouteMs = 300, decrochagesMs = 300, sauvegardeMs = 300, liveMs = 300, liveEcouteMs = 60, effetEcouteMs = 60,
        styleEcouteMs = 60, longueMs = 300, fondMs = 300, saisir = { tag, text -> tag in s.tags(Regex(".*")) && run { s.typed = text; true } },
        regler = s::regler, paquet = paquet, courtMs = 60,
    )

    /** The scenarios [ids] played as the robot plays them, and their results. */
    private fun played(s: Studio, vararg ids: String): List<Scenarios.Companion.Resultat> {
        val c = carnet()
        Passage(c, scenarios(s, c).etapes().filter { it.name in ids }, crashText = { null }).run()
        return Scenarios.resultats(c.lines()).filter { it.scenario.id in ids }
    }

    private fun fails(with: String, work: () -> Unit) {
        val t = runCatching(work).exceptionOrNull()
        assertTrue("no failure, expected « $with »", t != null)
        assertTrue(t!!.message, t.message.orEmpty().contains(with))
    }

    // --- The list ----------------------------------------------------------------------------------

    @Test
    fun theRunHasEveryLevelAndTheNamesToutTesterWritesItsLightsUnder() {
        val steps = scenarios(Studio()).etapes()
        assertEquals(Scenarios.LISTE.map { it.id }, steps.map { it.name })
        assertEquals(steps.size, steps.map { it.name }.toSet().size)
        for (level in listOf(Scenarios.NIVEAU_DEBUTANT, Scenarios.NIVEAU_MOYEN, Scenarios.NIVEAU_PRO, Scenarios.NIVEAU_MESURE)) {
            assertTrue(level, Scenarios.LISTE.count { it.niveau == level } >= 15)
            assertTrue(level, Scenarios.liste(Scenarios.RAPIDE).count { it.niveau == level } >= 4)
        }
        // The quick pack: the first 31; the full one: 102 more, by tables (2b and 2c last).
        assertEquals(31, Scenarios.liste(Scenarios.RAPIDE).size)
        assertEquals(133, Scenarios.LISTE.size)
        assertEquals(Scenarios.liste(Scenarios.RAPIDE).map { it.id }, scenarios(Studio(), paquet = Scenarios.RAPIDE).etapes().map { it.name })
        // Every style of the assistant has its scenario, and the exports' styles exist.
        val styles = com.pocketstudio.model.StarterWizard.STYLES.map { it.id }
        assertEquals(styles.toSet(), Scenarios.LISTE.filter { it.id.startsWith("style_") }.map { it.id.removePrefix("style_") }.toSet() + Scenarios.STYLE)
        assertTrue(styles.containsAll(Scenarios.EXPORTS_STYLES.map { it.first } + ToutTester.GUIDE))
        // Each one has its work and an oracle that names the precise result it reads.
        assertEquals(emptyList<String>(), scenarios(Studio()).sansTravail())
        for (s in Scenarios.LISTE) assertTrue(s.id, s.oracle.isNotBlank() && s.estimeS > 0 && s.estimeS * 1000L <= s.maxMs)
        assertTrue(steps.map { it.name }.containsAll(listOf("export_m4a", "export_wav", "export_flac", "latence", "images", "style_dnb", "guide_house")))
        // The quick run stays under 20 minutes on a phone (its estimate), the full one under its own limit.
        val rapide = Scenarios.liste(Scenarios.RAPIDE).sumOf { it.estimeS }
        assertTrue(rapide.toString(), rapide <= Scenarios.DUREE_MAX_S)
        assertTrue(Scenarios.LISTE.sumOf { it.estimeS }.toString(), Scenarios.LISTE.sumOf { it.estimeS } <= Scenarios.DUREE_COMPLET_MAX_S)
    }

    // --- The parties of BenStudio Test 0.23 -----------------------------------------------------------

    /** The scenarios [ids] of the pack [paquet] played as the robot plays them, and their results. */
    private fun playedIn(s: Studio, paquet: String, vararg ids: String, build: (Studio, Carnet) -> Scenarios = { st, c -> scenarios(st, c, paquet) }): List<Scenarios.Companion.Resultat> {
        val c = carnet()
        Passage(c, build(s, c).etapes().filter { it.name in ids }, crashText = { null }).run()
        return Scenarios.resultats(c.lines()).filter { it.scenario.id in ids }
    }

    @Test
    fun v11PartOneCoversEveryBugFixedSince0221AndPartTwoEveryLevel() {
        val one = Scenarios.V11_PARTIE_1_LISTE.map { it.id }
        assertTrue(
            one.toString(),
            one.containsAll(
                listOf(
                    "p1_export_lecture_3x", "p1_annuler_paire", "p1_gris_jamais", "p1_lufs_drop", "p1_live_compteur_arrete",
                    "p1_live_noms_taille", "p1_sons_entete", "p1_structure_pistes", "p1_lumieres_images", "p1_latence_chemin",
                    "p1_style_relance_reggaeton", "p1_style_relance_lofi", "p1_export_m4a_grime", "p1_export_m4a_disco",
                    "p1_export_m4a_uk_garage", "p1_effet_freq_shift", "p1_partie_retirer",
                ),
            ),
        )
        val two = Scenarios.V11_PARTIE_2_LISTE
        for (level in listOf(Scenarios.NIVEAU_CURIEUX, Scenarios.NIVEAU_MOTIVE, Scenarios.NIVEAU_MOYEN, Scenarios.NIVEAU_CONFIRME, Scenarios.NIVEAU_PRO)) {
            assertTrue(level, two.any { it.niveau == level })
        }
        val all = Scenarios.V11_PARTIE_1_LISTE + two
        // New ids only (the logbook keys every line by its step), each with its work and its precise oracle.
        assertEquals(all.size, (all.map { it.id } + Scenarios.LISTE.map { it.id }).toSet().size - Scenarios.LISTE.size)
        for (s in all) assertTrue(s.id, s.oracle.isNotBlank() && s.estimeS > 0 && s.estimeS * 1000L <= s.maxMs)
        assertEquals(emptyList<String>(), scenarios(Studio()).sansTravail())
        assertTrue(Scenarios.PARTIE_1 in Scenarios.PAQUETS && Scenarios.PARTIE_2 in Scenarios.PAQUETS)
        // A logbook of a part reads back as that part (not the full list).
        val c = carnet()
        Passage(c, scenarios(Studio(), c, Scenarios.PARTIE_2).etapes().take(1), crashText = { null }).run()
        assertEquals(Scenarios.PARTIE_2, Scenarios.paquet(c.lines()))
        assertEquals(Scenarios.liste(Scenarios.PARTIE_2).map { it.id }, Scenarios.resultats(c.lines()).map { it.scenario.id })
    }

    // --- BenStudio Test v12 ---------------------------------------------------------------------------

    @Test
    fun v12PartOneReplaysEachFixSinceV11AndPartTwoIsNewWithEveryLevel() {
        val one = Scenarios.liste(Scenarios.PARTIE_1).map { it.id }
        assertEquals(
            listOf(
                "v12_p1_mix_retouche", "v12_p1_export_boucle_3x", "v12_p1_export_lecture_3x", "v12_p1_partie_retiree_journal",
                "v12_p1_annuler_retablir_partie", "v12_p1_lumieres_images", "v12_p1_effet_freq_shift",
            ),
            one,
        )
        val two = Scenarios.liste(Scenarios.PARTIE_2)
        assertTrue(two.size.toString(), two.size in 5..8)
        for (level in listOf(Scenarios.NIVEAU_CURIEUX, Scenarios.NIVEAU_MOTIVE, Scenarios.NIVEAU_MOYEN, Scenarios.NIVEAU_CONFIRME, Scenarios.NIVEAU_PRO)) {
            assertTrue(level, two.any { it.niveau == level })
        }
        // None of v11's part 2 again (aide, live compteur, vidéo house, montée, pistes séparées).
        val v11 = Scenarios.V11_PARTIE_2_LISTE.map { it.oracle }.toSet()
        assertTrue(two.none { it.oracle in v11 || it.geste in Scenarios.V11_PARTIE_2_LISTE.mapNotNull { v -> v.geste } })
        // Every id the bench's own (the logbook keys lines by step), each with its work and its precise oracle.
        val all = Scenarios.TOUTES.map { it.id }
        assertEquals(all.size, all.toSet().size)
        for (sc in Scenarios.liste(Scenarios.PARTIE_1) + two) assertTrue(sc.id, sc.oracle.isNotBlank() && sc.estimeS > 0 && sc.estimeS * 1000L <= sc.maxMs)
        assertEquals(emptyList<String>(), scenarios(Studio()).sansTravail())
        assertEquals(one, scenarios(Studio(), paquet = Scenarios.PARTIE_1).etapes().map { it.name })
        assertEquals(two.map { it.id }, scenarios(Studio(), paquet = Scenarios.PARTIE_2).etapes().map { it.name })
    }

    /** The scenario [id] played with the screen's visible tags as the phone gives them. */
    private fun v12(s: Studio, id: String, c: Carnet = carnet()): Scenarios.Companion.Resultat {
        Passage(c, scenarios(s, c, if (id.startsWith("v12_p1")) Scenarios.PARTIE_1 else Scenarios.PARTIE_2, ecran = { s.tags(Regex(".+")) }).etapes().filter { it.name == id }, crashText = { null }).run()
        return Scenarios.resultats(c.lines()).first { it.scenario.id == id }
    }

    @Test
    fun theMixTouchedAgainBringsItsStripsBackFromTheExportCard() {
        val s = Studio()
        val r = v12(s, Scenarios.V12_P1_MIX)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertTrue(s.touched.toString(), s.touched.takeLast(2) == listOf("export_what_Loop", "tab_Mix"))
        val stuck = v12(Studio().apply { retapKeepsExport = true }, Scenarios.V12_P1_MIX)
        assertEquals(Scenarios.ECHOUE, stuck.resultat)
        assertTrue(stuck.detail, stuck.detail.contains("restent sous la carte d'export"))
    }

    @Test
    fun aPartRemovedWritesItsTrueLineInTheJournal() {
        val s = Studio()
        val r = v12(s, Scenarios.V12_P1_JOURNAL)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertTrue(r.detail, r.detail.contains("Partie 2 retirée (4 parties → 3)"))
        assertEquals(4, s.parties)
        val silent = v12(Studio().apply { journalLogs = false; journal.append("Projet ouvert\n") }, Scenarios.V12_P1_JOURNAL)
        assertEquals(Scenarios.ECHOUE, silent.resultat)
        assertTrue(silent.detail, silent.detail.contains("pas de ligne"))
        val wrong = v12(Studio().apply { journalOff = 1 }, Scenarios.V12_P1_JOURNAL)
        assertEquals(Scenarios.ECHOUE, wrong.resultat)
        assertTrue(wrong.detail, wrong.detail.contains("le journal dit"))
        // No journal readable here: not measured, never a false green.
        assertEquals(Scenarios.NON_MESURE, v12(Studio().apply { journalLogs = false }, Scenarios.V12_P1_JOURNAL).resultat)
    }

    @Test
    fun undoGivesTheRemovedPartBackAndRedoTakesItAgain() {
        val s = Studio()
        val r = v12(s, Scenarios.V12_P1_ANNULER)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(4, s.parties)
        assertTrue(s.touched.containsAll(listOf("part_remove_1", "top_undo", "top_redo")))
        assertEquals(Scenarios.ECHOUE, v12(Studio().apply { undoWorks = false }, Scenarios.V12_P1_ANNULER).resultat)
    }

    @Test
    fun anEffectThatWillNotGoOnNotesTheScreensEffectTags() {
        val c = carnet()
        val r = v12(Studio().apply { lostTouches = 100 }, "v12_p1_effet_freq_shift", c)
        assertEquals(Scenarios.ECHOUE, r.resultat)
        assertTrue(c.lines().any { it.kind == Carnet.NOTE && it.step == "v12_p1_effet_freq_shift" && it.text.startsWith("ecran;") && it.text.contains("fx_pick_") })
        assertEquals(Scenarios.PASSE, v12(Studio(), "v12_p1_effet_freq_shift").resultat)
    }

    @Test
    fun theTempoLookedAtChangesNothingAndGoesBackExactly() {
        assertEquals(Scenarios.PASSE, v12(Studio(), Scenarios.V12_P2_REGARDER).resultat)
        val nudged = v12(Studio().apply { lookNudges = true }, Scenarios.V12_P2_REGARDER)
        assertEquals(Scenarios.ECHOUE, nudged.resultat)
        assertTrue(nudged.detail, nudged.detail.contains("l'a changé"))
        val s = Studio()
        val r = v12(s, Scenarios.V12_P2_ALLER_RETOUR)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(120.0, s.tempo, 0.001)
        assertTrue(r.detail, r.detail.contains("120.00 → 123.00 → 120.00"))
        val stuck = v12(Studio().apply { tempoMoves = false }, Scenarios.V12_P2_ALLER_RETOUR)
        assertTrue(stuck.detail, stuck.resultat == Scenarios.ECHOUE && stuck.detail.contains("n'est monté que 0 fois"))
        val d = Studio()
        val dr = v12(d, Scenarios.V12_P2_DOUBLE)
        assertEquals(dr.detail, Scenarios.PASSE, dr.resultat)
        assertTrue(dr.detail, dr.detail.contains("120.00 → 240.00 → 120.00"))
        assertEquals(Scenarios.ECHOUE, v12(Studio().apply { tempoMoves = false }, Scenarios.V12_P2_DOUBLE).resultat)
    }

    @Test
    fun muteAndSoloTogetherAndTwoDuplicatesAreSavedThenTakenBack() {
        val s = Studio()
        val r = v12(s, Scenarios.V12_P2_MUET_SOLO)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(listOf(false, false), listOf(s.muets[0], s.solos[1]))
        assertEquals(Scenarios.ECHOUE, v12(Studio().apply { mutes = false }, Scenarios.V12_P2_MUET_SOLO).resultat)
        val d = Studio()
        val dr = v12(d, Scenarios.V12_P2_DUPLIQUER)
        assertEquals(dr.detail, Scenarios.PASSE, dr.resultat)
        assertTrue(dr.detail, dr.detail.contains("4 parties, deux fois dupliquée (6, enregistré)"))
        assertEquals(4, d.parties)
        val unsaved = v12(Studio().apply { saves = false }, Scenarios.V12_P2_DUPLIQUER)
        assertTrue(unsaved.detail, unsaved.resultat == Scenarios.ECHOUE && unsaved.detail.contains("sur le disque"))
    }

    // --- The project kept ----------------------------------------------------------------------------

    @Test
    fun theProjectIsReadBackFromTheDiskListedAndReopened() {
        val s = Studio()
        val text = scenarios(s).projet()
        assertTrue(text, text.contains("relu sur le disque (4 parties)"))
        assertEquals(listOf("top_projects", "projects_back", "launch_continue"), s.touched)
        assertEquals("studio", s.where)
    }

    @Test
    fun aProjectThatIsNotOnTheDiskOrNotListedOrNotReopenedFails() {
        fails("aucun fichier de projet") { scenarios(Studio().apply { saves = false; disque = null }).projet() }
        fails("le disque n'a pas le morceau ouvert") { scenarios(Studio().apply { disque = ProjetVu.Disque("Mon morceau", 2, effets) ; saves = false }).projet() }
        val unlisted = Studio().apply { listed = false }
        fails("n'est pas dans Mes projets") { scenarios(unlisted).projet() }
        // Even failed, the robot is back in the studio for the next scenario.
        assertEquals("studio", unlisted.where)
        fails("ne rouvre pas le même morceau") { scenarios(Studio().apply { reopens = "p2" }).projet() }
    }

    // --- The structure -------------------------------------------------------------------------------

    @Test
    fun aBreakIsOnePartMoreInTheSongAndOnTheDisk() {
        val s = Studio()
        val text = scenarios(s).structure()
        assertTrue(text, text.contains("4 parties, puis 5"))
        assertEquals(listOf("tab_Structure", "part_menu_1", "part_break_4"), s.touched)
        fails("le break ne s'ajoute pas") { scenarios(Studio().apply { breakAdds = false }).structure() }
        fails("le break n'est pas enregistré : 4 parties sur le disque") { scenarios(Studio().apply { saves = false }).structure() }
    }

    // --- The effects ---------------------------------------------------------------------------------

    @Test
    fun anEffectGoesOnTheFirstStripWithRoomAndIsReadBackFromTheDisk() {
        val s = Studio()
        val c = carnet()
        val text = scenarios(s, c).effets()
        // Strip 1 is full (4 effects): the second one takes it.
        assertTrue(text, text.contains("égaliseur ajouté à la piste 2"))
        // Added, read back, heard, then taken off by « Annuler »: the strip as it was, on the disk too.
        assertTrue(text, text.contains("retiré par « Annuler »"))
        assertEquals(listOf("PUMP"), s.effets[1])
        assertEquals(listOf("PUMP"), s.disque!!.effets[1])
        assertTrue(s.touched.toString(), s.touched.containsAll(listOf("strip_more_1", "fx_add_1", "fx_pick_1_EQ", "strip_sheet_close")))
        // The studio is left as a user leaves it: the sheet closed, the song stopped.
        assertEquals("", s.sheet)
        assertFalse(s.playing)
        assertTrue(c.lines().any { it.kind == Carnet.FEU && it.step == Scenarios.EFFETS && it.text.startsWith("vert") })
    }

    @Test
    fun anEffectNotShownOrNotSavedFails() {
        fails("ne le montre pas") { scenarios(Studio().apply { chipShown = false }).effets() }
        val unsaved = Studio().apply { saves = false }
        fails("n'est pas enregistré sur le disque (piste 2)") { scenarios(unsaved).effets() }
        assertEquals("", unsaved.sheet)
    }

    @Test
    fun anEffectWithNoRoomIsNotMeasuredAndOneLeftBehindFails() {
        // Every strip full: no strip 1 « quand même », the scenario says why it could not play.
        val full = Studio().apply { effets = List(4) { List(ProjetVu.EFFETS_MAX) { "PUMP" } } }
        val text = scenarios(full).effets()
        assertTrue(text, text.startsWith("non mesuré"))
        assertFalse(full.touched.toString(), full.touched.any { it.startsWith("fx_pick_") })
        // « Annuler » that does not take the effect off: the strip is left dirty, so red, not a silent pass.
        fails("l'effet reste sur la piste 2") { scenarios(Studio().apply { undoWorks = false }).effets() }
        fails("les effets restent sur la piste 2") { scenarios(Studio().apply { undoWorks = false }).effetsPlusieurs() }
        val left = played(Studio().apply { undoWorks = false }, "effet_chorus").only("effet_chorus")
        assertEquals(Scenarios.ECHOUE, left.resultat)
        assertTrue(left.detail, left.detail.contains("l'effet reste sur la piste"))
        // No « Annuler » in the bar (the app's setting): not measured, never a false red (fresh review, grave).
        for (id in listOf(Scenarios.EFFETS, Scenarios.EFFETS_PLUSIEURS, "effet_chorus")) {
            val hidden = played(Studio().apply { undoShown = false }, id).only(id)
            assertEquals(hidden.detail, Scenarios.NON_MESURE, hidden.resultat)
            assertTrue(hidden.detail, hidden.detail.contains("pas de bouton « Annuler »"))
            // A bad sound stays a red even when the effect cannot be taken off.
            val bad = played(Studio().apply { undoShown = false; nan = true }, id).only(id)
            assertEquals(bad.detail, Scenarios.ECHOUE, bad.resultat)
            assertTrue(bad.detail, bad.detail.contains("NaN"))
        }
    }

    // --- The Live ------------------------------------------------------------------------------------

    @Test
    fun theLivePlaysThenStops() {
        val s = Studio()
        val text = scenarios(s).live()
        assertTrue(text, text.startsWith("le Live joue") && "sans s'arrêter" in text && text.endsWith("puis le robot l'arrête"))
        assertEquals(listOf("tab_Live", "live_play", "live_play", "tab_Structure"), s.touched)
        assertFalse(s.playing)
    }

    @Test
    fun aLiveThatStopsByItselfBeforeTheRobotTouchesItFails() {
        // Tour 9, C2: « le Live joue 4 s puis s'arrête » — red only when the engine stops before the robot's second ▶.
        val s = Studio().apply { liveStopsAfter = 4 }
        val e = runCatching { scenarios(s).live() }.exceptionOrNull()
        assertTrue("the Live stopped by itself and the scenario passed", e is IllegalStateException)
        assertTrue(e!!.message, "s'arrête tout seul" in e.message!! && "avant que le robot" in e.message!!)
        assertEquals("the robot did not touch ▶ a second time", listOf("tab_Live", "live_play", "tab_Structure"), s.touched)
    }

    @Test
    fun aSilentLiveOrOneThatNeverStopsFails() {
        val silent = Studio().apply { liveSound = false }
        fails("aucun son ne sort") { scenarios(silent).live() }
        // Stopped and out of the Live all the same.
        assertFalse(silent.playing)
        assertEquals("Structure", silent.tab)
        fails("le Live ne s'arrête pas") { scenarios(Studio().apply { liveStops = false }).live() }
    }

    // --- The dropouts --------------------------------------------------------------------------------

    @Test
    fun dropoutsTurnTheScenarioRedEvenWhenTheStepEnds() {
        val clean = carnet()
        scenarios(Studio(), clean).decrochages()
        assertTrue(clean.lines().any { it.kind == Carnet.FEU && it.step == Scenarios.DECROCHAGES && it.text.startsWith("vert") })
        val c = carnet()
        val s = Studio().apply { dropouts = true }
        Passage(c, scenarios(s, c).etapes().filter { it.name == Scenarios.DECROCHAGES }, crashText = { null }).run()
        val r = Scenarios.resultats(c.lines()).first { it.scenario.id == Scenarios.DECROCHAGES }
        assertEquals(Scenarios.ECHOUE, r.resultat)
        assertTrue(r.detail, r.detail.contains("décrochage"))
        assertTrue(r.mesures.toString(), r.mesures.any { it.first == "decrochages" && it.second.toInt() > 0 })
    }

    // --- A crash of the app --------------------------------------------------------------------------

    /**
     * The app dies in a scenario (its process killed: an exception on the main thread, the engine, an ANR):
     * the robot's thread dies with it. Relaunched, the run notes that scenario as failed by a crash with its
     * cause, the picture and the tags of the screen, and goes on with the next ones to the end; the report
     * is written all the same.
     */
    @Test
    fun aCrashInAScenarioIsItsFailureWithItsCluesAndTheRunGoesOn() {
        val c = carnet()
        // The first life of the app: « écrans » ended, « structure » began, then the process died.
        c.add(Carnet.DEBUT, Scenarios.ECRANS)
        c.add(Carnet.REUSSI, Scenarios.ECRANS, "5 écrans")
        c.add(Carnet.DEBUT, Scenarios.STRUCTURE)
        // The second life: the run picked up.
        val s = Studio().apply { shots = true }
        val captures = tmp.newFolder()
        val sc = Scenarios(Journey(s), s, s, c, captures, ecouteMs = 300, decrochagesMs = 300, sauvegardeMs = 300, liveMs = 300, liveEcouteMs = 60, effetEcouteMs = 60)
        val wanted = setOf(Scenarios.ECRANS, Scenarios.STRUCTURE, Scenarios.EFFETS, Scenarios.LIVE)
        val crash = "Version 1.2.3 · thread main\njava.lang.IllegalStateException: boom\n\tat com.pocketstudio.app.Studio.play(Studio.kt:12)"
        Passage(c, sc.etapes().filter { it.name in wanted }, crashText = { crash }, onCrash = sc::apresPlantage).run()
        val lines = c.lines()
        assertTrue(lines.any { it.kind == Carnet.PLANTAGE && it.step == Scenarios.STRUCTURE && it.text.contains("IllegalStateException: boom") })
        // The clues of the crashed scenario: the screen as the robot finds it, and every tag on it.
        val indice = lines.lastOrNull { it.step == Scenarios.STRUCTURE && it.kind == Carnet.NOTE && it.text.startsWith("indice;") }
        assertTrue(lines.toString(), indice != null && indice.text.contains("capture=captures/echec-structure.jpg") && indice.text.contains("tags=captures/echec-structure-tags.txt"))
        assertTrue(File(captures, "echec-structure-tags.txt").readText().contains("space_bar"))
        // The run went on and ended.
        for (next in listOf(Scenarios.EFFETS, Scenarios.LIVE)) assertTrue(next, lines.any { it.step == next && it.kind == Carnet.REUSSI })
        assertTrue(lines.any { it.kind == Carnet.FINI })
        // The report says it: failed by a crash, its cause and its clues.
        val r = Scenarios.resultats(lines).associateBy { it.scenario.id }.getValue(Scenarios.STRUCTURE)
        assertEquals(Scenarios.ECHOUE, r.resultat)
        assertTrue(r.detail, r.detail.startsWith("plantage de l'appli") && r.detail.contains("boom"))
        assertEquals("captures/echec-structure.jpg", r.indices.toMap()["capture"])
        assertTrue(Scenarios.json(lines, about).contains("plantage de l'appli"))
        assertTrue(Scenarios.resume(lines, about).contains("plantage de l'appli"))
    }

    @Test
    fun aCrashWhoseCauseCannotBeReadStillSaysItCrashed() {
        val c = carnet()
        c.add(Carnet.DEBUT, Scenarios.LIVE)
        val s = Studio()
        val sc = scenarios(s, c)
        Passage(c, sc.etapes().filter { it.name == Scenarios.LIVE }, crashText = { null }, onCrash = sc::apresPlantage).run()
        val r = Scenarios.resultats(c.lines()).first { it.scenario.id == Scenarios.LIVE }
        assertEquals(Scenarios.ECHOUE, r.resultat)
        assertTrue(r.detail, r.detail.startsWith("plantage de l'appli") && r.detail.contains("cause non lue"))
        // Without a picture, the tags all the same.
        assertEquals("", r.indices.toMap()["capture"])
        assertTrue(r.indices.toString(), r.indices.toMap()["tags"].orEmpty().endsWith("echec-live-tags.txt"))
    }

    // --- The scenarios added on 2026-11-22 -----------------------------------------------------------

    @Test
    fun theTempoGoesUpIsSavedAndComesBack() {
        val s = Studio()
        val text = scenarios(s).tempo()
        assertTrue(text, text.contains("tempo 120.00 puis 121.00 bpm, enregistré"))
        assertEquals(120.0, s.tempo, 0.0)
        assertEquals("", s.sheet)
        fails("le tempo ne change pas") { scenarios(Studio().apply { tempoMoves = false }).tempo() }
        fails("le tempo n'est pas enregistré") { scenarios(Studio().apply { saves = false }).tempo() }
        val playing = Studio()
        assertTrue(scenarios(playing).tempoLecture().contains("125.00 bpm en jouant"))
        assertFalse(playing.playing)
    }

    @Test
    fun muteAndSoloAreSetSavedThenTakenOff() {
        val s = Studio()
        assertTrue(scenarios(s).muet().contains("« Muet » sur la piste 1 : mis, enregistré, puis enlevé"))
        assertTrue(scenarios(s).solo().contains("« Solo » sur la piste 2"))
        assertEquals(List(4) { false }, s.muets)
        assertEquals(List(4) { false }, s.solos)
        assertTrue(s.touched.containsAll(listOf("strip_more_0", "sheet_mute_0", "strip_more_1", "sheet_solo_1")))
        fails("la piste 1 ne change pas") { scenarios(Studio().apply { mutes = false }).muet() }
        fails("n'est pas enregistré sur le disque") { scenarios(Studio().apply { saves = false }).solo() }
    }

    @Test
    fun undoTakesTheBreakOffAndRedoPutsItBack() {
        val s = Studio()
        assertTrue(scenarios(s).annulerRetablir().contains("annulé (4), rétabli (5), enregistré"))
        assertEquals(5, s.disque!!.parties)
        fails("« Annuler » ne retire pas le break") { scenarios(Studio().apply { undoWorks = false }).annulerRetablir() }
        // No « Annuler » in the bar (a setting): not measured, never a false failure.
        val c = carnet()
        assertTrue(scenarios(Studio().apply { undoShown = false }, c).annulerRetablir().startsWith("non mesuré"))
        assertTrue(c.lines().any { it.kind == Carnet.NOTE && it.text.startsWith(ToutTester.NON_MESURE) })
        // Report 0.22.1: ↷ in the thumb's bar (a narrow phone), then ↶ and ↷ both there (Mode simple): found and used.
        assertTrue(scenarios(Studio().apply { redoAtThumb = true }).annulerRetablir().contains("rétabli (5), enregistré"))
        assertTrue(scenarios(Studio().apply { undoAtThumb = true }).annulerRetablir().contains("rétabli (5), enregistré"))
        val thumbFx = Studio().apply { undoAtThumb = true }
        assertTrue(scenarios(thumbFx).annulerEffet().contains("puis annulé"))
        val fx = Studio()
        assertTrue(scenarios(fx).annulerEffet().contains("COMPRESSOR ajouté à la piste 2 puis annulé"))
        assertEquals(listOf("PUMP"), fx.disque!!.effets[1])
    }

    /** Report 0.22.1: in Pro ↶ and ↷ show greyed; the five places that undo touch only a live one, top bar or thumb's bar. */
    @Test
    fun theFivePlacesThatUndoNeverTouchAGreyedButton() {
        val ids = arrayOf(Scenarios.ANNULER, Scenarios.ANNULER_EFFET, Scenarios.EFFETS, "partie_inserer", "partie_montee")
        for (atThumb in listOf(false, true)) {
            val s = Studio().apply { greyedShown = true; undoAtThumb = atThumb; greyLag = 3 }
            played(s, *ids).forEach { assertEquals("thumb=$atThumb " + it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
            assertEquals("thumb=$atThumb", emptyList<String>(), s.greyedTaps)
            assertTrue(s.touched.toString(), s.touched.any { it == (if (atThumb) "thumb_redo" else "top_redo") })
            assertTrue(s.touched.toString(), s.touched.any { it == (if (atThumb) "thumb_undo" else "top_undo") })
        }
    }

    @Test
    fun threeEffectsGoOnOneStripAndAreSaved() {
        val s = Studio()
        val text = scenarios(s).effetsPlusieurs()
        assertTrue(text, text.contains("EQ, COMPRESSOR, FILTER sur la piste 2"))
        // Taken off again by « Annuler », so the next scenarios find room.
        assertEquals(listOf("PUMP"), s.effets[1])
        assertEquals(listOf("PUMP"), s.disque!!.effets[1])
        assertFalse(s.playing)
        val full = Studio().apply { effets = List(4) { listOf("A", "B") } }
        assertTrue(scenarios(full).effetsPlusieurs().startsWith("non mesuré"))
    }

    @Test
    fun aPadOfTheLiveSoundsOrIsNotMeasured() {
        val s = Studio()
        assertTrue(scenarios(s).pads().contains("pad live_pad_drums_0 : le son sort"))
        assertFalse(s.playing)
        assertEquals("Structure", s.tab)
        assertTrue(scenarios(Studio().apply { pads = false }).pads().startsWith("non mesuré"))
        fails("aucun son ne sort") { scenarios(Studio().apply { liveSound = false }).pads() }
        // The peak said is the pad's loudest, not the first read above the threshold (report 0.22.1-3: « crête 0.00 »).
        val soft = Studio().apply { peaks.addAll(listOf(0.003f, 0.2f, 0.45f)); level = 0.1f }
        val said = scenarios(soft).pads()
        assertTrue(said, said.contains("crête 0.450"))
    }

    @Test
    fun theRobotDuplicatesRenamesAndDeletesOnlyItsOwnCopy() {
        val s = Studio()
        val sc = scenarios(s)
        assertTrue(sc.dupliquer().contains("copie « Mon morceau (copie) »"))
        assertEquals(setOf("p1", "c1"), s.projets().keys)
        assertTrue(sc.renommer().contains("relue sur le disque"))
        assertEquals(Scenarios.NOM_ROBOT, s.others.getValue("c1").nom)
        assertTrue(sc.supprimer().contains("copie du robot supprimée"))
        assertEquals(setOf("p1"), s.projets().keys)
        assertEquals("studio", s.where)
        // The open song is never touched.
        assertFalse(s.touched.contains("project_delete_p1"))
        // Without its copy, the robot renames and deletes nothing: the user's projects are not its.
        val user = Studio().apply { others["u1"] = ProjetVu.Disque("Ma chanson", 3, emptyList()) }
        val fresh = scenarios(user)
        assertTrue(fresh.renommer().startsWith("non mesuré"))
        assertTrue(fresh.supprimer().startsWith("non mesuré"))
        assertTrue(user.others.containsKey("u1"))
        assertTrue(user.touched.none { it.startsWith("project_delete_") || it == "texte:Renommer" })
        fails("aucune copie sur le disque") { scenarios(Studio().apply { copies = false }).dupliquer() }
        val kept = Studio()
        val k = scenarios(kept)
        k.dupliquer()
        kept.deletes = false
        fails("encore sur le disque") { k.supprimer() }
        assertEquals("studio", kept.where)
    }

    @Test
    fun theStudioClosedAndOpenedAgainShowsTheSameSong() {
        val s = Studio()
        assertTrue(scenarios(s).reprise().contains("« Mon morceau », 4 parties"))
        assertEquals("studio", s.where)
        fails("rouvert sur") { scenarios(Studio().apply { reopens = "p2" }).reprise() }
        assertTrue(scenarios(Studio().apply { canLeave = false }).reprise().startsWith("non mesuré"))
    }

    @Test
    fun theMusicGoesOnBehindAnotherScreen() {
        val s = Studio()
        assertTrue(scenarios(s).arrierePlan().contains("studio revenu"))
        assertFalse(s.playing)
        fails("la musique s'arrête quand l'appli passe au fond") { scenarios(Studio().apply { stopsBehind = true }).arrierePlan() }
        assertTrue(scenarios(Studio().apply { canLeave = false }).arrierePlan().startsWith("non mesuré"))
    }

    @Test
    fun aNotMeasuredScenarioIsNeitherPassedNorFailedInTheReport() {
        val c = carnet()
        val sc = scenarios(Studio().apply { canLeave = false }, c)
        Passage(c, sc.etapes().filter { it.name == Scenarios.ARRIERE_PLAN }, crashText = { null }).run()
        val r = Scenarios.resultats(c.lines()).first { it.scenario.id == Scenarios.ARRIERE_PLAN }
        assertEquals(Scenarios.NON_MESURE, r.resultat)
    }

    // --- The report ----------------------------------------------------------------------------------

    /** A logbook: [id] to its lines after DEBUT (kind to text), one second each. */
    // --- The full pack's tables ----------------------------------------------------------------------

    private fun List<Scenarios.Companion.Resultat>.only(id: String) = first { it.scenario.id == id }

    @Test
    fun eachStripsMuteSoloVolumeAndPanAreSetSavedThenPutBack() {
        val ids = Scenarios.LISTE.map { it.id }.filter { Regex("piste\\d_(muet|solo|volume|pan)").matches(it) }
        assertEquals(14, ids.size)
        val s = Studio()
        val r = played(s, *ids.toTypedArray())
        r.forEach { assertEquals(it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
        // Put back as they were.
        assertEquals(List(4) { 0.8f }, s.volumes)
        assertEquals(List(4) { 0f }, s.pans)
        assertEquals(List(4) { false }, s.muets)
        // A slider that cannot be set from here: not measured; one not saved: failed.
        assertEquals(Scenarios.NON_MESURE, played(Studio().apply { sliders = false }, "piste1_volume").only("piste1_volume").resultat)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { saves = false }, "piste2_pan").only("piste2_pan").resultat)
    }

    @Test
    fun eachEffectTypeGoesOnAStripIsSavedSoundsAndIsTakenOff() {
        val ids = Scenarios.LISTE.map { it.id }.filter { it.startsWith("effet_") }
        assertEquals(28, ids.size)
        val s = Studio()
        played(s, *ids.toTypedArray()).forEach { assertEquals(it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
        assertEquals(listOf("PUMP"), s.effets[1])
        assertFalse(s.playing)
        // Too many long effects in the song already: the app refuses one more, so not measured.
        val full = Studio().apply { effets = listOf(List(12) { "REVERB" }, emptyList(), emptyList(), emptyList()) }
        assertEquals(Scenarios.NON_MESURE, played(full, "effet_reverb").only("effet_reverb").resultat)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { saves = false }, "effet_chorus").only("effet_chorus").resultat)
    }

    @Test
    fun extremeTemposMoveAreSavedPlayAndArePutBack() {
        val s = Studio()
        played(s, "tempo_bas", "tempo_haut", "tempo_haut_lecture").forEach { assertEquals(it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
        assertEquals(120.0, s.tempo, 0.01)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { tempoMoves = false }, "tempo_haut").only("tempo_haut").resultat)
    }

    @Test
    fun aPartAddedRemovedOrDuplicatedIsSavedThenUndone() {
        val ids = arrayOf("partie_inserer", "partie_retirer", "partie_dupliquer", "partie_montee", "partie_fin")
        val s = Studio()
        played(s, *ids).forEach { assertEquals(it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
        assertEquals(4, s.parties)
        assertEquals(0, s.montee)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { undoWorks = false }, "partie_montee").only("partie_montee").resultat)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { undoWorks = false }, "partie_fin").only("partie_fin").resultat)
        assertEquals(Scenarios.NON_MESURE, played(Studio().apply { undoShown = false }, "partie_inserer").only("partie_inserer").resultat)
    }

    /** ROBOT-V22 R3: a « Montée » adds its own part before the part (the app's buildUpWithRoom): the robot expects it. */
    @Test
    fun aBuildUpAddsOnePartAsTheAppDoes() {
        val s = Studio()
        val r = played(s, "partie_montee").only("partie_montee")
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(4, s.parties)
    }

    /** ROBOT-V22 R1: the touch on « Ajouter un effet » opened the rename bar: closed, the list opened again, the effect put. */
    @Test
    fun theRenameBarIsClosedAndTheEffectPickerOpened() {
        val s = Studio().apply { renameOnFxAdd = 1 }
        val r = played(s, "effet_chorus").only("effet_chorus")
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertFalse(s.renameBar)
    }

    /** ROBOT-V22 R1: the list never opens: « non mesuré » saying why, never a red of the app. */
    @Test
    fun anEffectPickerThatNeverOpensSaysWhy() {
        val s = Studio().apply { renameOnFxAdd = 100 }
        val r = played(s, "effet_chorus").only("effet_chorus")
        assertEquals(r.detail, Scenarios.NON_MESURE, r.resultat)
        assertTrue(r.detail, r.detail.contains("renommage"))
    }

    /** ROBOT-V22 R2: a song shorter than the 2 min listened to plays in a loop (« Boucler la partie »), then the loop is put back. */
    @Test
    fun aShortSongIsLoopedForTheLongListening() {
        val s = Studio().apply { songEndsAfter = 4; dureeS = 0.1 }
        val r = played(s, Scenarios.LECTURE_LONGUE).only(Scenarios.LECTURE_LONGUE)
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertTrue("the loop chip was touched", "top_loop_part" in s.touched)
        assertFalse("the loop is put back", s.loop)
    }

    /** ROBOT-V22 R2: no loop chip and the song ends: « non mesuré » with the reason, never a red for a short song. */
    @Test
    fun aShortSongWithoutLoopIsInconclusiveNotFailed() {
        val s = Studio().apply { songEndsAfter = 4; dureeS = 0.1; loopShown = false }
        val r = played(s, Scenarios.LECTURE_LONGUE).only(Scenarios.LECTURE_LONGUE)
        assertEquals(r.detail, Scenarios.NON_MESURE, r.resultat)
        assertTrue(r.detail, r.detail.contains("ne dure que"))
    }

    @Test
    fun aLostTouchOnAnEffectChipOrAPartButtonIsTriedOnceMore() {
        // Report 0.22.1-3: five effects « ne s'ajoute pas » and a part « 26 parties (attendu : 25) », the app right.
        val fx = Studio().apply { lostTouches = 1 }
        val e = played(fx, "effet_chorus").only("effet_chorus")
        assertEquals(e.detail, Scenarios.PASSE, e.resultat)
        assertEquals(2, fx.touched.count { it == "fx_pick_1_CHORUS" })
        val part = Studio().apply { lostTouches = 1 }
        val r = played(part, "partie_retirer").only("partie_retirer")
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(4, part.parties)
        // A gesture that never works stays a red: one more touch, not three.
        val never = Studio().apply { lostTouches = 5 }
        assertEquals(Scenarios.ECHOUE, played(never, "partie_retirer").only("partie_retirer").resultat)
        assertEquals(2, never.touched.count { it == "part_remove_1" })
    }

    @Test
    fun aTouchThatClosesTheSheetWithNothingDoneIsWrittenAndTriedOnceMore() {
        // Report 0.22.1-6: « Retirer » closed the sheet, the part stayed, and the bench left without a note.
        val c = carnet()
        val s = Studio().apply { closingLosses = 1 }
        Passage(c, scenarios(s, c).etapes().filter { it.name == "partie_retirer" }, crashText = { null }).run()
        val r = Scenarios.resultats(c.lines()).filter { it.scenario.id == "partie_retirer" }.only("partie_retirer")
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertEquals(2, s.touched.count { it == "part_remove_1" })
        assertTrue(c.file.readText().contains("part_remove_1"))
    }

    @Test
    fun eachPadSoundsOrIsNotMeasuredWhenTheSongHasFewer() {
        val r = played(Studio(), *(2..8).map { "pad_$it" }.toTypedArray())
        // The made-up song has 4 pads: the 2nd to 4th sound, the others are not there.
        (2..4).forEach { assertEquals(Scenarios.PASSE, r.only("pad_$it").resultat) }
        (5..8).forEach { assertEquals(Scenarios.NON_MESURE, r.only("pad_$it").resultat) }
    }

    @Test
    fun screensSwitchedWhilePlayingAndRepetitionsKeepTheMusic() {
        val s = Studio()
        played(s, "lecture_mix", "lecture_live", "lecture_va_et_vient", "jouer_arreter_10", "fond_reprise_5")
            .forEach { assertEquals(it.scenario.id + " : " + it.detail, Scenarios.PASSE, it.resultat) }
        assertFalse(s.playing)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { liveSound = false }, "lecture_live").only("lecture_live").resultat)
        assertEquals(Scenarios.ECHOUE, played(Studio().apply { stopsBehind = true }, "fond_reprise_5").only("fond_reprise_5").resultat)
        assertEquals(Scenarios.NON_MESURE, played(Studio().apply { canLeave = false }, "fond_reprise_5").only("fond_reprise_5").resultat)
    }

    @Test
    fun theQuickPackReportsOnlyItsOwnScenarios() {
        val c = carnet()
        Passage(c, scenarios(Studio(), c, Scenarios.RAPIDE).etapes().filter { it.name == Scenarios.TEMPO }, crashText = { null }).run()
        val r = Scenarios.resultats(c.lines())
        assertEquals(31, r.size)
        assertEquals("1 passé, 0 échoué, 30 pas joués", Scenarios.verdict(c.lines()))
    }

    private fun logbook(vararg steps: Pair<String, List<Pair<String, String>>>): List<Carnet.Ligne> {
        var at = 0L
        val c = Carnet(tmp.newFile()) { at }
        for ((id, lines) in steps) {
            c.add(Carnet.DEBUT, id)
            for ((kind, text) in lines) { at += 1000; c.add(kind, id, text) }
        }
        return c.lines()
    }

    private val about = listOf("version" to "1.2.3", "téléphone" to "Pixel")

    private fun made() = logbook(
        Scenarios.DEBUTANT to listOf(Carnet.FEU to "vert;", Carnet.REUSSI to "lecture par thumb_play"),
        Scenarios.ECRANS to listOf(Carnet.REUSSI to "5 écrans"),
        Scenarios.PROJET to listOf(Carnet.MESURE to "bilan;parties=4;sur_disque=true", Carnet.REUSSI to "relu"),
        Scenarios.STRUCTURE to listOf(Carnet.ECHEC to "le break ne s'ajoute pas au morceau : 4 parties (avant : 4)"),
        Scenarios.EFFETS to listOf(Carnet.FEU to "orange;saut à 3 s", Carnet.REUSSI to "égaliseur ajouté"),
        Scenarios.EXPORT to listOf(Carnet.MESURE to "octets=120000;secondes=8.0;duree=4.1;attendue=10.0;crete=-1.2", Carnet.FEU to "vert;", Carnet.REUSSI to "fichier relu"),
        Scenarios.LATENCE to listOf(Carnet.MESURE to "ms=41.0", Carnet.MESURE to "ms=38.5", Carnet.MESURE to "ms=52.0", Carnet.FEU to "vert;", Carnet.REUSSI to "41 ms"),
        Scenarios.DECROCHAGES to listOf(Carnet.MESURE to "bilan;decrochages=2;pire_bloc=0.40", Carnet.FEU to "rouge;2 décrochage(s)", Carnet.REUSSI to "lecture"),
    )

    @Test
    fun aMixLeftOnItsExportCardIsBroughtBackBeforeTheNextScenario() {
        val c = carnet()
        val s = Studio().apply { tab = "Mix"; exportShown = true }
        Passage(c, scenarios(s, c).etapes().filter { it.name == Scenarios.EFFETS }, crashText = { null }).run()
        val r = Scenarios.resultats(c.lines()).first { it.scenario.id == Scenarios.EFFETS }
        assertEquals(r.detail, Scenarios.PASSE, r.resultat)
        assertTrue(c.lines().any { it.kind == Carnet.NOTE && it.text.contains("carte d'export") })
    }

    /** Report 0.22.1-5: rapport.md said « 15 réussies, 2 ratées » while resume.md said 13/4; both say the scenarios' count. */
    @Test
    fun rapportMdGivesTheSameCountAsResumeMd() {
        val lines = made()
        val md = Rapport.markdown(lines, scenarios(Studio(), carnet()).etapes(), about, tout = true, scenarios = true)
        assertTrue(md, md.contains("**Verdict : ${Scenarios.verdict(lines)}**"))
    }

    @Test
    fun eachScenarioIsPassedFailedOrNotPlayed() {
        val r = Scenarios.resultats(made()).associateBy { it.scenario.id }
        assertEquals(Scenarios.PASSE, r.getValue(Scenarios.DEBUTANT).resultat)
        assertEquals(Scenarios.PASSE, r.getValue(Scenarios.ECRANS).resultat)
        assertEquals(Scenarios.ECHOUE, r.getValue(Scenarios.STRUCTURE).resultat)
        assertTrue(r.getValue(Scenarios.STRUCTURE).detail.contains("le break ne s'ajoute pas"))
        // Orange: it works, a number is to be watched; its reason is in the detail.
        assertEquals(Scenarios.PASSE, r.getValue(Scenarios.EFFETS).resultat)
        assertEquals(Feu.ORANGE, r.getValue(Scenarios.EFFETS).feu)
        assertTrue(r.getValue(Scenarios.EFFETS).detail, r.getValue(Scenarios.EFFETS).detail.contains("saut à 3 s"))
        assertEquals(Scenarios.PAS_JOUE, r.getValue(Scenarios.LIVE).resultat)
        // A red number fails a step that ended.
        assertEquals(Scenarios.ECHOUE, r.getValue(Scenarios.DECROCHAGES).resultat)
        assertEquals(listOf("latence_ms" to "41.00", "mesures" to "3"), r.getValue(Scenarios.LATENCE).mesures)
        assertEquals("120000", r.getValue(Scenarios.EXPORT).mesures.first { it.first == "octets" }.second)
        assertEquals(3L, r.getValue(Scenarios.EXPORT).secondes)
        assertEquals("6 passés, 2 échoués, ${Scenarios.LISTE.size - 8} pas joués", Scenarios.verdict(made()))
    }

    @Test
    fun theJsonHasTheVerdictTheLevelsAndEachScenarioWithItsNumbers() {
        val json = Scenarios.json(made(), about)
        assertEquals(json.count { it == '{' }, json.count { it == '}' })
        assertEquals(json.count { it == '[' }, json.count { it == ']' })
        for (part in listOf(
            "\"version\":\"1.2.3\"", "\"passage\":\"scenarios\"", "\"verdict\":\"6 passés, 2 échoués, ${Scenarios.LISTE.size - 8} pas joués\"", "\"tout_passe\":false",
            "\"id\":\"structure\"", "\"resultat\":\"échoué\"", "\"niveau\":\"pro\"", "\"feu\":\"orange\"", "\"latence_ms\":41", "\"decrochages\":2", "\"sur_disque\":\"true\"",
        )) assertTrue("$part in $json", json.replace(": ", ":").replace(" ", " ").contains(part) || json.replace("\": ", "\":").contains(part))
        assertEquals(Scenarios.LISTE.size, Regex("\"id\"").findAll(json).count())
    }

    @Test
    fun theSummaryIsInFrenchWithOneLineAScenario() {
        val md = Scenarios.resume(made(), about)
        assertTrue(md, md.contains("**Verdict : 6 passés, 2 échoués, ${Scenarios.LISTE.size - 8} pas joués**"))
        assertTrue(md, md.contains("- Niveau débutant : 2 sur ${Scenarios.LISTE.count { it.niveau == Scenarios.NIVEAU_DEBUTANT }}"))
        assertTrue(md, md.contains("- Niveau pro : 1 sur ${Scenarios.LISTE.count { it.niveau == Scenarios.NIVEAU_PRO }}"))
        assertTrue(md, md.contains("| Moyen : ajouter un break à la structure | moyen | ❌ échoué |"))
        assertTrue(md, md.contains("🟠 passé, à surveiller"))
        assertTrue(md, md.contains("| Pro : jouer puis arrêter le Live | pro | pas joué |"))
        assertTrue(md, md.contains("latence ms 41.00"))
        assertEquals(Scenarios.LISTE.size, md.lines().count { it.startsWith("| ") && !it.startsWith("| Scénario") })
    }

    @Test
    fun aRunWhereEverythingPassesSaysSo() {
        val all = logbook(*Scenarios.LISTE.map { it.id to listOf(Carnet.REUSSI to "ok") }.toTypedArray())
        assertEquals("${Scenarios.LISTE.size} passés, 0 échoué", Scenarios.verdict(all))
        assertTrue(Scenarios.json(all, about).contains("\"tout_passe\":true") || Scenarios.json(all, about).contains("\"tout_passe\": true"))
    }

    @Test
    fun theRedoPackHoldsTheFailedScenariosOnlyAndAllExist() {
        val ids = Scenarios.LISTE.map { it.id }.toSet()
        // Lot C2 (v23): 4 failures left; ProgrammeV23Test.theRedoPackHoldsTheFourV23FailuresOnly pins them.
        assertEquals(4, Scenarios.RATES_IDS.size)
        assertTrue(Scenarios.RATES_IDS.none { it in Scenarios.PASSES_V23 })
        assertTrue(Scenarios.RATES_IDS.all { it in ids })
        assertEquals(Scenarios.RATES_IDS, Scenarios.liste(Scenarios.RATES).map { it.id }.toSet())
        assertTrue("debutant" !in Scenarios.RATES_IDS)
    }

    @Test
    fun partOneOraclesTellTheFixedBugsFromTheOldOnes() {
        fun relu(s: Double, db: Double) = Relecture.Relu(s, db, 1080, 1920)
        // Three exports while playing: one file (0.22.1 gave three lengths).
        assertTrue(Scenarios.memesFichiers(listOf(relu(30.0, -1.0), relu(30.02, -1.2), relu(30.01, -1.1))))
        assertFalse(Scenarios.memesFichiers(listOf(relu(30.0, -1.0), relu(28.4, -1.0), relu(30.0, -1.0))))
        assertFalse(Scenarios.memesFichiers(listOf(relu(30.0, -1.0), relu(30.0, -3.0))))
        assertFalse(Scenarios.memesFichiers(listOf(relu(30.0, -1.0))))
        // The LUFS line names the Drop when the target aims at it, and only then.
        assertTrue(Scenarios.phraseLufsJuste("Drop : −10,6 LUFS au lieu de −9 : plus fort, le son s'écraserait.", cibleDrop = true))
        assertFalse(Scenarios.phraseLufsJuste("−10,6 LUFS au lieu de −9 : plus fort, le son s'écraserait.", cibleDrop = true))
        assertTrue(Scenarios.phraseLufsJuste("−15,2 LUFS au lieu de −14 : plus fort, le son s'écraserait.", cibleDrop = false))
        assertFalse(Scenarios.phraseLufsJuste("Drop : −15,2 LUFS au lieu de −14 : plus fort, le son s'écraserait.", cibleDrop = false))
        // The Live's names: one size (0.22.1: 13 and 11 sp side by side).
        assertTrue(Scenarios.memeTaille(listOf(12f, 12f, 12.2f)))
        assertFalse(Scenarios.memeTaille(listOf(13f, 11f, 13f)))
        assertFalse(Scenarios.memeTaille(emptyList()))
    }
}
