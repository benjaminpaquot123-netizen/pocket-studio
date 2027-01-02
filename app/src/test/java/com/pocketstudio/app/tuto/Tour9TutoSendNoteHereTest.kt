package com.pocketstudio.app.tuto

import android.os.Looper
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (U23): the send note is drawn in the effects box the step opened. Once that strip's
 * send was made, the note said « <other strip> : à régler ici » there, in a box that is not the other strip's. « à
 * régler ici » names the strip whose box shows the note, and only it.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoSendNoteHereTest {
    private class MemoryStore : TutoStore {
        val saved = HashMap<String, TutoProgress>()
        override fun load(projectId: String) = saved[projectId]
        override fun save(projectId: String, progress: TutoProgress?) {
            if (progress == null) saved.remove(projectId) else saved[projectId] = progress
        }
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private val scope = MainScope()

    @After
    fun end() {
        scope.cancel()
        TutoHints.send = null
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun hereIsTheStripWhoseBoxShowsTheNote() {
        val target = TutoTarget.of("house")!!
        val song = target.song.copy(mixer = target.song.mixer.copy(channels = target.song.mixer.channels.map { c -> c.copy(sends = c.sends.map { 0f }) }))
        val flow = MutableStateFlow<Project>(song)
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = MemoryStore(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        idle()
        c.start("house", TutoLevel.Pro)
        val ch = c.ui.value!!.chapters.indexOfFirst { it.steps.any { s -> s.id == "reverb" } }
        c.goTo(ch, c.ui.value!!.chapters[ch].steps.indexOfFirst { it.id == "reverb" })
        idle(100)
        assertEquals("reverb", c.ui.value!!.current.id)
        val go = c.place()!!
        val first = go.effects!!
        val bus = go.send!!
        // The box the step opened (AppRoot sets it so at the step's start).
        TutoHints.send = first to bus
        val chans = TutoChecks.sendChannels(flow.value, bus, c.ui.value!!.current)
        assertTrue("two strips: $chans", chans.size == 2 && first in chans)
        val other = chans.first { it != first }
        val before = c.sendNote()!!
        assertEquals("one strip is « here » before: $before", 1, Regex("à régler ici").findAll(before).count())

        // The first strip's send made, the box still open on it.
        flow.value = flow.value.copy(mixer = flow.value.mixer.copy(channels = flow.value.mixer.channels.mapIndexed { i, s ->
            if (i == first) s.copy(sends = s.sends.mapIndexed { b, v -> if (b == bus) 0.5f else v }) else s
        }))
        idle(100)
        val after = c.sendNote()!!
        assertFalse("no other strip is « here » in the first strip's box: $after", "à régler ici" in after)
        assertTrue("the other strip comes next: $after", "ensuite" in after)

        // Opened on the other strip's box, the note says « here » for it.
        TutoHints.send = other to bus
        val there = c.sendNote()!!
        assertTrue("here on the other strip's box: $there", "à régler ici" in there)
        assertTrue(Mixer.CHANNELS > other)
    }
}
