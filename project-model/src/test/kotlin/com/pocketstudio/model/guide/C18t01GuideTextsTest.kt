package com.pocketstudio.model.guide

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-01: C18-langues-28 (« Avec une piste, je lis « 1 piste ». ») and V1-152 (the Guide's words on a line of notes). */
class C18t01GuideTextsTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private fun build(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    @Test
    fun theHeaderSaysOneTrackInTheSingular() {
        val full = Project()
        val header = GuideAnalyzer.analyze(full.copy(tracks = full.tracks.take(1), audioTracks = emptyList())).header
        assertFalse(header, Regex("(^|\\D)1 pistes").containsMatchIn(header))
        assertTrue(header, " 1 piste " in header)
    }

    @Test
    fun theHeaderStillCountsSeveralTracks() {
        val header = GuideAnalyzer.analyze(build("techno")).header
        assertTrue(header, Regex(" · \\d+ pistes · ").containsMatchIn(header))
    }

    private fun NoteClip.flat() = copy(notes = notes.map { it.copy(velocity = 0.8f) })

    /** Every style's bass, as the assistant makes it and with its life taken out: no rule count, no code, what is fine and what to do. */
    @Test
    fun theAdviceOnTheBassIsInPlainWords() {
        val good = ArrayList<String>()
        val bad = ArrayList<String>()
        for (style in StarterWizard.STYLES) {
            val p = build(style.id)
            val flat = p.copy(synthNotes = p.synthNotes.flat(), scenes = p.scenes.map { s -> s.copy(synthNotes = s.synthNotes.flat(), trackNotes = s.trackNotes.mapValues { it.value.flat() }) })
            for (project in listOf(p, flat)) GuideAnalyzer.analyze(project).fact("melody.bass")?.let { (if (it.severity == GuideSeverity.INFO) good else bad) += it.text }
        }
        assertTrue("both cases are met", good.isNotEmpty() && bad.isNotEmpty())
        val coded = (good + bad).filter { "règle" in it || Regex("\\bM\\d+").containsMatchIn(it) }.distinct()
        assertEquals("", coded.joinToString("\n"))
        assertTrue(bad.first(), bad.all { "À faire : " in it })
    }
}
