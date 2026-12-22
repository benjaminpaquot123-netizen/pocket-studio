package com.pocketstudio.model.tuto

import com.pocketstudio.model.instrumentTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-TUTO-3, INTRO-MOTS and FIN-MOTS: « Quand je touche « Écouter » sur l'Intro ou la Fin, j'entends les instruments
 * que le texte dit, ni plus ni moins. » Both ways: every brick said is heard, every brick heard is said; the same for the
 * bricks the steps where the user makes them keep.
 */
class RepTuto3PartsSayWhatPlaysTest {
    /** What each word says plays: at least one of these roles. */
    private val drums = mapOf(
        "kick" to setOf("kick"), "rumble" to setOf("rumble"), "clap" to setOf("clap"), "caisse" to setOf("snare"),
        "charley ouvert" to setOf("open_hat"), "charley" to setOf("hat", "open_hat"), "tic" to setOf("hat"),
        "shaker" to setOf("hat", "perc", "perc2"), "tom" to setOf("tom"), "ride" to setOf("ride"),
        "rim" to setOf("perc", "snare"), "bois" to setOf("perc", "perc2"), "clic" to setOf("perc"), "toc" to setOf("perc", "perc2"),
        "zap" to setOf("perc"), "percussion" to setOf("perc", "perc2", "tom"), "güira" to setOf("hat", "perc2"),
    )

    /** These words alone say a whole drum kit. */
    private val kit = listOf("batterie", "rythme", "909")
    private val melodic = mapOf(
        "303" to setOf("acid"), "basse" to setOf("bass"), "808" to setOf("bass"),
        "nappe" to setOf("pad"), "accords" to setOf("pad"), "ambiance" to setOf("pad"), "guitare" to setOf("pad"), "orgue" to setOf("pad"),
        "cordes" to setOf("pad", "lead"), "stab" to setOf("pad", "lead"), "boucle" to setOf("pad"), "piano" to setOf("pad", "lead"),
        "mélodie" to setOf("lead"), "riff" to setOf("lead"), "cloche" to setOf("lead"), "voix" to setOf("lead"),
    )

    private fun said(text: String, words: Set<String>) = words.filter { Regex("(?<!\\p{L})$it(?=s?(?!\\p{L}))", RegexOption.IGNORE_CASE).containsMatchIn(text) }

    /** The clauses of [text] that say what plays, and those that say what does not. */
    private fun clauses(text: String): Pair<String, String> {
        val bare = text.substringAfter(" : ").replace(Regex("\\([^)]*\\)"), "").replace("Basse", "").replace(Regex("Sur la carte.*"), "")
        val gone = Regex("(?<!\\p{L})(?:(?:sans|plus de)(?!\\p{L})[^.;:]*(?<!\\p{L})ni(?!\\p{L})[^.;:,]*|(?:sans|ni|plus de)(?!\\p{L})[^.;:,]*)|[^.;:]*s'en vont", RegexOption.IGNORE_CASE)
        return bare.replace(gone, " ") to gone.findAll(bare).joinToString(" ") { it.value }
    }

    private fun wrong(text: String, plays: Set<String>): List<String> {
        val (here, gone) = clauses(text)
        val out = ArrayList<String>()
        val all = drums + melodic
        val words = said(here, all.keys)
        val whole = kit.any { it in here }
        for (w in words) if (all.getValue(w).none { it in plays }) out += "says « $w »"
        if (whole && plays.none { it == "kick" || it == "snare" }) out += "says the drums"
        val covered = words.flatMap { all.getValue(it) }.toSet()
        for (r in plays) {
            val drum = r !in setOf("acid", "bass", "pad", "lead")
            // The « 909 » alone is its own kit: the zap on a percussion pad is none of it.
            val inKit = drum && whole && (r !in setOf("perc", "perc2") || kit.any { it != "909" && it in here })
            if (r !in covered && !inKit) out += "does not say $r"
        }
        for (w in said(gone, all.keys)) if (w !in words && all.getValue(w).all { it in plays } && w != "charley") out += "says no « $w »"
        return out
    }

    /** The bricks that sound in what [step] plays; a part's crash is no brick. */
    private fun sounding(style: String, step: TutoStep): Set<String> {
        val target = TutoTarget.of(style)!!
        val p = TutoChecks.example(step, target)!!.after
        val edge = setOf(TutoChecks.CRASH_LANE) - target.style.lines.map { it.role.lane }.toSet()
        // Toms on the last beat only are the short fill that ends the part, no brick.
        val fill = TOMS.filter { l -> p.drums.lanes[l].hits.keys.all { it >= p.drums.steps - 4 } }
        val lanes = p.drums.lanes.indices.filter { it !in edge && it !in fill && p.drums.lanes[it].hits.isNotEmpty() }
            .map { l -> if (l in TOMS && target.style.lines.none { it.role.lane == l }) "tom" else TutoChecks.roleOfLane(l, target) }
        val tracks = p.instrumentTracks.filter { it.notes.notes.isNotEmpty() }.map { TutoChecks.roleOf(p, it.id) }
        val acid = if (p.acid.steps.take(p.acid.length).any { it.gate }) listOf("acid") else emptyList()
        return (lanes + tracks + acid).filterNotNull().map { if (it == "pad2") "pad" else it }.toSet()
    }

    private fun check(ids: List<String>, plays: (String, TutoStep) -> Set<String>?) {
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (s in TutoCourse.of(style)!!.chapters.flatMap { it.steps }.filter { it.id in ids }) {
            val heard = plays(style, s) ?: continue
            val w = wrong(s.text, heard)
            if (w.isNotEmpty()) bad += "$style ${s.id}: $w\n    « ${s.text} »\n    $heard"
        }
        assertTrue("${bad.size} steps:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** INTRO-MOTS. */
    @Test
    fun theIntroHeardIsTheIntroSaid() = check(listOf("map_intro")) { style, s -> sounding(style, s) }

    /** FIN-MOTS. */
    @Test
    fun theFinHeardIsTheFinSaid() = check(listOf("map_fin")) { style, s -> sounding(style, s) }

    /** INTRO-MOTS, FIN-MOTS and TUTOA-41: the bricks the user leaves in the part are the ones the text says. */
    @Test
    fun thePartMadeIsThePartSaid() = check(listOf("make_intro", "make_fin", "make_pont")) { _, s ->
        s.keep.takeIf { it.isNotBlank() }?.split(',')?.map { it.trim() }?.toSet()
    }

    private companion object {
        /** The low, middle and high toms' pads. */
        val TOMS = 7..9
    }

    /** « La Fin reprend l'Intro » is said only where both play the same bricks. */
    @Test
    fun aFinThatTakesTheIntroBackHasItsBricks() {
        val bad = TutoCourse.STYLES.mapNotNull { style ->
            val steps = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
            val fin = steps.find { it.id == "map_fin" }?.takeIf { "reprend l'Intro" in it.why.orEmpty() } ?: return@mapNotNull null
            val (a, b) = sounding(style, fin) to sounding(style, steps.first { it.id == "map_intro" })
            if (a == b) null else "$style: Fin $a, Intro $b"
        }
        assertEquals(emptyList<String>(), bad)
    }
}
