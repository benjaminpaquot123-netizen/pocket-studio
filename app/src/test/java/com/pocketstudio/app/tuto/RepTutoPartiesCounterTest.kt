package com.pocketstudio.app.tuto

import com.pocketstudio.model.tuto.TutoLevel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot REP-TUTO-PARTIES, ETAPE-3SUR5: the chapter's counter counts the new steps, and going from one part to the next never
 * says « Déjà fait ! » on a part not heard yet.
 */
@RunWith(RobolectricTestRunner::class)
class RepTutoPartiesCounterTest {
    private val scope = MainScope()

    @After
    fun end() = scope.cancel()

    private fun walk(style: String, steps: List<String>) {
        for (level in TutoLevel.entries) {
            val t = RepTuto1Course(scope, style, level)
            t.goTo(steps.first { it.startsWith("map_") })
            val chapter = t.ui.chapters[t.ui.chapter]
            assertEquals("$style ${level.name}: the counter's total", steps, chapter.steps.map { it.id })
            for ((i, id) in steps.withIndex()) {
                if (id == "brick" || id == "map_phrases") continue
                assertEquals("$style ${level.name}", id, t.at)
                assertEquals("$style ${level.name} $id: the counter", i, t.ui.step)
                assertFalse("$style ${level.name} $id: « Déjà fait » before it is heard", t.ui.already)
                t.hear()
                t.next()
            }
            assertEquals("$style ${level.name}", "map_phrases", t.at)
        }
    }

    @Test
    fun acidTechnoCountsEveryPart() = walk(
        "acid_techno",
        listOf("brick", "map_intro", "map_intro2", "map_drop", "map_break", "map_montee", "map_drop2", "map_fin", "map_phrases"),
    )

    @Test
    fun houseCountsEveryPart() = walk(
        "house",
        listOf("map_intro", "map_montee", "map_drop", "map_break", "map_drop2", "map_fin", "map_phrases"),
    )
}
