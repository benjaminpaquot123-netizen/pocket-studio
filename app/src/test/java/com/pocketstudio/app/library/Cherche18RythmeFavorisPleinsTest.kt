package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.SoundMarks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** CHERCHE-18, zone « rythme »: ☆ on one sound more than « Favoris » keeps. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeFavorisPleinsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** [kept] sounds starred before, then the kit's sound 3 starred: the list before, the list after. */
    private fun starredOneMore(kept: Int): Pair<List<String>, List<String>> {
        val before = (1..kept).map { "pack:mine/s$it" }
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
}
