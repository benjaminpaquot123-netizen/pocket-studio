package com.pocketstudio.app.export

import android.content.Intent
import android.media.MediaFormat
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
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
 * Tour 9, series 3 (T19, blocker, seats e and f, Pro, the tuto's last chapter on Mix): « Partager » from the thumb bar,
 * from the top bar and from Mix's own button made the file (« Sauvegardé dans Musique › BenStudio ») and opened no
 * share menu. Acceptance: « Je touche Partager, où que ce soit : le menu d'Android s'ouvre avec mon fichier. » Each entry
 * is touched the way the seats did, the tuto running on its share step, and each opens one chooser with the file.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class Tour9ShareEveryEntryTest {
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
        com.pocketstudio.app.tuto.TutoHints.reset()
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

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

    /** Pro, the tuto on its last step (« Partage ton morceau »), on Mix, as seats e and f were. */
    private fun startOnMix() {
        val course = TutoCourse.of("techno")!!
        val all = course.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val share = all.last { it.check == "shared" }
        h.start(simple = false, build = {
            session.edit { StudioDrums.withDnbKit(TutoTarget.of("techno")!!.song.copy(name = "Mon projet 1")) }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", TutoLevel.Pro, current = share.id, done = all.map { it.id }.toSet() - share.id))
        })
        pass(1500)
        if (club) h.vm.chooseLoudnessTarget(com.pocketstudio.model.TargetChoice.CLUB)
        tap("tab_Mix")
        pass(500)
    }

    private var club = false

    private fun waitExport() {
        val until = System.currentTimeMillis() + 120_000
        while (h.vm.export.value.running || h.vm.export.value.sharing) {
            assertTrue("the export never ended: ${h.vm.export.value}", System.currentTimeMillis() < until)
            pass(300)
        }
        pass(2_000)
    }

    private fun throughTheSheet(entry: String, rename: Boolean = false) {
        startOnMix()
        NativeEngine.sink = engine
        assertTrue("$entry in sight", shown(entry))
        tap(entry)
        assertTrue("$entry: « Partager » of the sheet in sight", shown("share_go"))
        // Seat e (#233-#236): the song's name written again before « Partager » (it renames the project too).
        if (rename) {
            compose.onNodeWithTag("share_name", useUnmergedTree = true).performTextReplacement("Phrygian Drop")
            pass(500)
        }
        tap("share_go")
        waitExport()
        val got = menus()
        assertEquals("$entry: one share menu with the file: $got (${h.vm.export.value})", 1, got.size)
        assertTrue(got.single(), got.single().endsWith(".m4a"))
    }

    @Test
    fun theThumbBarsShareOpensTheMenu() = throughTheSheet("thumb_share")

    // MISC-07 (principle 14): upright, the top bar's ⤴ moves to the thumb's bar; lying, the top bar keeps it.
    @Test
    @Config(qualifiers = "w852dp-h392dp-land-hdpi")
    fun theTopBarsShareOpensTheMenu() = throughTheSheet("top_share")

    @Test
    fun theThumbBarsShareOpensTheMenuOnceTheSongIsRenamed() = throughTheSheet("thumb_share", rename = true)

    @Test
    @Config(qualifiers = "w852dp-h392dp-land-hdpi")
    fun theTopBarsShareOpensTheMenuOnceTheSongIsRenamed() = throughTheSheet("top_share", rename = true)

    /** Seat e (#229): the master's target on « Club · −8 LUFS » (the tuto's loudness step) before the share. */
    @Test
    fun theThumbBarsShareOpensTheMenuWithTheClubTarget() {
        club = true
        throughTheSheet("thumb_share", rename = true)
    }

    /** Seat e: German, an 8" tablet, letters at 130 %. */
    @Test
    @Config(qualifiers = "w600dp-h1006dp-port-hdpi", fontScale = 1.3f)
    fun theThumbBarsShareOpensTheMenuOnATabletInGermanAt130() {
        com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.DE
        try { throughTheSheet("thumb_share", rename = true) } finally { com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.FR }
    }

    @Test
    fun mixsOwnShareOpensTheMenu() {
        startOnMix()
        NativeEngine.sink = engine
        h.vm.exportWav()
        waitExport()
        menus()
        assertTrue("Mix's « Partager » in sight", shown("share"))
        tap("share")
        pass(1000)
        val got = menus()
        assertEquals("Mix's « Partager »: one share menu with the file: $got (${h.vm.export.value})", 1, got.size)
    }

    /**
     * SHARE-1 (Mix's own « Partager »): « J'annule le partage depuis Mix : l'étape Partager n'est pas cochée ; je choisis
     * une appli : elle l'est. » Replaces Mix's tick before the menu (tour 9 T19's shareReady(…, "Mix")).
     */
    @Test
    fun mixsOwnShareTicksTheStepOnlyOnceAnAppIsPicked() {
        startOnMix()
        NativeEngine.sink = engine
        h.vm.exportWav()
        waitExport()
        menus()
        tap("share")
        pass(1000)
        assertEquals("Mix's « Partager »: one share menu", 1, menus().size)
        assertTrue("« Prêt à partager ? » ticked although no app was picked (menu cancelled)",
            !h.vm.project.value.guide.statusOf("share.ready").settled)
        ShareSent.picked()
        pass(1000)
        assertTrue("« Prêt à partager ? » not ticked once an app was picked", h.vm.project.value.guide.statusOf("share.ready").settled)
    }
}
