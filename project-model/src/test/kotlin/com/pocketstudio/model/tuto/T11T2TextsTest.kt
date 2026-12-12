package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 11, lot T2: the tutorial's words, checked in every language. */
class T11T2TextsTest {
    private val areas = I18n.AREAS.filter { it.startsWith("tuto") }

    /** Every text of every course, French source (Facile and Pro). */
    private val frenchTexts: List<Pair<String, String>> = TutoCourse.STYLES.flatMap { s ->
        TutoCourse.of(s)!!.chapters.flatMap { c ->
            c.steps.flatMap { st -> listOfNotNull(st.text, st.textPro).map { "$s/${c.id}/${st.id}" to it } }
        }
    }

    /** The tutorial's texts of [lang], French key to shown text. */
    private val tables = HashMap<Lang, Map<String, String>>()
    private fun tuto(lang: Lang): Map<String, String> =
        tables.getOrPut(lang) { areas.flatMap { I18n.area(lang, it).entries }.associate { it.key to it.value } }

    /** D16: the app exports no separate tracks, so the end of a course does not promise them (24 courses, 14 languages). */
    @Test
    fun noCoursePromisesSeparateTracks() {
        val bad = mutableListOf<String>()
        for ((where, fr) in frenchTexts) {
            if (fr.contains("pistes séparées")) bad += "fr $where: $fr"
            for (lang in Lang.entries - Lang.FR) {
                val t = tuto(lang)[fr] ?: continue
                if (STEMS.any { t.contains(it, ignoreCase = true) }) bad += "${lang.code} $where: $t"
            }
        }
        assertTrue("${bad.size} texts promise separate tracks:\n" + bad.take(30).joinToString("\n"), bad.isEmpty())
    }

    /** HT-FIN: in hard techno, the End keeps the percussion, so its instruction names it (and every language says it). */
    @Test
    fun hardTechnoEndNamesThePercussion() {
        val step = TutoCourse.of("hard_techno")!!.chapters.flatMap { it.steps }.single { it.id == "make_fin" }
        assertTrue("keep: ${step.keep}", "perc" in step.keep.split(","))
        assertTrue("fr: ${step.text}", step.text.contains("percussion"))
        val missing = (Lang.entries - Lang.FR).filter { tuto(it)[step.text] == null }
        assertTrue("no translation in $missing", missing.isEmpty())
    }

    /** N12: a length said for the Intro is the Intro of the song the course builds. */
    @Test
    fun introLengthMatchesTheSong() {
        val bad = mutableListOf<String>()
        for (s in TutoCourse.STYLES) {
            val steps = TutoCourse.of(s)!!.chapters.flatMap { it.steps }
            val intro = steps.firstNotNullOfOrNull { it.song.ifEmpty { null } }?.split(",")?.firstOrNull { it.startsWith("Intro:") }
                ?.substringAfter(":")?.toInt() ?: continue
            for (st in steps) for (t in listOfNotNull(st.text, st.textPro)) {
                Regex("""Intro(?: \(| )(\d+) mesures""").findAll(t).forEach {
                    if (it.groupValues[1].toInt() != intro) bad += "$s/${st.id}: says ${it.groupValues[1]}, song $intro"
                }
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** N19: in Chinese, the tutorial calls the piano roll by the app's own name for it. */
    @Test
    fun chineseTutoNamesThePianoRollLikeTheApp() {
        val appName = I18n.table(Lang.ZH_CN)["Piano roll"]!!
        val zh = tuto(Lang.ZH_CN)
        val bad = frenchTexts.map { it.second }.distinct().filter { it.contains("piano roll", ignoreCase = true) }
            .mapNotNull { fr -> zh[fr]?.takeIf { appName !in it } }
        assertTrue("${bad.size} texts not saying $appName:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** FIN-3: a name quoted in an instruction (a pad, a button) is found, in every language, as the screen shows it. */
    @Test
    fun quotedNamesAreTheScreensNames() {
        val quoted = Regex("""«\s*([^«»]{1,40}?)\s*»""")
        val texts = TutoCourse.STYLES.flatMap { s ->
            TutoCourse.of(s)!!.chapters.flatMap { c -> listOfNotNull(c.why) + c.steps.flatMap { listOfNotNull(it.text, it.textPro, it.why) } }
        }.distinct()
        val bad = mutableListOf<String>()
        for (lang in Lang.entries - Lang.FR) {
            val table = I18n.table(lang)
            I18n.lang = lang
            for (fr in texts) {
                val shown = table[fr]?.takeIf { it.isNotEmpty() } ?: continue
                for (m in quoted.findAll(fr)) {
                    val name = m.groupValues[1].trim()
                    if (name.isEmpty() || name.any { it.isDigit() }) continue
                    val its = table[name]?.takeIf { it.isNotEmpty() } ?: continue
                    // A part (« Fin ») is shown under its section name (Japanese エンディング, not 終了).
                    val part = com.pocketstudio.model.Scene.shownLabel(name)
                    // A reading's label (« Volume : — » on the share sheet, Turkish « Ses ») is the screen's name too.
                    val label = table["$name : —"]?.split(':', '：')?.first()?.trim().orEmpty().ifEmpty { its }
                    if (listOf(name, its, part, label).none { shown.contains(it, ignoreCase = true) }) {
                        bad += "${lang.code} « $name » → « $its » not in: $shown"
                    }
                }
            }
        }
        I18n.lang = Lang.FR
        assertTrue("${bad.size} quoted names missing:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * FIN-1: a drum step that counts its cells (« touche les 4 cases ») counts the ones « Montre-moi » lays, not
     * cells already lit: the demonstration then shows every gesture the instruction asks for (both levels).
     */
    @Test
    fun countedCellsAreTheOnesTheDemoLays() {
        val count = Regex("""(\d+|deux|trois|quatre|cinq|six|sept|huit) (cases|coups)""")
        val words = mapOf("deux" to 2, "trois" to 3, "quatre" to 4, "cinq" to 5, "six" to 6, "sept" to 7, "huit" to 8)
        val bad = mutableListOf<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                val text = if (level == TutoLevel.Pro) s.textPro ?: s.text else s.text
                val before = p
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target, level) ?: p
                val n = count.findAll(text).mapNotNull { it.groupValues[1].toIntOrNull() ?: words[it.groupValues[1]] }.maxOrNull() ?: continue
                if (n < 2 || s.target.isBlank() || !(s.check.startsWith("changed:") || s.check.startsWith("lane:") || s.check == "fill" || s.check == "gap")) continue
                val lane = TutoChecks.laneOf(s.target)
                fun hits(q: com.pocketstudio.model.Project) = q.allScenes.mapIndexed { i, sc -> sc.drums.lanes.getOrNull(lane)?.hits?.keys.orEmpty().map { i to it } }.flatten().toSet()
                val laid = (hits(p) - hits(before)).size
                if (laid in 1 until n) bad += "$style ${level.code} ${s.id}: says $n, « Montre-moi » lays $laid: $text"
            }
        }
        assertTrue("${bad.size} steps count cells already lit:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** mo9-hi: in Hindi, a pad the tutorial names is called as the pad shows it (afrobeats, uk_garage, amapiano and all). */
    @Test
    fun hindiTutoNamesThePadsLikeTheApp() {
        val table = I18n.table(Lang.HI)
        val pads = PADS.mapNotNull { fr -> table[fr]?.let { fr to it } }
        assertTrue("pads without a Hindi name: ${PADS - pads.map { it.first }.toSet()}", pads.size == PADS.size)
        val hi = tuto(Lang.HI)
        val bad = frenchTexts.mapNotNull { (where, fr) ->
            val shown = hi[fr] ?: return@mapNotNull null
            val missing = pads.filter { (name, its) ->
                // « Charley » alone, not the « Charley ouvert » pad.
                Regex("""(?<![\p{L}-])${Regex.escape(name)}(?![\p{L}-]| ouvert)""").containsMatchIn(fr) &&
                    !shown.contains(its, ignoreCase = true)
            }
            missing.takeIf { it.isNotEmpty() }?.let { "$where ${it.map { p -> p.second }}: $shown" }
        }
        assertTrue("${bad.size} Hindi texts not naming the pad:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    companion object {
        /** The drum pads' French names, as the kits show them. */
        val PADS = listOf("Kick", "Caisse", "Clap", "Charley", "Charley ouvert", "Rim", "Shaker", "Log drum", "Tom médium", "Tom grave", "Tom aigu", "Conga")
        /** « separate tracks » as each translation of the formats step wrote it. */
        val STEMS = listOf(
            "separate tracks", "getrennte Spuren", "pistas separadas", "tracce separate", "faixas separadas", "aparte sporen",
            "osobne ścieżki", "trek terpisah", "ayrı kanallar", "مسارات منفصلة", "अलग-अलग ट्रैक्स", "分割トラック", "트랙별 파일", "分轨",
        )
    }
}
