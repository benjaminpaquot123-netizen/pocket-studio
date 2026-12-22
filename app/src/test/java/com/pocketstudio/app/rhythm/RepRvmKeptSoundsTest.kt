package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Favorites
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot REP-RVM, L-C3: « Annuler la suppression d'un favori garde aussi un autre favori ajouté entre-temps. » */
@RunWith(RobolectricTestRunner::class)
class RepRvmKeptSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun open() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        for (name in names()) vm.deleteSynthFavorite(names().indexOf(name))
        vm.dismissNotice()
    }

    private fun names() = vm.favorites.value.synth.map { it.name }
    private fun keep(name: String, cutoff: Float) {
        vm.setSynthParam(0, cutoff)
        vm.saveSynthFavorite(name)
    }

    @Test
    fun undoingADeletionKeepsAFavouriteAddedMeanwhile() {
        keep("A", 0.1f); keep("B", 0.2f)
        val a = vm.favorites.value.synth[0]
        vm.deleteSynthFavorite(0)
        keep("C", 0.3f)
        assertTrue(vm.canUndoFavoriteDelete)
        vm.undoFavoriteDelete()
        assertEquals(listOf("A", "B", "C"), names())
        assertEquals(a, vm.favorites.value.synth[0])
        assertFalse(vm.canUndoFavoriteDelete)
    }

    @Test
    fun undoingAReplacingRenameKeepsAFavouriteAddedMeanwhile() {
        keep("A", 0.1f); keep("B", 0.2f)
        val before = vm.favorites.value.synth
        vm.renameSynthFavorite(1, "A")
        vm.resolveKeptNameClash("A")
        keep("C", 0.3f)
        vm.undoFavoriteDelete()
        assertEquals(listOf("A", "B", "C"), names())
        assertEquals(before, vm.favorites.value.synth.take(2))
    }

    @Test
    fun aNameTakenMeanwhileLosesNeitherSound() {
        keep("A", 0.1f)
        val old = vm.favorites.value.synth[0].sound
        vm.deleteSynthFavorite(0)
        keep("A", 0.9f)
        val new = vm.favorites.value.synth[0].sound
        vm.undoFavoriteDelete()
        assertEquals("two sounds, two names", 2, names().toSet().size)
        assertEquals(setOf(old, new), vm.favorites.value.synth.map { it.sound }.toSet())
        assertEquals("the one kept since has the name", new, vm.favorites.value.synth.single { it.name == "A" }.sound)
    }

    @Test
    fun aFullListLosesNothing() {
        for (k in 0 until Favorites.MAX) keep("S$k", k / 60f)
        vm.deleteSynthFavorite(0)
        keep("New", 0.99f)
        vm.undoFavoriteDelete()
        assertEquals(Favorites.MAX, names().size)
        assertTrue("the sound added meanwhile stays", "New" in names())
        assertTrue("said", vm.notice.value != null)
    }
}
