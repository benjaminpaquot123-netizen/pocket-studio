package com.pocketstudio.app.library

import com.pocketstudio.app.settings.GuidePage
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectJson
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** REV-L1032: the language changed in the Réglages, the guide of the song already open reads in the new one. */
class RepGuideSongLanguageTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    /** The guide the assistant writes for [style], every line of it, in the language of the moment. */
    private fun guide(style: StarterWizard.Style): List<GuidePage> {
        val plan = StarterWizard.planFor(style, style.lines.map { it.role }.toSet(), StarterWizard.defaultParts(style), style.melody.acid != null)
        return songGuide(
            style.name, plan, inKey = true, song = songSummary(style, plan), acid = plan.acid.isNotEmpty(),
            acidMoves = style.id == "acid_house", sweeps = true,
        )
    }

    private fun List<GuidePage>.read() = map { it.title to it.lines.toList() }

    /** The song saved, then opened again another day. */
    private fun saved(pages: List<GuidePage>): List<GuidePageText> =
        ProjectJson.decode(ProjectJson.encode(GuideStart.begin(Project(), GuideStart.SONG, pages.toSongGuide()))).guide.songGuide

    @Test
    fun theOpenSongsGuideFollowsTheLanguage() {
        for (style in StarterWizard.STYLES) {
            I18n.lang = Lang.FR
            val french = guide(style)
            val kept = saved(french)
            assertEquals(style.id, french.read(), kept.toGuidePages().read())
            for (lang in listOf(Lang.EN, Lang.AR, Lang.KO, Lang.PT_BR)) {
                I18n.lang = lang
                val expected = guide(style).read()
                assertNotEquals(french.read(), expected)
                assertEquals("${style.id} in $lang", expected, kept.toGuidePages().read())
            }
        }
    }

    @Test
    fun aSongMadeInAnotherLanguageReadsInFrenchToo() {
        val house = StarterWizard.style("house")!!
        I18n.lang = Lang.DE
        val kept = saved(guide(house))
        I18n.lang = Lang.FR
        assertEquals(guide(house).read(), kept.toGuidePages().read())
    }

    /** What an older app saved (its text alone) is still read, as it was written. */
    @Test
    fun anOlderSongKeepsItsText() {
        val old = listOf(GuidePageText("Ton morceau House est prêt", listOf("Intro, Groove, Drop.")))
        I18n.lang = Lang.EN
        assertEquals(listOf("Ton morceau House est prêt" to listOf("Intro, Groove, Drop.")), old.toGuidePages().read())
    }
}
