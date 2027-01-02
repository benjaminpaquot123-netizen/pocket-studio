package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.SoundMarks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-76A (C18-rythme-433): ☆ on one sound more than « Favoris » keeps. */
@RunWith(RobolectricTestRunner::class)
class C18t76aFavorisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun noPack() {
        PackStore.dir(app).deleteRecursively()
    }

    /** [kept] sounds starred before, then the kit's sound 3 starred: the list before, the list after. */
    private fun starredOneMore(kept: Int): Pair<List<String>, List<String>> {
        // Real sounds of a pack: since S-n10-4 (« une ☆ d'un son disparu ne compte plus ») a star without its sound takes no room.
        val before = (1..kept).map { "pack:mine/s$it" }
        val sounds = (1..kept).joinToString(",") { """{"file":"s$it","kind":"kick","name":"s$it"}""" }
        File(PackStore.dir(app), "mine").mkdirs()
        File(PackStore.dir(app), "mine/pack.json").writeText("""{"id":"mine","name":"Mine","sounds":[$sounds],"version":1}""")
        val prefs = SoundLibraryViewModel::class.java.getDeclaredMethod("marksPrefs").also { it.isAccessible = true }
        (prefs.invoke(SoundLibraryViewModel(app)) as android.content.SharedPreferences).edit().putString("favorites", SoundMarks.write(before)).commit()
        val vm = SoundLibraryViewModel(app)
        assertEquals("the favourites before", before, vm.favorites.value)
        vm.toggleFavorite(SoundRef.Kit(3))
        return before to vm.favorites.value
    }

    @Test
    fun control_oneMoreStarErasesNoneOfTheOthers() = starredOneMore(SoundMarks.MAX_FAVORITES - 1).let { (before, after) ->
        assertTrue("$after", after.containsAll(before) && after.size == before.size + 1)
    }

    @Test
    fun aStarOnAFullListErasesNoOldFavourite() = starredOneMore(SoundMarks.MAX_FAVORITES).let { (before, after) ->
        assertEquals("favourites gone without a word", emptyList<String>(), before - after.toSet())
    }

    /** The star refused is told, wherever it was touched; the ones that fit say nothing. */
    @Test
    fun aStarRefusedSaysTheListIsFull() {
        starredOneMore(SoundMarks.MAX_FAVORITES)
        val said = org.robolectric.shadows.ShadowToast.getTextOfLatestToast().orEmpty()
        assertTrue("said: $said", "favoris" in said && "${SoundMarks.MAX_FAVORITES}" in said)
    }

    @Test
    fun control_aStarThatFitsSaysNothing() {
        starredOneMore(SoundMarks.MAX_FAVORITES - 1)
        assertEquals(null, org.robolectric.shadows.ShadowToast.getTextOfLatestToast())
    }
}
