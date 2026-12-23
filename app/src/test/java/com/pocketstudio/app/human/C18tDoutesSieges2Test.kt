package com.pocketstudio.app.human

import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-DOUTES, the second half (see [C18tDoutesHand]): what is heard, what scrolls, what a touch does. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class C18tDoutesSieges2Test : C18tDoutesHand("c18t-doutes-2") {
    // ---- V1-041: « Le morceau joue, j'écoute un son seul dans le Mix, je reviens : le morceau continue en entier. »

    /** ▶ until something plays (a first touch may stop what still loops). */
    private fun playTheSong(): String = tap("thumb_play").let { if ("rien ne joue" in it) tap("thumb_play") else it }

    @Test
    fun v1_041_theSongPlaysWholeAfterOneSoundAlone() {
        seat("phone411", 130, Lang.NL)
        demoSong()
        tap("tab_simple_Mix")
        tap("mix_drums_open")
        assertTrue("the kick alone, looping", "en boucle" in tap("mix_pad_alone_0"))
        val back = tap("tab_simple_Morceau")
        assertFalse("back on the song: $back", "en boucle" in back)
        assertTrue("▶ after it", "le morceau joue" in playTheSong())
    }

    /** The same, up to « ▶ le morceau », touched once at most: the song already whole on the way back is right too (C18-rythme-371). */
    @Test
    fun v1_041_playStartsTheSongAfterOneSoundAlone() {
        seat("phone411", 130, Lang.NL)
        demoSong()
        tap("tab_simple_Mix")
        tap("mix_drums_open")
        assertTrue("the kick alone, looping", "en boucle" in tap("mix_pad_alone_0"))
        val back = tap("tab_simple_Morceau")
        val said = if ("le morceau joue" in back && "en boucle" !in back) back else tap("thumb_play")
        println("V1-041 play $said${screen()}")
        assertTrue("▶ after it: $said", "le morceau joue" in said && "en boucle" !in said)
    }

    @Test
    fun controlV1_041_theSongPlaysOnFromTheMixer() {
        seat("phone411", 130, Lang.NL)
        demoSong()
        tap("tab_simple_Mix")
        val back = tap("tab_simple_Morceau")
        assertTrue(back, "le morceau joue" in back)
    }

    // ---- V1-049: « J'ouvre « Changer le son » puis je reviens : le morceau joue encore. »

    @Test
    fun v1_049_theSongGoesOnAfterTheSounds() {
        seat("phone")
        demoSong()
        val rhythm = tap("tab_simple_Rythme")
        assertFalse("the song plays: $rhythm", "rien ne joue" in rhythm)
        val open = tap("open_library")
        waitFor("the library") { node("library_close") != null }
        assertFalse("the sounds open: $open", "rien ne joue" in open)
        val back = act("retour")
        assertTrue("back on the page: ${screenRoute()}", node("library_close") == null)
        assertFalse("back from the sounds: $back", "rien ne joue" in back)
    }

    /**
     * What the seat met: with no song yet, « ▶ » plays the part once, then stops by itself (T12-71, `toggleWholeSong`),
     * nothing opened. It opened the sounds as that one pass ended.
     */
    @Test
    fun controlV1_049_withNoSongTheOnePassEndsByItself() {
        seat("phone", scene = "premier-morceau")
        tap("tab_simple_Rythme")
        assertTrue("the music starts", "en boucle" in tap("thumb_play"))
        val later = act("attends 5")
        assertTrue("nothing touched since: $later", "rien ne joue" in later)
    }

    // ---- V1-228: « Une partie tourne en boucle : le temps affiché reste inférieur ou égal à la durée. »

    private fun clock(): Pair<Int, Int> {
        val text = screenLines().firstOrNull { Regex("""\d+:\d\d / \d+:\d\d""").containsMatchIn(it) }
        assertNotNull("no clock${screen()}", text)
        val m = Regex("""(\d+):(\d\d) / (\d+):(\d\d)""").find(text!!)!!.groupValues.drop(1).map { it.toInt() }
        return m[0] * 60 + m[1] to m[2] * 60 + m[3]
    }

    @Test
    fun v1_228_theTimeStaysWithinTheLength() {
        seat("tablet8", scene = "premier-morceau")
        tap("tab_simple_Rythme")
        assertTrue("the music loops", "en boucle" in tap("top_play"))
        act("attends 30")
        tap("tab_simple_Morceau")
        tap("add_part_0")
        act("attends 1")
        val (at, of) = clock()
        assertTrue("$at s of $of s${screen()}", at <= of)
    }

    @Test
    fun controlV1_228_theSongsOwnTimeDoes() {
        seat("tablet8")
        demoSong()
        val (at, of) = clock()
        assertTrue("$at s of $of s", at <= of)
    }

    // ---- V1-225: « Je mets une chanson dans mon projet : un message dit combien de pistes vides il retire. »

    @Test
    fun v1_225_theEmptyTracksDoNotGoInSilence() {
        val (before, after) = importIntoEmpty()
        println("V1-225 before $before, after $after, in the project ${project()!!.tracks.map { it.name }}${screen()}")
        val said = screenLines().any { Regex("vide", RegexOption.IGNORE_CASE).containsMatchIn(it) }
        assertTrue("tracks shown before: $before, after: $after, not a word${screen()}", after.containsAll(before) || said)
    }

    private fun names() = com.pocketstudio.app.human.C18tNames.tracks(screenLines())

    private fun importIntoEmpty(): Pair<List<String>, List<String>> {
        seat("phone360", scene = "remix")
        separatedSong()
        tap("top_projects")
        tap("project_new")
        tap("start_empty")
        waitFor("the empty project") { screenRoute().contains("tab_") && node("project_new") == null }
        tap("tab_simple_Morceau")
        val before = names()
        tap("thumb_more")
        tap("plus_remix")
        act("attends 1")
        act("glisse 270 610 270 300")
        tapFirst("use_")
        waitFor("the import's sheet") { node("import_go") != null }
        tap("import_go")
        act("attends 1")
        tap("tab_simple_Morceau")
        return before to names()
    }

    @Test
    fun controlV1_225_theImportSaysWhatItDid() {
        importIntoEmpty()
        assertTrue("the song is in the project", project()!!.remix.setId != null && screenLines().any { "« Remix · Ma chanson préférée »" in it })
        assertTrue("« Annuler » is offered", shown("done_undo") || shown("thumb_undo"))
    }

    // ---- V1-179: « Je change un son : le Guide coche « Change un son » et passe à la suite. »

    private fun guideStep() = screenLines().first { "« Guide" in it }

    private fun guideOnSound() {
        seat("phone")
        assistantSong("House", "house")
        act("attends 8")
        if ("ouvert" in guideStep()) tap("guide_bar")
        act("attends 1")
        assertTrue(guideStep(), "Change un son" in guideStep())
        tap("tab_simple_Clavier")
        act("attends 1")
        tapFirst("track_sound_")
        waitFor("the sounds") { node("sound_chooser_close") != null }
    }

    @Test
    fun v1_179_aSoundChangedMovesTheGuideOn() {
        guideOnSound()
        tap("synth_sounds_26")
        act("attends 1")
        if (shown("sound_chooser_close")) tap("sound_chooser_close")
        act("attends 4")
        assertFalse(guideStep(), "Change un son" in guideStep())
    }

    @Test
    fun controlV1_179_nothingChangedItWaits() {
        guideOnSound()
        tap("sound_chooser_close")
        act("attends 4")
        assertTrue(guideStep(), "Change un son" in guideStep())
    }

    // ---- V1-082: « Je touche le bas du bouton orange du modèle : le téléchargement part, la fenêtre reste. »

    private fun modelButton(share: Float, across: Float = 0.5f): String {
        seat("phone", 200, scene = "remix")
        tap("remix_pick")
        waitFor("the model's question") { node("remix_model_ask_ok") != null }
        reachTag("remix_model_ask_ok")
        val b = seen("remix_model_ask_ok")
        val later = seen("remix_model_ask_later")
        shot(java.io.File("build/doutes/v1-082.png").apply { parentFile.mkdirs() })
        act("touche ${b.left + b.width * across} ${b.top + b.height * share}")
        act("attends 1")
        println("V1-082 button $b, later $later")
        return "asked again: ${node("remix_model_ask") != null}, started: ${node("remix_pick") == null || "enregistre" in screenLines().joinToString()}${screen()}"
    }

    @Test
    fun v1_082_theBottomOfTheOrangeButtonStartsToo() {
        val said = modelButton(0.96f)
        act("attends 30")
        act("attends 5")
        assertTrue("$said\nthen${screen()}", node("remix_dest_new") != null || cutInFour())
    }

    @Test
    fun v1_082_theBottomRightOfTheOrangeButtonStartsToo() {
        val said = modelButton(0.9f, across = 0.8f)
        act("attends 30")
        act("attends 5")
        assertTrue("$said\nthen${screen()}", node("remix_dest_new") != null || cutInFour())
    }

    @Test
    fun controlV1_082_itsMiddleStarts() {
        val said = modelButton(0.4f)
        act("attends 30")
        act("attends 5")
        assertTrue("$said\nthen${screen()}", node("remix_dest_new") != null || cutInFour())
    }

    @Test
    fun controlV1_082_laterDoesNotStart() {
        seat("phone", 200, scene = "remix")
        tap("remix_pick")
        waitFor("the model's question") { node("remix_model_ask_later") != null }
        tap("remix_model_ask_later")
        act("attends 30")
        act("attends 5")
        assertTrue("nothing started", node("remix_dest_new") == null && !cutInFour())
    }

    // ---- V1-065: « Guide ouvert, je fais glisser la page Partager : elle défile jusqu'à son dernier bouton. »

    /** The seat's page: a German Minimal techno at 130 %, one track muted (its notice pushes the rest down). */
    private fun mutedSharePage() {
        seat("phone360", 130, Lang.DE)
        assistantSong("Techno", "minimal")
        val vm = rhythm()!!
        onApp { it.onActivity { vm.toggleMute(com.pocketstudio.model.InstrumentTrack.mixerChannel(0)) } }
        tap("tab_simple_Envoyer")
        act("attends 1")
        assertTrue("the notice of the muted track${screen()}", shown("share_fix_muted"))
        assertTrue("more waits below${screen()}", shown("share_more_below"))
    }

    private fun scrolledToTheEnd(slide: String) {
        mutedSharePage()
        shot(java.io.File("build/doutes/v1-065.png").apply { parentFile.mkdirs() })
        for (i in 1..14) act(slide)
        shot(java.io.File("build/doutes/v1-065-end.png"))
        println("V1-065 go ${node("share_go")?.boundsInWindow} ${node("share_go")?.positionInWindow} ${node("share_go")?.size} exports ${node("share_my_exports")?.boundsInWindow}")
        assertTrue("« Partager » never comes${screen()}", shown("share_go"))
        assertTrue("« Partager » whole${screen()}", seen("share_go").height >= full("share_go").height - 1f)
    }

    @Test
    fun v1_065_theVoidUnderTheSharePageScrollsIt() = scrolledToTheEnd("glisse 350 830 350 470")

    @Test
    fun controlV1_065_itsWordsDo() = scrolledToTheEnd("glisse 350 400 350 220")

    // ---- V1-091: « Je fais glisser la page Partager : elle descend et montre la suite. »

    private fun slideOnShare(y: Int): Pair<List<String>, List<String>> {
        seat("phone360", 130, Lang.ZH_CN, hand = SeatOptions.Hand.LEFT, scene = "premier-morceau")
        tap("tab_simple_Envoyer")
        act("attends 1")
        val before = screenLines()
        act("glisse 200 $y 200 ${y - 180}")
        act("attends 1")
        return before to screenLines()
    }

    @Test
    fun v1_091_theLowerHalfOfTheSharePageScrollsToo() = slideOnShare(780).let { (a, b) -> assertTrue("nothing moved${screen()}", a != b) }

    @Test
    fun controlV1_091_itsUpperHalfDoes() = slideOnShare(440).let { (a, b) -> assertTrue("nothing moved${screen()}", a != b) }

    // ---- V1-170: « Dans la feuille de partage, je glisse pour remonter la liste : la feuille reste ouverte. »

    private fun shareSheetDown() {
        seat("phoneLand", lang = Lang.NL, simple = false, scene = "premier-morceau")
        tap("tab_Mix")
        tap("top_share")
        waitFor("the sheet") { node("share_sheet") != null }
        val top = screenLines()
        println("V1-170 top${screen()}")
        tap("share_more_below")
        act("attends 1")
        println("V1-170 down${screen()}")
        assertTrue("the list went down", screenLines() != top)
    }

    @Test
    fun v1_170_slidingBackUpInTheListKeepsTheSheet() {
        shareSheetDown()
        act("glisse 1050 160 1050 400")
        assertTrue("the sheet is open: ${screenRoute()}", node("share_sheet") != null)
        act("glisse 1050 160 1050 400")
        assertTrue("already at its top, it stays: ${screenRoute()}", node("share_sheet") != null)
    }

    /** What the seat did: its finger landed at y = 70, on the handle just over the list (which begins at 72): the handle closes. */
    @Test
    fun controlV1_170_pullingItsHandleClosesIt() {
        shareSheetDown()
        assertTrue("the handle is over the list: ${seen("share_sheet")}", seen("share_sheet").top > 70f)
        act("glisse 1055 70 1055 240")
        assertTrue("the sheet is closed: ${screenRoute()}", node("share_sheet") == null)
    }

    @Test
    fun controlV1_170_backClosesIt() {
        shareSheetDown()
        act("retour")
        assertTrue("the sheet is closed", node("share_sheet") == null)
    }

    // ---- V1-104: « Dans un pack de sons, je fais retour : la liste des dossiers réapparaît, le choix reste ouvert. »

    private fun sounds() {
        seat("phone360", 130, scene = "premier-morceau")
        tap("tab_simple_Rythme")
        hold("pad_0")
        waitFor("the library") { node("library_search") != null }
    }

    @Test
    fun v1_104_backFromASearchKeepsTheChoice() {
        sounds()
        tap("library_search")
        act("ecris 808")
        act("attends 2")
        act("retour")
        act("attends 1")
        assertTrue("back closed the choice: ${screenRoute()}", node("library_search") != null)
    }

    @Test
    fun controlV1_104_backFromAFolderKeepsIt() {
        sounds()
        tapText("Autres sons du kit")
        act("attends 1")
        act("retour")
        act("attends 1")
        assertTrue("back closed the choice: ${screenRoute()}", node("library_search") != null)
    }

    // ---- V1-042: « Je touche le milieu d'« Enregistrer la note » : la note est enregistrée. »

    private fun noteTouched(share: Float): Boolean {
        seat("phone", lang = Lang.AR, simple = false, scene = "premier-morceau")
        tap("retours_note")
        waitFor("the note") { node("retours_note_text") != null }
        act("ecris نص القائمة")
        val b = seen("retours_note_save")
        act("touche ${b.center.x} ${b.top + b.height * share}")
        act("attends 1")
        return node("retours_note_text") == null
    }

    @Test
    fun v1_042_itsMiddleSaves() = assertTrue("saved", noteTouched(0.5f))

    @Test
    fun v1_042_itsBottomSaves() = assertTrue("saved", noteTouched(0.9f))

    @Test
    fun controlV1_042_besideItDoesNot() = assertFalse("saved", noteTouched(-0.6f))

    // ---- V1-023: « Je touche « Je le fais » : le panneau se replie, et la case à adoucir est visible et marquée. »

    /** Chapter 2, up to the kick's last cell, the one to soften: laid, « Je le fais » not touched yet. */
    private fun kickLaid() {
        seat("phone360", simple = false, scene = "tuto:house:2")
        tap("tuto_mark")
        act("attends 1")
        listOf(0, 4, 8, 12).forEach { i ->
            if (!shown("step_$i")) reachTag("step_$i")
            tap("step_$i")
        }
        tap("tuto_need")
        act("attends 1")
        tap("step_30")
        act("attends 1")
        println("V1-023 before${screen()}")
    }

    @Test
    fun v1_023_theCellIsAboveTheFoldedPanel() {
        kickLaid()
        tap("tuto_do")
        act("attends 1")
        println("V1-023 after ${seen("step_30")} ${seen("tuto_spot_ring")} ${seen("tuto_panel")}${screen()}")
        shot(java.io.File("build/doutes/v1-023.png").apply { parentFile.mkdirs() })
        assertTrue("the cell ${seen("step_30")}, the panel ${seen("tuto_panel")}", shown("step_30") && seen("step_30").bottom <= seen("tuto_panel").top + 1f)
        assertTrue("a ring is on the screen${screen()}", node("tuto_spot_ring") != null)
    }

    /** The panel open again covers the cell: the test sees it. */
    @Test
    fun controlV1_023_theOpenPanelCoversIt() {
        kickLaid()
        tap("tuto_do")
        act("attends 1")
        tap("tuto_toggle")
        act("attends 1")
        println("V1-023 open ${seen("tuto_panel")}${screen()}")
        val cell = checkNotNull(node("step_30")).let { it.positionInWindow.y + it.size.height }
        assertTrue("the cell down to $cell, the panel ${seen("tuto_panel")}", cell > seen("tuto_panel").top + 1f)
    }

    /** How much of the right edge of [cell] (its number is on the left) is drawn otherwise than [plain]'s, a cell nobody asks for. */
    private fun markedApartFrom(cell: String, plain: String, name: String): Float {
        val file = java.io.File("build/doutes/$name.png").apply { parentFile.mkdirs() }
        shot(file)
        val picture = android.graphics.BitmapFactory.decodeFile(file.path)
        val scale = picture.width / org.robolectric.RuntimeEnvironment.getApplication().resources.displayMetrics.widthPixels.toFloat()
        val (a, b) = seen(cell) to seen(plain)
        var differ = 0
        var all = 0
        for (i in 0 until 20) for (j in 0 until 60) {
            val (x, y) = (0.72f + 0.27f * i / 20) to (0.02f + 0.96f * j / 60)
            fun at(r: androidx.compose.ui.geometry.Rect) = picture.getPixel(((r.left + r.width * x) * scale).toInt(), ((r.top + r.height * y) * scale).toInt())
            val (c, d) = at(a) to at(b)
            all++
            if (listOf(16, 8, 0).sumOf { s -> kotlin.math.abs((c shr s and 255) - (d shr s and 255)) } > 60) differ++
        }
        println("V1-023 $cell against $plain: ${100 * differ / all} % $a $b")
        return differ / all.toFloat()
    }

    /** 13 and 15 are laid, the tutorial asks for 15 only (« adoucir … mesure 2 : 15 »): something on it must say so. */
    @Test
    fun v1_023_theCellToSoftenIsMarked() {
        kickLaid()
        tap("tuto_do")
        act("attends 1")
        val apart = markedApartFrom("step_30", "step_28", "v1-023-marked")
        assertTrue("the cell to soften looks like its neighbour (${100 * apart} % apart), the ring goes round the whole grid", apart > 0.03f)
    }

    /** A cell still to lay is marked (dotted): the same measure sees it. */
    @Test
    fun controlV1_023_aCellToLayIsMarked() {
        seat("phone360", simple = false, scene = "tuto:house:2")
        tap("tuto_mark")
        act("attends 1")
        if (!shown("step_4")) reachTag("step_4")
        val apart = markedApartFrom("step_4", "step_5", "v1-023-control")
        assertTrue("${100 * apart} % apart", apart > 0.03f)
        assertTrue("two cells nobody asks for look the same", markedApartFrom("step_6", "step_5", "v1-023-control2") <= 0.03f)
    }

    // ---- V1-011: « En gros texte, ↶ ↷ et Partager sont entiers dans la barre du bas. »

    private fun thumbs(font: Int): String {
        seat("phone360", font, simple = false, scene = "remix")
        separatedSong()
        tap("remix_cut_thumb")
        act("attends 2")
        shot(java.io.File("build/doutes/v1-011-$font.png").apply { parentFile.mkdirs() })
        return listOf("thumb_undo", "thumb_redo", "thumb_share").filter { node(it) != null }.joinToString { "$it ${seen(it)} of ${full(it)}" } + screen()
    }

    @Test
    fun v1_011_theThumbBarKeepsItsButtons() {
        println("V1-011 " + thumbs(200))
        for (t in listOf("thumb_undo", "thumb_redo", "thumb_share")) {
            assertTrue("$t ${seen(t)} of ${full(t)}", dp(seen(t).width) >= 36f && seen(t).width >= full(t).width - 1f)
        }
    }

    /** The seat's own page: Pro, « Sons », the drums, a part just added. */
    @Test
    fun v1_011_onTheSeatsPage() {
        seat("phone360", 200, simple = false, scene = "premier-morceau")
        tap("tab_Sons")
        tap("top_scene")
        tap("scene_new")
        act("attends 1")
        shot(java.io.File("build/doutes/v1-011-sons.png").apply { parentFile.mkdirs() })
        val at = listOf("thumb_undo", "thumb_redo", "thumb_share").associateWith { seen(it) }
        println("V1-011 sons $at")
        for ((t, r) in at) assertTrue("$t $r of ${full(t)}", dp(r.width) >= 36f && r.width >= full(t).width - 1f)
        assertFalse("↶ and ↷ side by side: $at", at.getValue("thumb_undo").overlaps(at.getValue("thumb_redo")))
    }

    @Test
    fun controlV1_011_atTheUsualSizeToo() {
        println("V1-011 " + thumbs(100))
        for (t in listOf("thumb_undo", "thumb_redo", "thumb_share")) assertTrue("$t ${seen(t)} of ${full(t)}", dp(seen(t).width) >= 36f)
    }

    // ---- V1-190: « Live, un nom de pad sur deux lignes : « 4 mesures » se lit en entier dessous. »

    private fun barsOfPad(pad: Int): Float {
        seat("phone", lang = Lang.HI, simple = false, scene = "premier-morceau")
        tap("tab_Live")
        tap("live_tab_Pads")
        act("attends 1")
        val box = seen("live_full_pad_$pad")
        val bars = compose.onAllNodes(androidx.compose.ui.test.hasText("बार", substring = true), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.boundsInWindow.let { b -> b.center.x in box.left..box.right && b.top in box.top..box.bottom } }
            .firstOrNull { Regex("""^\d""").containsMatchIn(it.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString("")) }
        if (bars == null) compose.onAllNodes(androidx.compose.ui.test.hasText("बार", substring = true), useUnmergedTree = true).fetchSemanticsNodes().forEach {
            println("V1-190 $box ${it.boundsInWindow} ${it.size} ${it.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }}")
        }
        assertNotNull("no bars on pad $pad${screen()}", bars)
        println("V1-190 pad $pad: ${bars!!.boundsInWindow} of ${bars.size}")
        return bars.boundsInWindow.height
    }

    @Test
    fun v1_190_theBarsUnderATwoLineNameAreWhole() = barsOfPad(2).let { assertTrue("$it px of the line", it >= 20f) }

    @Test
    fun controlV1_190_underAShortNameTheyAre() = barsOfPad(0).let { assertTrue("$it px of the line", it >= 20f) }
}

/** The names of the tracks the page « Mon morceau » lists, as read on its screen. */
internal object C18tNames {
    fun tracks(lines: List<String>): List<String> = listOf("Batterie", "Synthé", "Basse", "Acid").filter { n -> lines.any { "« $n" in it && "onglet" !in it } }
}
