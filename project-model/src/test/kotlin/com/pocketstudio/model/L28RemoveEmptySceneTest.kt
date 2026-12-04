package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Lot L28, REV-73: an empty scene left between two full ones could not be taken out.
 * Acceptance: « On peut supprimer une scène vide. »
 */
class L28RemoveEmptySceneTest {
    /** A (a kick), B empty but named, C (a snare); the song plays A then C. */
    private fun project(): Project {
        val a = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.sanitized().renameScene(0, "Intro")
        val withB = a.switchScene(1).renameScene(1, "Vide")
        val withC = withB.switchScene(2).let { it.copy(drums = it.drums.toggle(1, 4)) }.sanitized().renameScene(2, "Drop")
        return withC.switchScene(0).copy(song = listOf(SongPart(0), SongPart(2))).sanitized()
    }

    @Test
    fun theEmptySceneGoesAndTheOthersCloseUp() {
        val p = project()
        assertEquals(3, p.allScenes.size)
        val r = p.removeEmptyScene(1)
        assertNotNull("an empty scene can go", r)
        val q = r!!
        assertEquals(2, q.allScenes.size)
        assertEquals("Drop", q.allScenes[1].label)
        assertEquals("the song still plays Intro then Drop", listOf(0, 1), q.song.map { it.scene })
        assertEquals(p.allScenes[2].drums.lanes[1].hits, q.allScenes[1].drums.lanes[1].hits)
        assertEquals("Intro still shown", 0, q.scene)
    }

    @Test
    fun theSceneShownCanGoToo() {
        val q = project().switchScene(1).removeEmptyScene(1)!!
        assertEquals(2, q.allScenes.size)
        assertEquals("the one before it is shown", 0, q.scene)
        assertEquals("Intro", q.allScenes[q.scene].label)
    }

    @Test
    fun aFullOrUsedSceneStays() {
        val p = project()
        assertNull("not empty", p.removeEmptyScene(0))
        assertNull("played by the song", p.copy(song = p.song + SongPart(1)).removeEmptyScene(1))
        assertNull("out of range", p.removeEmptyScene(7))
    }
}

/** Fresh review: an empty scene with no name used to take the last full scene with it. */
class L28RemoveUnnamedEmptySceneTest {
    @Test
    fun anUnnamedEmptySceneTakesNothingElseWithIt() {
        var p = Project().sanitized()
        p = p.copy(drums = p.drums.toggle(0, 0)).switchScene(1).switchScene(2)
        p = p.copy(drums = p.drums.toggle(1, 4)).renameScene(2, "Drop").switchScene(0)
        p = p.copy(song = listOf(SongPart(0), SongPart(2))).sanitized()
        val full = p.allScenes[2].drums
        val q = p.removeEmptyScene(1)
        org.junit.Assert.assertNotNull("an empty scene can go", q)
        org.junit.Assert.assertEquals(2, q!!.allScenes.size)
        org.junit.Assert.assertEquals("the full scene is still there", full, q.allScenes[1].drums)
        org.junit.Assert.assertEquals("Drop", q.allScenes[1].label)
    }
}
