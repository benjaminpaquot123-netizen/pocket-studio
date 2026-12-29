package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C18T-43 (V1-017, V1-074, V1-006, V1-063): a message at the bottom of the screen lay over the page's own buttons.
 * The page makes room for it: nothing that can be touched is under the message.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class C18t43NoticeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    @Suppress("UNCHECKED_CAST")
    private fun flow(name: String): MutableStateFlow<String?> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(h.vm) as MutableStateFlow<String?>

    private fun say(text: String, lengthen: Boolean = false) {
        compose.runOnIdle { flow("_notice").value = text; if (lengthen) flow("_noticeLengthen").value = text }
        assertTrue("the message shows", shell.reached(5_000) { shell.has("notice") })
        shell.idle(600)
    }

    private fun inside(n: SemanticsNode, tag: String): Boolean = generateSequence(n) { it.parent }.any { Tour6Shell.tagOf(it) == tag }

    /** What can be touched and lies under the card [tag] (its own buttons apart). */
    private fun under(tag: String): List<String> {
        val card = shell.bounds(tag)!!.deflate(1f)
        return shell.touchables().filter { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f && !inside(it, tag) && it.boundsInRoot.overlaps(card) }.map(Tour6Shell::name)
    }

    /** V1-017. */
    @Test
    fun theWrittenMelodysMessageCoversNoButton() {
        h.start()
        shell.tap("tab_Sons")
        shell.idle(600)
        say(tr("Mélodie écrite : 8 mesures dans la tonalité du morceau, dans la partie %s. « Annuler » la retire.", "Intro"))
        assertEquals(emptyList<String>(), under("notice"))
        shell.tap("sons_Acide")
        shell.idle(600)
        say(tr("Mélodie écrite : 8 mesures dans la tonalité du morceau, dans la partie %s. « Annuler » la retire.", "Intro"))
        assertEquals(emptyList<String>(), under("notice"))
        assertTrue("the generator is there", shell.has("acid_generate"))
    }

    /** V1-074. */
    @Test
    fun theSongIsTooLongMessageCoversNoPart() {
        h.start()
        say(tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", "1:12"), lengthen = true)
        assertEquals(emptyList<String>(), under("notice"))
    }

    /** V1-074, in the mode simple. */
    @Test
    fun theSongIsTooLongMessageCoversNoPartInTheModeSimple() {
        h.start(simple = true)
        say(tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", "1:12"), lengthen = true)
        assertEquals(emptyList<String>(), under("notice"))
    }

    /** V1-006. */
    @Test
    fun aFavoritesMessageLeavesTheKeysFreeAndGoesAtTheFirstTouch() {
        val keys = "mode_keyboard"
        h.start(simple = true)
        shell.tap("tab_simple_Clavier")
        shell.idle(600)
        compose.runOnIdle { h.vm.saveSynthFavorite("Mon son") }
        assertTrue("the message shows", shell.reached(5_000) { shell.has("notice") })
        shell.idle(600)
        assertEquals(emptyList<String>(), under("notice"))
        assertTrue("the keys are there", shell.has(keys))
        assertTrue("the message lies over the keys", !shell.bounds("notice")!!.deflate(1f).overlaps(shell.bounds(keys)!!))
        shell.tap("notice_close")
        shell.idle(600)
        assertNull("one « Compris » closes it", h.vm.notice.value)
        assertTrue(!shell.has("notice"))
    }
}
