package com.pocketstudio.app.export

import com.pocketstudio.app.oneShare
import android.content.Intent
import android.media.MediaFormat
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import java.time.Duration

/**
 * Tour 9, series 2 (T19, blocker, seats e and f, Pro): after a long export (20 to 30 s on a loaded machine) no share
 * request was ever sent: « Partager » touched three times, no share menu, the tuto's last step « Partage ta musique »
 * never ticked. However long the song takes to make, once its files are there the share menu opens (once) and the
 * Guide's « Prêt à partager ? » is done: no time limit drops the share.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class Tour9LongShareTest {
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val engine = BenchEngine()

    @Before
    fun codec() {
        val passThrough = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addEncoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, passThrough))
        runCatching {
            androidx.core.content.FileProvider::class.java.declaredFields.filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && Map::class.java.isAssignableFrom(it.type) }
                .forEach { f -> f.isAccessible = true; synchronized(f.get(null)) { (f.get(null) as MutableMap<*, *>).clear() } }
        }
    }

    @After
    fun end() {
        engine.cancelAllRenders()
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        h.finish()
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** As the bench: [ms] go by in slices of 50 ms, the workers run meanwhile. */
    private fun pass(ms: Long) {
        var left = ms
        while (left > 0) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            runCatching { compose.mainClock.advanceTimeBy(50) }
            Thread.sleep(5)
            left -= 50
        }
        runCatching { compose.waitForIdle() }
    }

    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        pass(900)
    }

    /** The share menus Android was asked to open so far (the files each one sends). */
    private fun menus(): List<String> = buildList {
        while (true) {
            val next = shadowOf(h.app).nextStartedActivity ?: break
            if (next.action != Intent.ACTION_CHOOSER) continue
            @Suppress("DEPRECATION")
            val send = next.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
            @Suppress("DEPRECATION")
            val uris = send?.getParcelableArrayListExtra<android.net.Uri>(Intent.EXTRA_STREAM)
                ?: listOfNotNull(runCatching { send?.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM) }.getOrNull())
            add(uris.mapNotNull { it.lastPathSegment?.substringAfterLast('/') }.joinToString(", ").ifEmpty { "?" })
        }
    }

    @Test
    fun aThirtySecondShareStillOpensItsMenuAndTicksTheStepOnceAnAppIsPicked() {
        h.start(simple = false, build = {
            session.edit { StudioDrums.withDnbKit(TutoTarget.of("jump_up")!!.song.copy(name = "Mon projet 1")) }
        })
        pass(1500)
        tap(compose.oneShare())
        assertTrue("« Partager » in sight", shown("share_go"))
        // A loaded machine: the song takes 30 s to make.
        engine.renderMs = 30_000
        NativeEngine.sink = engine
        tap("share_go")
        assertTrue(shown("share_progress"))
        // The seat touched « Partager » again while it was made (three touches in all).
        repeat(2) {
            pass(5_000)
            if (shown(compose.oneShare())) runCatching { tap(compose.oneShare()) }
            if (shown("share_go")) runCatching { tap("share_go") }
        }
        val until = System.currentTimeMillis() + 120_000
        while (h.vm.export.value.running) {
            assertTrue("the export never ended: ${h.vm.export.value}", System.currentTimeMillis() < until)
            pass(500)
        }
        pass(3_000)
        val got = menus()
        assertNull("no error: ${h.vm.export.value}", h.vm.export.value.error)
        assertEquals("one share menu once the 30 s song is made: $got (${h.vm.export.value})", 1, got.size)
        assertTrue(got.single(), got.single().endsWith(".m4a"))
        assertEquals("one song made", 1, engine.renders)
        // SHARE-1 (replaces T19's tick at the export's end): the card is done once an app is picked in the menu.
        assertTrue("« Prêt à partager ? » still open while no app is picked", h.vm.project.value.guide.statusOf(TutoChecks.SHARED_CARD) != GuideStatus.DONE)
        ShareSent.picked()
        pass(1_000)
        assertEquals("« Prêt à partager ? » done once an app is picked", GuideStatus.DONE, h.vm.project.value.guide.statusOf(TutoChecks.SHARED_CARD))
    }
}
