package com.pocketstudio.app.human

import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot 32's remainder: the course's kit card does not show « Dans la file d'attente » as something that went wrong. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class C18t57aTutoKitQueueTest : HumanTester("c18t57a-kit") {
    @After
    fun noCatalogue() {
        TutoTestHooks.packs = null
    }

    private val turn = "Tout se télécharge en ce moment. Dans la file d'attente : Techno."
    private val failed = "« Techno » n'a pas pu se télécharger."

    private fun card(message: String): String {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone", "font" to "100", "mode" to "pro", "amenee" to "tuto:techno:1")).first
        val s = TutoTarget.of("techno")!!.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        TutoTestHooks.packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) })), message = message))
        begin(o)
        amenee("tuto:techno:1", File.createTempFile("c18t57a", ".txt").apply { deleteOnExit() })
        assertTrue("the kit card is there", centerOf("tuto_kit") != null)
        return screenLines().joinToString("\n")
    }

    @Test
    fun theQueueIsNotShownAsAnError() = card(turn).let { assertTrue(it, "file d'attente" !in it) }

    @Test
    fun controlAFailureIsStillSaidBesideTheQueue() = card("$turn\n$failed").let { assertTrue(it, failed in it) }
}
