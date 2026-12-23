package com.pocketstudio.app.human

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-DOUTES: the doubtful defects of the tri (TRI.md § 5) played again with a finger on the real app, as the
 * seat that wrote each of them. One `v1_NNN_…` per defect, its acceptance phrase above it; its `control…` shows the
 * same check telling the other answer.
 */
abstract class C18tDoutesHand(seat: String) : HumanTester(seat) {
    @get:Rule val tmp = TemporaryFolder()

    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    protected fun screen() = "\n${screenRoute()}\n" + screenLines().joinToString("\n")

    internal fun seat(device: String = "phone360", font: Int = 100, lang: Lang = Lang.FR, simple: Boolean = true, scene: String? = null, hand: SeatOptions.Hand? = null) {
        val main = hand?.let { mapOf("main" to if (it == SeatOptions.Hand.LEFT) "gauche" else "droite") }.orEmpty()
        val (o, warnings) = SeatOptions.parse(mapOf("lang" to lang.code, "device" to device, "font" to "$font", "mode" to if (simple) "simple" else "pro") + main)
        assertEquals("the seat's options", emptyList<String>(), warnings)
        begin(o)
        scene?.let { amenee(it, tmp.newFile("amenee.txt")) }
    }

    protected fun node(tag: String): SemanticsNode? = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    /** What is seen of [tag] (clipped by its page and the screen), in the window's pixels. */
    protected fun seen(tag: String): Rect = checkNotNull(node(tag)) { "no $tag${screen()}" }.boundsInWindow

    protected fun full(tag: String) = checkNotNull(node(tag)) { "no $tag${screen()}" }.size

    protected fun shown(tag: String) = node(tag)?.boundsInWindow?.let { it.width > 1f && it.height > 1f } == true

    protected fun focused(tag: String) = node(tag)?.config?.getOrNull(SemanticsProperties.Focused) == true

    protected fun tap(tag: String): String {
        val at = reachTag(tag)
        assertNotNull("nothing to touch: $tag${screen()}", at)
        return act("touche ${at!!.first} ${at.second}")
    }

    /** The first of [prefix]'s family on the screen. */
    protected fun tapFirst(prefix: String): String {
        val at = centerOf("$prefix*")
        assertNotNull("nothing to touch: $prefix*${screen()}", at)
        return act("touche ${at!!.first} ${at.second}")
    }

    protected fun hold(tag: String): String {
        val at = reachTag(tag)
        assertNotNull("nothing to hold: $tag${screen()}", at)
        return act("appui-long ${at!!.first} ${at.second}")
    }

    protected fun tapText(text: String): String {
        val at = centerOfText(text, substring = true)
        assertNotNull("nothing to touch: « $text »${screen()}", at)
        return act("touche ${at!!.first} ${at.second}")
    }

    protected fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done()) {
            assertTrue("$what never came${screen()}", System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    /** The assistant's song, Mode simple, on its page « Mon morceau ». */
    protected fun assistantSong(family: String, style: String) {
        for (t in listOf("welcome_guided", "mode_card_simple", "wizard_family_$family", "wizard_style_$style", "wizard_style_choose_$style", "wizard_create_now")) {
            waitFor(t) { node(t) != null }
            tap(t)
            act("attends 1")
        }
        waitFor("the song's tabs") { screenRoute().endsWith("tab_simple_Morceau") }
    }

    /** The demo song of the welcome page, playing. */
    protected fun demoSong() {
        tap("welcome_demo")
        tap("mode_card_simple")
        act("attends 2")
        tap("demo_play")
        waitFor("the demo song") { screenRoute().endsWith("tab_simple_Morceau") }
    }

    /** A song cut in four by the « Remix » page of the open project, all put in that project. */
    protected fun separatedSong() {
        tap("remix_pick")
        tap("remix_model_ask_ok")
        act("attends 30")
        act("attends 5")
        waitFor("the song cut in four") { shown("remix_dest_new") || cutInFour() }
        if (shown("remix_dest_new")) tap("remix_dest_new")
        act("attends 2")
    }

    /** The song is on the Remix page, cut (« Où la mettre » is not always asked). */
    protected fun cutInFour() = screenLines().any { "Ma chanson préférée" in it }

    protected fun dp(px: Float) = px / compose.density.density
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class C18tDoutesSiegesTest : C18tDoutesHand("c18t-doutes") {
    // ---- V1-046: « En paysage, je tape un nom : je lis ce que j'écris dans un champ de taille normale. »

    private fun nameFieldOfAPart(device: String): Float {
        seat(device, simple = false, scene = "premier-morceau")
        tap("top_scene")
        tap("scene_rename")
        waitFor("the part's name") { node("scene_name_field") != null }
        val at = seen("scene_name_field").center
        act("touche ${at.x} ${at.y}")
        act("ecris Peak")
        return dp(seen("scene_name_field").height)
    }

    @Test
    fun v1_046_theNameFieldIsNormalLyingDown() = nameFieldOfAPart("phoneLand").let { assertTrue("the field shows $it dp of its height", it >= 40f) }

    @Test
    fun controlV1_046_itIsNormalUpright() = nameFieldOfAPart("phone360").let { assertTrue("the field shows $it dp of its height", it >= 40f) }

    // ---- V1-169: « Dans Clavier, je ferme le panneau du son d'un pad : je reste dans Clavier. »

    @Test
    fun v1_169_thePadPanelOpenedFromTheKeysGivesThemBack() {
        seat("phone411", 200, Lang.AR)
        assistantSong("calm", "lofi")
        tap("tab_simple_Clavier")
        waitFor("the keys") { screenRoute().endsWith("tab_simple_Clavier") }
        openGuideOther()
        assertEquals("dialogue:pad_sheet", screenRoute())
        tap("pad_sheet_close")
        assertTrue("closed, the screen is ${screenRoute()}", screenRoute().endsWith("tab_simple_Clavier"))
    }

    /** The Guide's page, down to its « another idea of sound », touched. */
    private fun openGuideOther() {
        if (node("guide_alone") == null) tap("guide_bar")
        act("attends 1")
        // The seat was on the Guide's step of the kick, and had listened to it alone.
        tap("guide_stage_1")
        act("attends 1")
        fun whole(tag: String) = node(tag)?.let { it.boundsInWindow.height >= it.size.height - 1f } == true
        for (i in 1..8) if (!whole("guide_item_sound.kick")) act(if (i < 5) "glisse 308 640 308 740" else "glisse 308 940 308 840")
        tap("guide_item_sound.kick")
        act("attends 1")
        if (node("guide_open_other") == null && shown("guide_card_below")) tap("guide_card_below")
        act("attends 1")
        for (i in 1..8) if (!whole("guide_open_other")) act("glisse 308 940 308 840")
        tap("guide_open_other")
    }

    @Test
    fun controlV1_169_openedFromTheRhythmItGivesTheRhythmBack() {
        seat("phone411", 200, Lang.AR)
        assistantSong("calm", "lofi")
        tap("tab_simple_Rythme")
        openGuideOther()
        assertEquals("dialogue:pad_sheet", screenRoute())
        tap("pad_sheet_close")
        assertTrue("closed, the screen is ${screenRoute()}", screenRoute().endsWith("tab_simple_Rythme"))
    }

    // ---- V1-050: « Rien commencé : pas de « Continuer ». Sinon il reprend mon premier morceau à son étape. »

    private fun missions(): String {
        tap("top_projects")
        tap("projects_back")
        waitFor("the opening page") { node("launch_page") != null }
        val label = reachTag("launch_missions").let { at -> screenText().under(at!!.first, at.second) }
        tap("launch_missions")
        act("attends 1")
        return label
    }

    @Test
    fun v1_050_takingTheFirstSongAgainOpensThatSong() {
        seat("phone")
        assistantSong("calm", "lofi")
        val label = missions()
        assertTrue(label, "Reprendre" in label || "Continuer" in label)
        assertFalse("« $label » opens the assistant again", screenRoute().endsWith("wizard"))
    }

    @Test
    fun controlV1_050_continueOpensTheSong() {
        seat("phone")
        assistantSong("calm", "lofi")
        tap("top_projects")
        tap("projects_back")
        waitFor("the opening page") { node("launch_page") != null }
        tap("launch_continue")
        act("attends 1")
        assertFalse("« Continuer » opens the assistant", screenRoute().endsWith("wizard"))
    }

    // ---- V1-235: « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre seul. »

    private fun renameATrack() {
        seat("phone360", 130)
        assistantSong("House", "house")
        val at = reachTag("simple_volume_inst:1")
        assertNotNull("no track${screen()}", at)
        act("touche ${at!!.first} ${at.second}")
        waitFor("the track's sheet") { node("simple_track_rename") != null }
        tap("simple_track_rename")
        waitFor("the name's field") { node("simple_track_name_field") != null }
    }

    @Test
    fun v1_235_renamePutsTheCursorInTheField() {
        renameATrack()
        assertTrue("the field has the cursor", focused("simple_track_name_field"))
    }

    @Test
    fun controlV1_235_touchedTheFieldHasIt() {
        renameATrack()
        tap("simple_track_name_field")
        assertTrue("the field has the cursor", focused("simple_track_name_field"))
    }

    // ---- V1-030: « Je choisis un son : « Fermer » reste à sa place et « Annuler » apparaît ailleurs. »

    private fun undoOnClose(device: String): Pair<Rect, Rect> {
        seat(device, scene = "premier-morceau")
        tap("tab_simple_Rythme")
        hold("pad_4")
        waitFor("the library") { node("library_close") != null }
        val close = seen("library_close")
        tapText("Autres sons du kit")
        act("attends 2")
        tap("library_sound_use_4")
        act("attends 0.5")
        assertTrue("« Annuler » is offered${screen()}", shown("done_undo"))
        return close to seen("done_undo")
    }

    @Test
    fun v1_030_undoDoesNotTakeThePlaceOfTheLibrarysClose() = undoOnClose("phone360").let { (close, undo) ->
        assertFalse("« Fermer » was at $close, « Annuler » comes at $undo", undo.overlaps(close))
    }

    @Test
    fun controlV1_030_onATabletTheyAreApart() = undoOnClose("tablet11Land").let { (close, undo) ->
        assertFalse("« Fermer » was at $close, « Annuler » comes at $undo", undo.overlaps(close))
    }

    // ---- V1-184: « Mon morceau commence par « Intro » ; « Intro 2 » ne vient qu'après. »

    private fun firstPart(family: String, style: String): String {
        seat("phone")
        assistantSong(family, style)
        act("attends 6")
        val opens = screenLines().firstNotNullOfOrNull { Regex("""« (.+) mesure 1/\d+ »""").find(it) }
        assertNotNull("no first part${screen()}", opens)
        return opens!!.groupValues[1]
    }

    @Test
    fun v1_184_gabberBeginsWithIntro() = assertEquals("Intro", firstPart("Techno", "gabber"))

    @Test
    fun controlV1_184_lofiBeginsWithIntro() = assertEquals("Intro", firstPart("calm", "lofi"))

    // ---- V1-110: « Dans « Découper la chanson », je touche le tempo : son panneau s'ouvre tout de suite, sur cet écran. »

    @Test
    fun v1_110_theTempoOpensOverTheCutScreen() {
        seat(simple = false, scene = "remix")
        separatedSong()
        tap("remix_cut_thumb")
        act("attends 2")
        val before = screenRoute()
        tap("thumb_tempo")
        act("attends 1")
        assertTrue("the tempo touched changes nothing ($before)${screen()}", screenRoute() != before)
    }

    @Test
    fun controlV1_110_overTheSoundsItOpens() {
        seat(simple = false, scene = "premier-morceau")
        val before = screenRoute()
        tap("thumb_tempo")
        act("attends 1")
        assertTrue("the tempo touched changes nothing ($before)${screen()}", screenRoute() != before)
    }

    // ---- V1-114: « Je touche « Y aller » : « + B · Intro » se voit en entier, au-dessus du panneau du tuto. »

    private fun partBAboveThePanel(font: Int): String {
        seat(font = font, scene = "tuto:detroit:9")
        tap("tuto_do")
        act("attends 2")
        val b = seen("add_part_1")
        return "${b.height.toInt()} of ${full("add_part_1").height}"
    }

    @Test
    fun v1_114_theButtonToTouchIsWhole() = partBAboveThePanel(200).split(" of ").let { assertEquals("pixels shown of « + B »", it[1], it[0]) }

    @Test
    fun controlV1_114_itIsAtTheUsualSize() = partBAboveThePanel(100).split(" of ").let { assertEquals("pixels shown of « + B »", it[1], it[0]) }

    // ---- V1-088: « En lettres 200 %, je lis le nom de chaque onglet du bas. »

    private fun tabsHeight(font: Int): Float {
        seat(font = font, scene = "tuto:detroit:7")
        return dp(seen("space_bar").height)
    }

    @Test
    fun v1_088_theTabsKeepTheirHeight() = tabsHeight(200).let { assertTrue("the tabs' bar is $it dp high", it >= 48f) }

    @Test
    fun controlV1_088_theyDoAtTheUsualSize() = tabsHeight(100).let { assertTrue("the tabs' bar is $it dp high", it >= 48f) }

    // ---- V1-150: « En coréen, le pad Clap porte son nom coréen, une seule fois. »

    private fun padTitle(lang: Lang): String {
        seat(lang = lang, scene = "premier-morceau")
        tap("tab_simple_Rythme")
        hold("pad_4")
        waitFor("the library") { node("library_close") != null }
        tapText(if (lang == Lang.KO) "킷의 다른 사운드" else "Autres sons du kit")
        act("attends 2")
        tap("library_sound_use_4")
        act("attends 2")
        hold("pad_4")
        waitFor("the library") { node("library_close") != null }
        return screenLines().first { if (lang == Lang.KO) "패드 5" in it else "le pad 5" in it }
    }

    @Test
    fun v1_150_aPadsKitSoundIsNamedInKorean() = padTitle(Lang.KO).let { assertFalse(it, Regex("[a-z]{3}").containsMatchIn(it.substringAfter("«"))) }

    @Test
    fun controlV1_150_theKoreanNameOfAnUntouchedPadIsRight() {
        seat(lang = Lang.KO, scene = "premier-morceau")
        tap("tab_simple_Rythme")
        hold("pad_4")
        waitFor("the library") { node("library_close") != null }
        val title = screenLines().first { "패드 5" in it }
        assertFalse(title, Regex("[a-z]{3}").containsMatchIn(title.substringAfter("«")))
    }

    // ---- V1-182: « Chanson dépliée : je reconnais chaque haut-parleur, il n'est pas écrasé. »

    @Test
    fun v1_182_theSongsSpeakerIsNotSquashed() {
        unfolded()
        assertTrue("${full("timeline_mute_remix")} px", dp(full("timeline_mute_remix").height.toFloat()) >= 20f)
    }

    @Test
    fun controlV1_182_theOtherSpeakersAreNot() {
        unfolded()
        for (t in listOf("timeline_mute_drums", "timeline_mute_remix:0")) assertTrue("$t ${full(t)} px", dp(full(t).height.toFloat()) >= 20f)
    }

    private fun unfolded() {
        seat(font = 130, simple = false, scene = "remix")
        separatedSong()
        tap("tab_Structure")
        act("attends 1")
        tap("structure_timeline")
        act("attends 1")
    }

    // ---- V1-216: « Je touche « Streaming » : la feuille reste en place, les formats et « Partager » restent visibles. »

    private fun afterStreaming(device: String): List<String> {
        seat(device, simple = false, scene = "premier-morceau")
        if (node("top_share") != null) tap("top_share") else tap("thumb_share")
        waitFor("the sheet") { screenRoute() == "dialogue:share_sheet" }
        // The seat's own slides, until the chip is wholly there (the bench's own scroll never ends on this sheet).
        val lying = device == "phoneLand"
        fun whole(tag: String) = node(tag)?.let { it.boundsInWindow.height >= it.size.height - 1f && it.size.height > 0 } == true
        for (i in 1..8) if (!whole("share_target_STREAMING")) act(if (lying) "glisse 1055 245 1055 100" else "glisse 550 900 550 800")
        assertTrue("« Streaming » is there${screen()}", whole("share_target_STREAMING"))
        val kept = listOf("share_target_STREAMING", "share_go", "share_format_M4a", "share_format_Wav")
        val before = kept.filter { shown(it) }.associateWith { seen(it) }
        act("touche ${before.getValue("share_target_STREAMING").center.x.toInt()} ${before.getValue("share_target_STREAMING").center.y.toInt()}")
        act("attends 1")
        return (before.keys - "share_target_STREAMING").filterNot { shown(it) }
    }

    @Test
    fun v1_216_lyingDownTheFormatsAndShareStay() = assertEquals("gone from the sheet", emptyList<String>(), afterStreaming("phoneLand"))

    @Test
    fun controlV1_216_uprightTheyStay() = assertEquals("gone from the sheet", emptyList<String>(), afterStreaming("phone"))

    // ---- V1-181: « En coréen, le nom du son s'affiche avec une seule paire de guillemets. »

    /** A sound found by its word, laid on a new sampled melody: every line of the screen that names it. */
    private fun quotedSound(word: String): List<String> {
        seat("tablet11Land", 130, Lang.KO, simple = false, scene = "premier-morceau")
        tap("track_add")
        tap("track_add_melody")
        act("attends 1")
        tap("source_sampled")
        tap("sampled_choose")
        waitFor("the library") { node("library_search") != null }
        tap("library_search")
        act("ecris $word")
        act("attends 2")
        tapFirst("library_result_use_")
        act("attends 1")
        return screenLines().filter { "건반 전체에" in it }.also { assertTrue("the sound is named${screen()}", it.isNotEmpty()) }
    }

    private val twice = Regex("[“«„]\\s*[“«„]")

    @Test
    fun v1_181_aVoicesNameIsQuotedOnce() {
        val lines = quotedSound("목소리")
        assertEquals("quoted twice", emptyList<String>(), lines.map { it.substringAfter("« ") }.filter { twice.containsMatchIn(it) })
    }

    @Test
    fun controlV1_181_aHornsNameIsQuotedOnce() {
        val lines = quotedSound("에어혼")
        assertEquals("quoted twice", emptyList<String>(), lines.map { it.substringAfter("« ") }.filter { twice.containsMatchIn(it) })
    }
}
