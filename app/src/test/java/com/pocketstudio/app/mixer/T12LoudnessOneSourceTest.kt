package com.pocketstudio.app.mixer

import com.pocketstudio.app.export.shareExportLufs
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.model.Project
import com.pocketstudio.model.TargetChoice
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * T12-05: the loudness announced for a song is the same in Mix (« Volume visé ») and where it is shared,
 * for every target, in a project with a style or played inside a course: both read [LoudnessTargets.of].
 */
class T12LoudnessOneSourceTest {
    private fun mixShows(p: Project, course: String?): Float? = TargetPick.of(p, course).let { LoudnessTargets.shown(it.choice, it.styleLufs, it.freeLufs) }

    @Test
    fun mixAndShareAnnounceTheSameLoudness() {
        val base = Project(mixVersion = Project.MIX_V2)
        for (style in listOf<String?>("trap", "techno", "pop", null)) for (course in listOf<String?>(null, "trap", "dnb")) {
            for (choice in TargetChoice.values()) {
                val p0 = base.copy(style = style)
                val p = p0.copy(mixer = LoudnessTargets.choose(p0.mixer, choice, -9.6f))
                val one = LoudnessTargets.of(p, course)
                assertEquals("mix, $style in $course, $choice", one, mixShows(p, course))
                // Share reads LoudnessTargets.of itself today: this line guards a future copy of the target, the mix line is the proof.
                assertEquals("share, $style in $course, $choice", one?.toDouble(), shareExportLufs(p, course))
            }
        }
    }
}
