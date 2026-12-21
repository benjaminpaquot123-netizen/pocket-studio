package com.pocketstudio.app.human

import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ShareSent
import com.pocketstudio.app.export.WavExporter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 16, T16-01: on a phone, an app picked in Android's share menu is told to the app ([ShareSent.picked]), which
 * then says the song left and ticks the tutorial's step. The bench's menu only wrote a note: the seat saw « rien n'a
 * été envoyé » after picking WhatsApp. Closing the menu still sends nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchShareMenuPicksTest : HumanTester("sharepick") {
    /** Where the bench itself says the button is: « bouton « WhatsApp » @ x,y ». */
    private fun button(name: String): String? = screenLines().firstOrNull { "« $name »" in it }?.substringAfter("@ ")?.replace(",", " ")

    private fun openMenu(context: android.content.Context, file: File) {
        assertTrue("the share menu opens", WavExporter.share(context, file))
        act("attends 0.5")
        assertTrue("the menu is in sight\n" + screenLines().joinToString("\n"), button("WhatsApp") != null)
        assertFalse("nothing picked yet", ShareSent.picked.value)
    }

    @Test
    fun anAppPickedInTheMenuIsToldToTheApp() = pick()

    /** The same in the next app opened in this JVM: the app listens to the menu once per process. */
    @Test
    fun andInTheNextAppOfTheSameProcess() = pick()

    private fun pick() {
        // FileProvider keeps the folders of the app of the test before.
        androidx.core.content.FileProvider::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && Map::class.java.isAssignableFrom(it.type) }
            .forEach { f -> f.isAccessible = true; synchronized(f.get(null)) { (f.get(null) as MutableMap<*, *>).clear() } }
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        begin()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File(context.cacheDir, "exports").apply { mkdirs() }.resolve("essai.m4a").apply { writeBytes(ByteArray(64)) }
        openMenu(context, file)
        act("retour")
        assertTrue("the menu is closed", button("WhatsApp") == null)
        assertFalse("the menu closed with no app picked", ShareSent.picked.value)
        openMenu(context, file)
        act("touche ${button("WhatsApp")}")
        assertTrue("the menu is closed", button("WhatsApp") == null)
        assertTrue("WhatsApp picked in the menu: the app was never told", ShareSent.picked.value)
    }
}
