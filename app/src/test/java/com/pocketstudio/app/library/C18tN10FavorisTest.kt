package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.SoundMarks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot C18T-N10, point 5 (rest of C18-rythme-433): « Les ☆ de sons d'un pack supprimé ne prennent plus de place dans mes
 * 200 favoris, et ils reviennent si je réinstalle le pack. »
 */
@RunWith(RobolectricTestRunner::class)
class C18tN10FavorisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val stars = List(SoundMarks.MAX_FAVORITES) { "pack:mine/s$it" }

    @Before
    @After
    fun noPack() {
        PackStore.dir(app).deleteRecursively()
    }

    /** With every starred sound: since S-n10-4 (« une ☆ d'un son disparu ne compte plus ») one the pack does not have takes no room. */
    private fun installPack() {
        val sounds = stars.indices.joinToString(",") { """{"file":"s$it","kind":"kick","name":"s$it"}""" }
        File(PackStore.dir(app), "mine").mkdirs()
        File(PackStore.dir(app), "mine/pack.json").writeText("""{"id":"mine","name":"Mine","sounds":[$sounds],"version":1}""")
    }

    private fun starred(before: List<String>): SoundLibraryViewModel {
        val prefs = SoundLibraryViewModel::class.java.getDeclaredMethod("marksPrefs").also { it.isAccessible = true }
        (prefs.invoke(SoundLibraryViewModel(app)) as android.content.SharedPreferences).edit().putString("favorites", SoundMarks.write(before)).commit()
        return SoundLibraryViewModel(app)
    }

    /** Two hundred stars in a pack no longer there: one more fits, the others wait for their pack, even the app closed meanwhile. */
    @Test
    fun theStarsOfADeletedPackLeaveTheirRoomAndComeBack() {
        val vm = starred(stars)
        vm.toggleFavorite(SoundRef.Kit(3))
        assertTrue("one more star: ${vm.favorites.value.take(2)}", "kit:3" in vm.favorites.value)
        assertEquals("nothing said", null, org.robolectric.shadows.ShadowToast.getTextOfLatestToast())
        installPack()
        val again = SoundLibraryViewModel(app)
        assertEquals("all there once the pack is back", listOf("kit:3") + stars, again.favorites.value)
    }

    /** Control: the pack there, the list is full and says so. */
    @Test
    fun control_thePackThereTheListIsFull() {
        installPack()
        val vm = starred(stars)
        vm.toggleFavorite(SoundRef.Kit(3))
        assertEquals(stars, vm.favorites.value)
        assertTrue("favoris" in org.robolectric.shadows.ShadowToast.getTextOfLatestToast().orEmpty())
    }
}
