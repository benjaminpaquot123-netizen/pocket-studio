package com.pocketstudio.model.tuto

import com.pocketstudio.model.guide.GuideSheets
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Lot REP-TUTO-3: the words of the courses, in French and in the 14 languages. */
class RepTuto3WordsTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun json(file: File): Map<String, String> =
        (flat(file.readText()) as Map<*, *>).entries.associate { it.key.toString() to it.value.toString() }

    /** A flat JSON object of strings, read without the app's catalogue (which drops the file names). */
    private fun flat(text: String): Any = kotlinx.serialization.json.Json.parseToJsonElement(text).let { e ->
        (e as kotlinx.serialization.json.JsonObject).mapValues { (_, v) -> (v as kotlinx.serialization.json.JsonPrimitive).content }
    }

    /** The tutorial's texts of [lang]: file name to its entries. */
    private fun tuto(lang: String): Map<String, Map<String, String>> =
        File("src/main/resources/i18n/$lang").listFiles()!!.filter { it.name == "tuto.json" || it.name.startsWith("tuto_") }.associate { it.name to json(it) }

    private fun guide(lang: String) = json(File("src/main/resources/i18n/$lang/guide.json"))

    private fun none(what: String, bad: List<String>) = assertTrue("$what (${bad.size}):\n" + bad.joinToString("\n") { it.take(220) }, bad.isEmpty())

    private fun steps(style: String) = TutoCourse.of(style)!!.chapters.flatMap { it.steps }

    /** TUTOA-66: « quand le tuto parle du volume, il ne cite pas « Fais-moi un morceau ». » */
    @Test
    fun theLoudnessStepNamesNoButtonTheUserDidNotTouch() {
        none("loudness steps naming « Fais-moi un morceau »", TutoCourse.STYLES.flatMap { st ->
            steps(st).filter { it.check.startsWith("loudness") && "Fais-moi un morceau" in it.text + it.textPro.orEmpty() + it.why }.map { "$st/${it.id}" }
        })
    }

    /** TUTOA-20: « En arabe, la consigne « première case » dit de quel côté elle est (à gauche). » */
    @Test
    fun theArabicFirstCellSaysItsSide() =
        none("no side", tuto("ar").flatMap { (f, m) -> m.values.filter { "أول خانة" in it && "اليسار" !in it }.map { "$f: $it" } })

    /** T17-119: one word for the timeline, the app's own tab name. */
    @Test
    fun theGermanTimelineHasOneName() =
        none("another word", tuto("de").flatMap { (f, m) -> m.values.filter { "Zeitleiste" in it }.map { "$f: $it" } })

    /** T17-141: a hint whose list may hold one cell never says « las casillas 16 ». */
    @Test
    fun aSpanishHintReadsRightForOneCell() {
        val listed = tuto("es").flatMap { (_, m) -> m.entries }.filter { Regex("cases %(\\d\\$)?s").containsMatchIn(it.key) }
        assertEquals("the hints that list cells", 3, listed.size)
        none("plural only", listed.filter { Regex("casillas %").containsMatchIn(it.value) }.map { it.value })
    }

    /** T12-66: « Le son que le tuto annonce porte le nom que je lis sur la piste. » */
    @Test
    fun theSoundSaidIsTheOneTheTrackShows() {
        // « crée la piste Mélodie (un « Supersaw ») »: the first quoted name in the brackets right after the track's name.
        val said = Regex("crée la piste [^(.:«]*\\((?:son |un |une )?« ([^»]+) »")
        var seen = 0
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (s in steps(style).filter { it.check.startsWith("notes:") }) {
                val name = listOfNotNull(s.text, s.textPro).firstNotNullOfOrNull { said.find(it) }?.groupValues?.get(1) ?: continue
                seen++
                val role = s.check.removePrefix("notes:").substringBefore(':')
                val (p, track) = TutoChecks.partTrack(target.blank(), role, target) ?: run { bad += "$style/${s.id}: no track"; null } ?: continue
                val shown = GuideSheets.tabSoundName(p.track(track))
                if (shown != name) bad += "$style/${s.id}: says « $name », the track shows « $shown »"
            }
        }
        assertTrue("sounds said: $seen", seen >= 30)
        none("another name", bad)
    }

    /** T17-143: a cell is cited by its number in the bar (1 to 16), the number the grid shows, never by its beat's. */
    @Test
    fun theCellsCitedAreNumberedAsTheGridNumbersThem() =
        none("beats called cells", TutoCourse.STYLES.flatMap { st -> steps(st).filter { "cases numérotées" in it.text + it.textPro.orEmpty() }.map { "$st/${it.id}" } })

    /** TUTOA-49: the Turkish texts use the app's own words, « %16 » and never « 16 % ». */
    @Test
    fun theTurkishTextsUseOneWordPerThing() {
        val wrong = listOf(Regex("bu tarz"), Regex("[Kk]aydırıcı"), Regex("\\d ?% swing"))
        none("other words", (tuto("tr") + ("guide.json" to guide("tr"))).flatMap { (f, m) -> m.values.filter { v -> wrong.any { it.containsMatchIn(v) } }.map { "$f: $it" } })
    }

    /** TUTOA-49: the Dutch texts name things as the app does (« Zang », « Galm », « loop »). The guide's come from make_guides.py (its test holds them). */
    @Test
    fun theDutchTextsUseTheAppsWords() {
        val wrong = listOf(Regex("(?<!gated )\\b[Rr]everb"), Regex("tabblad ‘Stem’"), Regex("\\b[Ll]us\\b"), Regex("die (de bas|de piano|hem|elkaar) antwoord(t|en)\\b"), Regex("antwoordt hem\\b"))
        none("other words", tuto("nl").flatMap { (f, m) -> m.values.filter { v -> wrong.any { it.containsMatchIn(v) } }.map { "$f: $it" } })
    }

    /** T12-24: « nappe » is « خلفية هادئة » in Arabic, as in the rest of the app; « باد » stays the pad one taps. */
    @Test
    fun theArabicNappeIsNotAPad() {
        val nappe = Regex("(?<!\\p{L})nappes?(?!\\p{L})", RegexOption.IGNORE_CASE)
        val quoted = Regex("«[^»]*»")
        val left = listOf("قناة الباد", "مسار الباد")
        none("« باد » for a nappe", tuto("ar").flatMap { (f, m) ->
            m.entries.filter { (k, v) ->
                nappe.containsMatchIn(k.replace(quoted, "")) && "pad" !in k.replace(quoted, "") &&
                    "باد" in left.fold(v.replace(quoted, "")) { a, b -> a.replace(b, "") }
            }.map { "$f: ${it.value}" }
        })
    }

    /** MOTS-AR: « fill » is a drum fill, never the bare « حشوة » (a stuffing, a filling). */
    @Test
    fun theArabicFillSaysItIsDrums() {
        val bare = Regex("حشو(ة|ات)(?! (ال)?(طبول|تومز))")
        none("bare word", (tuto("ar") + ("guide.json" to guide("ar"))).flatMap { (f, m) -> m.values.filter { bare.containsMatchIn(it) }.map { "$f: $it" } })
    }
}
