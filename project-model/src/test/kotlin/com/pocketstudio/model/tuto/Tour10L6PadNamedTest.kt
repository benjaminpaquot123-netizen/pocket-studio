package com.pocketstudio.model.tuto

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, D05: the pad the step's words name (« sur le pad « Rim » ») is the one it checks (and the one « Je le
 * fais » opens): its name on the grid, the sound placed there, is the one the words quote.
 */
class Tour10L6PadNamedTest {
    private fun checked(s: TutoStep): String? {
        val c = s.check
        return when {
            c == "fill" -> TutoChecks.fillRole(s)
            c.startsWith("lane:") -> c.removePrefix("lane:").substringBefore(':')
            else -> null
        }?.takeIf { r -> StarterWizard.Role.entries.any { it.id == r } }
    }

    /** The name on the pad of [lane]: the sound placed there, else the kit's own voice (as the app's padName reads it). */
    private fun shown(p: Project, lane: Int): String? =
        p.drums.lanes.getOrNull(lane)?.sample?.name?.takeIf { it.isNotBlank() }?.let { DefaultNames.shownOnPad(it) }
            ?: if (p.padVoices[lane] != null) null else DefaultNames.KIT_VOICES.getOrNull(lane)

    @Test
    fun theNamedPadIsTheCheckedOne() {
        val wrong = ArrayList<String>()
        var seen = 0
        val padRe = Regex("""pads? « ([^»]+?) »""")
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (ch in TutoCourse.of(style)!!.chaptersFor(level)) for (s in ch.steps) {
                if (s.manual || s.listening || s.check == "shared") continue
                val role = checked(s)
                if (role != null) {
                    val quoted = padRe.findAll(s.textFor(level)).map { it.groupValues[1].trim() }.toList()
                    val o = TutoPlay.play(s, p, target, level)
                    // The pad « Montre-moi » lays the step on (a cell it adds), else the role's own pad.
                    val lane = TutoChecks.lanesOf(role, target).sorted().firstOrNull { l ->
                        val after = o.project.drums.lanes.getOrNull(l)?.hits.orEmpty()
                        val before = p.drums.lanes.getOrNull(l)?.hits.orEmpty()
                        after.any { (k, h) -> before[k] != h }
                    } ?: TutoChecks.laneOf(role)
                    // The pad the words name, as the grid shows it once the step is played.
                    val name = shown(o.project, lane)
                    if (quoted.isNotEmpty() && name != null) {
                        seen++
                        if (quoted.none { q -> q.equals(name, true) || name.startsWith(q, true) || q.startsWith(name, true) })
                            wrong += "$style/$level ${ch.id}/${s.id}: checks pad $lane « $name », the words name $quoted"
                    }
                    p = o.project
                } else p = TutoPlay.play(s, p, target, level).project
            }
        }
        assertEquals(wrong.joinToString("\n"), emptyList<String>(), wrong)
        assertTrue("only $seen steps name their pad", seen >= 10)
    }
}
