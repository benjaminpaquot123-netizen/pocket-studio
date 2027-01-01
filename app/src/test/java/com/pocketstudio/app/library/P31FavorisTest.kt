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
import org.robolectric.shadows.ShadowToast
import java.io.File

/** Lot P-31: the stars, as [SoundLibraryViewModel] keeps them. */
@RunWith(RobolectricTestRunner::class)
class P31FavorisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun noPack() {
        PackStore.dir(app).deleteRecursively()
        ShadowToast.reset()
    }

    private fun installPack(sounds: List<String>) {
        File(PackStore.dir(app), "mine").mkdirs()
        val list = sounds.joinToString(",") { """{"file":"$it","kind":"kick","name":"$it"}""" }
        File(PackStore.dir(app), "mine/pack.json").writeText("""{"id":"mine","name":"Mine","sounds":[$list],"version":1}""")
    }

    private fun starred(before: List<String>): SoundLibraryViewModel {
        val prefs = SoundLibraryViewModel::class.java.getDeclaredMethod("marksPrefs").also { it.isAccessible = true }
        (prefs.invoke(SoundLibraryViewModel(app)) as android.content.SharedPreferences).edit().putString("favorites", SoundMarks.write(before)).commit()
        return SoundLibraryViewModel(app)
    }

    /** S-n10-4: « Une ☆ refusée me dit pourquoi, et une ☆ d'un son disparu ne compte plus. » */
    @Test
    fun theStarOfASoundGoneFromItsPackTakesNoRoom() {
        installPack(listOf("s0"))
        val vm = starred(List(SoundMarks.MAX_FAVORITES) { "pack:mine/s$it" })
        vm.toggleFavorite(SoundRef.Kit(3))
        assertTrue("one more star fits: ${vm.favorites.value.take(2)}", "kit:3" in vm.favorites.value)
        assertEquals("nothing said", null, ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun theStarOfADeletedSoundOfMineTakesNoRoom() {
        val vm = starred(List(SoundMarks.MAX_FAVORITES) { "mine:gone$it" })
        vm.toggleFavorite(SoundRef.Kit(3))
        assertTrue("one more star fits: ${vm.favorites.value.take(2)}", "kit:3" in vm.favorites.value)
    }

    @Test
    fun theLastStarOfAllRefusedSaysWhy() {
        val all = List(SoundMarks.MAX_KEPT) { "pack:gone/s$it" }
        val vm = starred(all)
        vm.toggleFavorite(SoundRef.Kit(3))
        assertEquals("control: refused", all.size, vm.favorites.value.size)
        val said = ShadowToast.getTextOfLatestToast().orEmpty()
        assertTrue("it says why: « $said »", "favoris" in said && "${SoundMarks.MAX_KEPT}" in said)
    }

    /** V1-168: « Annuler » puts the star back where it was. */
    @Test
    fun aStarGivenBackIsWhereItWas() {
        val vm = starred(listOf("kit:1", "kit:2", "kit:3"))
        vm.toggleFavorite(SoundRef.Kit(2))
        assertEquals(listOf("kit:1", "kit:3"), vm.favorites.value)
        vm.toggleFavorite(SoundRef.Kit(2))
        assertEquals(listOf("kit:1", "kit:2", "kit:3"), vm.favorites.value)
    }
}
