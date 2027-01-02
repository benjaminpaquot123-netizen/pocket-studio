package com.pocketstudio.model.tuto

import com.pocketstudio.model.allScenes
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.partSteps
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SEA-13 (MORCEAU-7): « Quand j'ajoute la partie Montée (Build-up), elle entre avec la longueur que dit la consigne,
 * pas 1 mesure. » Seat Bb#163 saw « F · Build-up × 1 · 1 Takt » where chapter 10 and the map said 4 bars. In every
 * tutorial and level: at the step that puts the parts in the song, the part that builds up, added as « + F · Montée »
 * does it (insertSongPart), comes into the song with the bars the step says (« 4 pour la Montée »), at least 4.
 */
class Morceau7BuildUpLengthTest {
    private val saidForIt = Regex("""(\d+) (?:mesures )?pour la Montée|la Montée (\d+)\)""")

    @Test
    fun theBuildUpComesIntoTheSongWithTheBarsTheStepSays() {
        val bad = mutableListOf<String>()
        var seen = 0
        var stated = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.values()) {
            val target = TutoTarget.of(style)!!
            var p = target.blank()
            val builds = linkedSetOf<String>()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.build.isNotEmpty()) builds += s.check.removePrefix("part:").substringBeforeLast(':')
                if (s.check.startsWith("song:order")) {
                    val text = s.textPro?.takeIf { level == TutoLevel.Pro && it.isNotEmpty() } ?: s.text
                    val said = saidForIt.find(text)?.groupValues?.drop(1)?.firstOrNull { it.isNotEmpty() }?.toInt()
                    for (label in builds) {
                        val scene = p.allScenes.indexOfFirst { it.label == label }
                        if (scene < 0) continue
                        seen++
                        if (said != null) stated++
                        val added = p.copy(song = emptyList()).insertSongPart(0, scene)
                        val bars = added.partSteps(added.song[0]) / added.stepsPerBar
                        if (bars < 4 || (said != null && bars != said)) {
                            bad += "$style/${level.name}/${s.id}: « + $label » comes with $bars bar(s), the step says ${said ?: "nothing"}"
                        }
                    }
                }
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
        }
        assertTrue("build-ups added to a song: $seen, with a length said: $stated", seen >= 30 && stated >= 1)
        assertTrue("${bad.size} of $seen:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
