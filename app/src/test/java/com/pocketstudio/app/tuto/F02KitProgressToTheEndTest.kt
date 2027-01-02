package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lot F02, TUTOA-21 (tour 3, seat lotB/d: « chargement 0 % puis la carte disparaît, le kit reste Studio »).
 * « Quand je télécharge le kit du tuto, je vois la progression jusqu'au bout puis le nouveau kit, ou un message si ça
 * échoue. » The techno kit is three packs: the bar never goes back when one of them lands, it reaches 100 %, and the
 * card stays (at 100 %) while the sounds go on the pads, until the kit is decided. The failure's message: D17(b).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F02KitProgressToTheEndTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "techno"
    private val target = TutoTarget.of(style)!!
    private val packs = MutableStateFlow(PacksUi())
    private val gate = CountDownLatch(1)

    private val entries: List<PackEntry> by lazy {
        val s = target.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 3_000_000, 12) }
    }
    private val installed: List<PackManifest> by lazy {
        val kinds = target.style.lines.map { it.role.packKind }.distinct()
        entries.map { e -> PackManifest(e.id, e.name, sounds = kinds.map { k -> PackSound("$k.flac", k, "$k ${e.id}") }) }
    }

    private class Sink : com.pocketstudio.engine.CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: com.pocketstudio.engine.CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4_800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            com.pocketstudio.engine.ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(9_600)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun end() {
        gate.countDown()
        com.pocketstudio.engine.NativeEngine.sink = null
        TutoTestHooks.packs = null
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun await(what: String, timeoutMs: Long = 20_000, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!ok()) {
            idle(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time (kit \"${runCatching { progress().kit }.getOrNull()}\", card ${has("tuto_kit")})" }
        }
    }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun percent(): Int? {
        val n = compose.onAllNodesWithTag("tuto_kit_progress", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull() ?: return null
        val text = n.config.getOrElseNullable(SemanticsProperties.Text) { null }?.joinToString("").orEmpty()
        return Regex("(\\d+)").find(text)?.value?.toInt()
    }
    private fun readToTheEnd() {
        repeat(12) {
            if (compose.onAllNodesWithTag("tuto_text_more", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) return
            compose.onNodeWithTag("tuto_text_more").performClick()
            compose.mainClock.advanceTimeBy(600)
            compose.waitForIdle()
        }
    }
    private fun progress(): TutoProgress = PrefsTutoStore(h.app).load(h.vm.projectId)!!
    private fun padsWithSamples(): Set<Int> = h.vm.project.value.drums.lanes.withIndex().filter { it.value.sample != null }.map { it.index }.toSet()
    private fun ready(installed: List<PackManifest> = emptyList(), downloading: Map<String, Float> = emptyMap()) =
        PacksUi(IndexState.Ready(PackIndex(entries)), installed, downloading)
    private fun files(of: List<PackManifest>) {
        val flac = File("../scripts/bench/oracles-niveaux/pistes-separees/ne-tient-pas/etat/partage/Trois.flac").takeIf { it.exists() }
            ?: File("scripts/bench/oracles-niveaux/pistes-separees/ne-tient-pas/etat/partage/Trois.flac")
        of.forEach { m -> m.sounds.forEach { s -> com.pocketstudio.app.library.PackStore.file(h.app, m.id, s).apply { parentFile!!.mkdirs(); writeBytes(flac.readBytes()) } } }
    }

    @Test
    fun theBarGoesToTheEndThenTheKit() {
        assertTrue("the techno kit is several packs", entries.size >= 2)
        val first = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).first().steps.first().id
        packs.value = ready()
        TutoTestHooks.packs = packs
        TutoTestHooks.player = null
        h.start(simple = false, build = {
            // The sounds wait at the gate: the card's time while they go on the pads.
            tutoKitDecodeForTest = { _ -> gate.await(20, TimeUnit.SECONDS); Pcm(FloatArray(4800) { 0.4f * kotlin.math.sin(it * 0.07f) }, 1, 48_000) }
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, done = setOf(first)))
        })
        await("panel") { has("tuto_panel") || has("tuto_kit") }
        com.pocketstudio.engine.NativeEngine.sink = Sink()
        await("the kit's card") { has("tuto_kit") }
        compose.mainClock.advanceTimeBy(1_100L)
        compose.waitForIdle()
        readToTheEnd()
        compose.onNodeWithTag("tuto_kit_download").apply { runCatching { performScrollTo() } }.performClick()
        compose.waitForIdle()

        val seen = mutableListOf<Int>()
        fun look(what: String) {
            compose.waitForIdle()
            val p = percent()
            assertTrue("$what: the bar is shown (seen $seen)", p != null)
            seen += p!!
        }
        val ids = entries.map { it.id }
        packs.value = ready(downloading = ids.associateWith { 0f }); look("start")
        packs.value = ready(downloading = ids.associateWith { if (it == ids[0]) 0.95f else 0.5f }); look("the first pack ahead")
        // The first pack lands; the others still about half way.
        files(installed.take(1))
        packs.value = ready(installed.take(1), ids.drop(1).associateWith { 0.55f }); look("one pack landed")
        packs.value = ready(installed.take(1), ids.drop(1).associateWith { 0.9f }); look("the others at 90 %")
        // All landed: the sounds go on the pads (held at the gate).
        files(installed)
        packs.value = ready(installed)
        repeat(5) { idle(50); compose.waitForIdle() }
        look("all landed, the sounds going on the pads")
        println("TUTOA-21: seen $seen, kit \"${progress().kit}\"")
        assertTrue("the bar never goes back: $seen", seen.zipWithNext().all { (a, b) -> b >= a })
        assertEquals("the bar reaches the end: $seen", 100, seen.last())
        assertEquals("the kit is not decided yet", "", progress().kit)

        gate.countDown()
        await("kit decided") { progress().kit.isNotEmpty() }
        await("the card goes once the kit is on") { !has("tuto_kit") }
        assertEquals(TutoProgress.KIT_PACK, progress().kit)
        assertEquals(TutoKit.sounds(target, installed).keys, padsWithSamples())
    }
}
