package com.pocketstudio.app.journey

/**
 * A user's path through the app, touch by touch, by the screens' test tags (docs/TESTS-REELS.md,
 * « Parcours »). One copy for every place it runs: on the emulator with the real app and engine
 * (androidTest: JourneyTest, EnduranceTest), in Robolectric (test: JourneyPathsTest, the same
 * touches on the app without its engine, so that a renamed tag fails in seconds rather than on
 * the emulator), and inside « BenStudio Test » on the phone (docs/PLAN-TEST-APK.md). What it does
 * on the screen goes through a [JourneyDriver]: the compose test rule's (sharedTest) or the
 * in-app one (src/benTest). Waits by looking again and again (the app runs in between), never by
 * a fixed pause.
 */
class Journey(private val driver: JourneyDriver, private val log: (String) -> Unit = {}) {
    /** The waits' clock: the wall clock less the time the app spent in the background ([JourneyDriver.pauseMs]). */
    private fun now() = System.currentTimeMillis() - driver.pauseMs

    fun exists(tag: String): Boolean = driver.count(tag, merged = false) > 0

    /** Waits for something tagged [tag] (work off the main thread, a screen rebuilt). */
    fun await(tag: String, timeoutMs: Long = 15_000) {
        awaitAny(tag, timeoutMs = timeoutMs)
    }

    /** Something tagged [tag] is on screen and takes a touch (not greyed). */
    fun enabledHere(tag: String): Boolean = exists(tag) && runCatching { driver.enabled(tag) }.getOrDefault(false)

    /** Waits for one of [tags] on screen and not greyed; the first one. */
    fun awaitEnabled(vararg tags: String, timeoutMs: Long = 15_000): String {
        val end = now() + timeoutMs
        while (true) {
            tags.firstOrNull { enabledHere(it) }?.let { return it }
            check(now() < end) { "nothing enabled tagged ${tags.joinToString(" or ")} after $timeoutMs ms" }
            idle(50)
        }
    }

    /** Waits for one of [tags]; the first one there. */
    fun awaitAny(vararg tags: String, timeoutMs: Long = 15_000): String {
        val end = now() + timeoutMs
        while (true) {
            var problem: Throwable? = null
            tags.firstOrNull { t -> runCatching { exists(t) }.onFailure { problem = it }.getOrDefault(false) }?.let { return it }
            check(now() < end) { "nothing tagged ${tags.joinToString(" or ")} after $timeoutMs ms" + (problem?.let { " ($it)" } ?: "") }
            idle(50)
        }
    }

    /** Waits while [tag] is on screen. */
    fun awaitGone(tag: String, timeoutMs: Long = 15_000) {
        val end = now() + timeoutMs
        while (runCatching { exists(tag) }.getOrDefault(true)) {
            check(now() < end) { "$tag still there after $timeoutMs ms" }
            idle(50)
        }
    }

    /** A short wait that lets the app work (Robolectric's main looper too). */
    fun idle(ms: Long) = driver.idle(ms)

    /**
     * A touch on [tag], scrolled to first when it is out of sight. While a screen changes (a
     * crossfade), the leaving one still holds a copy of the button: the touch waits for one only.
     */
    fun tap(tag: String, timeoutMs: Long = 15_000) = press(tag, timeoutMs, long = false)

    /** A long press on [tag], reached as [tap] reaches its target (lot C2, D7: a part's menu on the timeline). */
    fun longPress(tag: String, timeoutMs: Long = 15_000) = press(tag, timeoutMs, long = true)

    private fun press(tag: String, timeoutMs: Long, long: Boolean) {
        // The opening (BrandIntro, under 5 s) covers the app at each start: a touch would only skip it.
        awaitGone("intro", timeoutMs)
        await(tag, timeoutMs)
        val end = now() + timeoutMs
        while (runCatching { driver.count(tag, merged = true) }.getOrDefault(0) != 1) {
            check(now() < end) { "$tag is not there once after $timeoutMs ms" }
            idle(50)
        }
        settled(tag, end)
        log((if (long) "long press " else "tap ") + tag)
        // Always into view: a node half past a scrolling row's edge counts as displayed, and a
        // touch at its centre lands off the screen (Sons' chips on a narrow phone).
        runCatching { driver.scrollTo(tag) }
        if (long) driver.longClick(tag) else driver.click(tag)
    }

    /**
     * Waits until [tag] stops moving: a sheet still sliding in puts the button somewhere else
     * than where the touch lands (on a device the touch then hits the scrim and only closes the
     * sheet). Two reads 100 ms apart at the same place, with a real size.
     */
    private fun settled(tag: String, end: Long) {
        var last: androidx.compose.ui.geometry.Rect? = null
        val seen = ArrayList<String>()
        while (now() < end) {
            val read = runCatching { driver.bounds(tag) }
            val now = read.getOrNull()
            if (now != null && now == last && now.width > 0f && now.height > 0f) return
            // Some devices report no bounds at all for these nodes (the CI emulator: all zero): nothing to wait for.
            if (now != null && now == last && now.width == 0f && now.height == 0f) return
            if (seen.size < 6) seen += read.fold({ "$it" }, { "${it.javaClass.simpleName}: ${it.message?.take(80)}" })
            last = now
            idle(100)
        }
        // Never still: say what moved (or why the node could not be read) in the device's log.
        log("$tag never settled: $seen")
    }

    /** The tags on screen that match [pattern] (the keys of a keyboard, the cells of a grid). */
    fun tagsMatching(pattern: Regex): List<String> = driver.tags(pattern)

    // --- The paths -------------------------------------------------------------------------------

    /**
     * A first launch: the welcome, then the guided song ([guided]: « Simple ou Pro ? » ([simple] or
     * Pro), the assistant opens) or « Plus tard » (the starter beat, then Pro with the top bar's
     * mode chip when not [simple]).
     */
    fun firstLaunch(simple: Boolean, guided: Boolean) {
        // The welcome waits for the opening (about 6.5 s since 2026-11-04): its end first, on its own cap.
        awaitGone("intro", 60_000)
        await("welcome", 30_000)
        if (guided) {
            tap("welcome_guided")
            tap(modeCard(simple))
        } else {
            tap("welcome_later")
            awaitGone("welcome")
            if (!simple) {
                tap("top_mode")
                tap(modeCard(false))
                awaitGone("mode_switch")
            }
        }
    }

    /** « Simple ou Pro ? »'s card. */
    private fun modeCard(simple: Boolean) = if (simple) "mode_card_simple" else "mode_card_pro"

    /** « Que veux-tu faire ? », as each later start of the app asks: « Continuer » opens the last project. */
    fun continueLastProject() {
        await("launch", 30_000)
        tap("launch_continue")
        awaitGone("launch")
    }

    /**
     * « Que veux-tu faire ? » › « Nouveau morceau » › « Pas à pas avec l'assistant », the song in
     * [simple]'s mode (by default the mode the app is in, read before the start: a mode taken
     * without asking would change it).
     */
    fun newSongInAssistant(simple: Boolean = currentMode()) {
        await("launch", 30_000)
        tap("launch_new")
        tap("starter_wizard")
        // « Simple ou Pro ? » (owner, 2026-10-29) is only asked while no mode was ever chosen on the phone
        // (answer 3A, tour 5): otherwise the assistant opens in the last one, said with « Changer ».
        if (awaitAny(modeCard(simple), "wizard") == "wizard") {
            await("wizard_mode")
            if (currentMode() != simple) {
                tap("wizard_mode_change")
                tap(modeCard(simple))
                awaitGone("mode_step")
            }
        } else {
            tap(modeCard(simple))
        }
        await("wizard")
        check(currentMode() == simple) { "the assistant's song is in mode ${modeName(currentMode())}, not ${modeName(simple)}" }
    }

    private fun currentMode(): Boolean = com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode

    private fun modeName(simple: Boolean) = if (simple) "Simple" else "Pro"

    /**
     * The assistant's first step: [style] (its family opened when folded), « Choisir ce style »;
     * then « Créer maintenant » is there, with the assistant's advised choices.
     */
    fun chooseStyle(style: String, family: String) {
        await("wizard")
        if (!exists("wizard_style_$style")) tap(familyTag(family))
        // « Choisir ce style » only shows once the card was touched (its description opened). The card is a toggle:
        // touched only while « Choisir » is not there, so a card slow to open is never folded by a second touch
        // (report 0.22.1-3, Lo-fi: the card left folded), and touched again when a touch was lost, up to three times.
        val choose = "wizard_style_choose_$style"
        for (attempt in 0 until 3) {
            if (exists(choose)) break
            tap("wizard_style_$style")
            if (runCatching { await(choose, 8_000) }.isSuccess) break
        }
        tap(choose)
        // The touch can be swallowed (v5, phone, Liquid DnB: « nothing tagged wizard_create_now after 15000 ms », the
        // style step still on screen): « Créer maintenant » is waited for a few seconds, and when it is not there the
        // card is opened again if it closed and « Choisir ce style » touched once more, up to three times.
        repeat(3) {
            if (runCatching { await("wizard_create_now", 4_000) }.isSuccess) return
            if (!exists(choose)) tap("wizard_style_$style")
            if (runCatching { await(choose, 8_000) }.isSuccess) tap(choose)
        }
        await("wizard_create_now")
    }

    /** « Créer maintenant »: the song is made, then the app opens it on « Ton morceau est prêt ! » (the screen is rebuilt). */
    fun createNow() = tap("wizard_create_now")

    /** The part sheet of song part [part] from Structure's list of parts (« ⋮ » on its row). */
    fun openPartSheet(part: Int) {
        if (!exists("part_menu_$part")) {
            tap("structure_parts")
            // The switch's crossfade: a touch during it can land on the view that leaves.
            awaitGone("timeline_screen")
        }
        // The list drawn first (rows or folded parts), so a row not yet there is never taken for a folded piece.
        val end = now() + 15_000
        while (tagsMatching(Regex("part_menu_\\d+|song_section_open_\\d+")).isEmpty()) {
            check(now() < end) { "no part row on Parties after 15000 ms" }
            idle(50)
        }
        // C4: a piece of a folded part (« Drop 2 » after « Drop ») has its ⋮ once its part's row is opened.
        if (!exists("part_menu_$part")) (part downTo 0).firstOrNull { exists("song_section_open_$it") }?.let { tap("song_section_open_$it") }
        tap("part_menu_$part")
        if (runCatching { await("part_sheet", 4_000) }.isFailure) {
            tap("part_menu_$part")
            await("part_sheet")
        }
    }

    /**
     * One of the part sheet's intentions ([intentTag]: part_fill, part_buildup_4…) on part [part].
     * The sheet stays open on « Fait » and is closed by hand, unless the intention changed the
     * song's number of parts (a break, a build-up that made room, an ending): then it closes itself.
     */
    fun partIntent(part: Int, intentTag: String, timeoutMs: Long = 15_000) {
        openPartSheet(part)
        tap(intentTag)
        val end = now() + timeoutMs
        while (runCatching { exists("part_sheet") && !exists("part_sheet_done") }.getOrDefault(true)) {
            check(now() < end) { "part sheet neither said « Fait » nor closed after $timeoutMs ms" }
            idle(50)
        }
        if (exists("part_sheet_close")) tap("part_sheet_close")
        awaitGone("part_sheet")
    }

    companion object {
        /** The family header of the assistant's style list for [family] (StyleFamilies' tags). */
        fun familyTag(family: String) = "wizard_family_$family"

        /** A key of the on-screen keyboard (any layout): `key_<note>`. */
        val KEY = Regex("key_\\d+")
    }
}
