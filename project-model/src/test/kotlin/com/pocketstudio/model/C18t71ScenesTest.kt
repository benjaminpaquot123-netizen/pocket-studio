package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideChange
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-71, the parts: a new one's length, the « Fill » copies, what counts as an edit, « Drop 808 » (C18-rythme-174, 325, 409). */
class C18t71ScenesTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun Project.saved() = ProjectJson.decode(ProjectJson.encode(this))

    // --- C18-rythme-174

    private fun oneBar(beats: Int): Project {
        val first = Project().addTrack()!!.sanitized().withBeatsPerBar(beats)
        assertEquals("control: the first part is one bar", first.stepsPerBar, first.sceneSteps(0))
        return first.copy(drums = first.drums.toggle(0, 0)).sanitized()
    }

    @Test
    fun aNewEmptyPartIsOneBarInEveryMetre() {
        for (beats in Project.MIN_BEATS..Project.MAX_BEATS) {
            val p = oneBar(beats).switchScene(2)
            val bar = beats * 4
            assertEquals("the drums' loop in $beats/4", bar, p.drums.steps)
            assertEquals("the part shown in $beats/4", bar, p.sceneSteps(2))
            assertEquals("the one skipped in $beats/4", bar, p.sceneSteps(1))
        }
    }

    @Test
    fun aPartMovedOrCopiedFarLeavesPartsOfOneBar() {
        val p = oneBar(3)
        assertEquals(listOf(12, 12, 12, 12), p.moveScene(0, 3).let { q -> List(4) { q.sceneSteps(it) } })
        assertEquals(12, p.moveScene(0, 3, replace = true).sceneSteps(0))
        assertEquals(listOf(12, 12, 12, 12), p.copySceneTo(3).let { q -> List(4) { q.sceneSteps(it) } })
    }

    /** In 3/4 too, a slot only tapped is taken away again ([syncScenes]); so is one an older version left at 16 steps. */
    @Test
    fun aSlotOnlyTappedStillGoesInThreeFour() {
        assertEquals(1, oneBar(3).switchScene(4).switchScene(0).allScenes.size)
        val old = oneBar(3).let { it.copy(scenes = listOf(it.currentSceneContent(), Scene("B"))) }
        assertEquals(1, old.sanitized().allScenes.size)
    }

    @Test
    fun control_aNewPartInFourFourIsAsBefore() {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().switchScene(1)
        assertEquals(Scene("B").copy(acid = p.allScenes[1].acid), p.allScenes[1])
        assertEquals(16, p.drums.steps)
    }

    // --- C18-rythme-409

    /** A 4-bar part, kick on 1, snares on steps 4 and 12, « Fill à la fin » (Toms). */
    private fun withFill(): Project = Project(drums = DrumPattern().toggle(0, 0).toggle(2, 4).toggle(2, 12)).sanitized()
        .copy(song = listOf(SongPart(0, 4))).sanitized()
        .fillAtEnd(0, null).sanitized()

    private fun Project.heard(part: Int = song.lastIndex) = allScenes[song[part].sceneFor(SongPart.DRUMS)].drums
    private fun Project.tap(lane: Int, step: Int) = copy(drums = drums.toggle(lane, step)).sanitized()

    /** The snare the fill leaves out, removed from the part then put back. */
    @Test
    fun aHitRemovedThenPutBackLeavesTheFillAsItWas() {
        val p = withFill()
        assertNull("the fill leaves the snare out", p.heard().lanes[2].hits[12])
        val off = p.tap(2, 12)
        assertEquals("the snare removed leaves the fill alone", p.heard(), off.heard())
        val back = off.saved().tap(2, 12)
        assertEquals("the part is as before", p.drums, back.drums)
        assertEquals("so is its fill", p.heard(), back.heard())
    }

    /** Several edits on that step, another strength among them: the fill keeps its own silence. */
    @Test
    fun theFillsOwnSilenceOutlastsSeveralEdits() {
        val p = withFill()
        val q = p.tap(2, 12).tap(2, 12).tap(2, 12).let { it.copy(drums = it.drums.toggle(2, 12, 0.4f)).sanitized() }
        assertEquals(p.heard(), q.heard())
    }

    @Test
    fun control_aHitTheFillSharesFollowsThePart() {
        val p = withFill()
        assertNotNull(p.heard().lanes[0].hits[0])
        assertNull(p.tap(0, 0).heard().lanes[0].hits[0])
        assertEquals("and comes back with it", p.heard(), p.tap(0, 0).tap(0, 0).heard())
    }

    /** A pad written in the part where both were empty goes to the fill, taken away and put back too. */
    @Test
    fun control_aNewHitReachesTheFillEachTime() {
        val p = withFill()
        val on = p.tap(5, 0)
        assertNotNull(on.heard().lanes[5].hits[0])
        assertNull(on.tap(5, 0).heard().lanes[5].hits[0])
        assertNotNull(on.tap(5, 0).tap(5, 0).heard().lanes[5].hits[0])
    }

    @Test
    fun aProjectWithAFillIsReadUnchangedAndReadBackTheSame() {
        val p = withFill()
        val text = ProjectJson.encode(p)
        assertFalse(text, "ownHits" in text)
        assertEquals(p, ProjectJson.decode(text))
        val off = p.tap(2, 12)
        assertEquals(off, off.saved())
        assertEquals(ProjectJson.encode(off), ProjectJson.encode(off.saved()))
    }

    // --- C18-rythme-174, the other ways to a new part

    /** The Live grid: a cell copied below the last brick makes the bricks up to it. */
    @Test
    fun aBrickAddedByTheLiveGridIsOneBarInEveryMetre() {
        for (beats in Project.MIN_BEATS..Project.MAX_BEATS) {
            val p = oneBar(beats).withCopiedCell(SongPart.DRUMS, 0, SongPart.DRUMS, 2)!!
            assertEquals("the brick filled in $beats/4", beats * 4, p.sceneSteps(2))
            assertEquals("the one skipped in $beats/4", beats * 4, p.sceneSteps(1))
        }
    }

    /** The Guide: a part it made, taken back, is an empty one of a bar. */
    @Test
    fun aPartTheGuideTakesBackIsOneBarInEveryMetre() {
        for (beats in Project.MIN_BEATS..Project.MAX_BEATS) {
            val made = oneBar(beats).switchScene(1).let { it.copy(drums = it.drums.toggle(3, 0)) }
                .switchScene(2).let { it.copy(drums = it.drums.toggle(4, 0)) }.switchScene(0).syncScenes()
            val change = GuideChange("master", GuideChange.PART, "scene:1", null, Json.encodeToJsonElement(Scene.serializer(), made.allScenes[1]), id = "c1")
            val back = GuideActions.revert(made.copy(guide = made.guide.copy(history = listOf(change))), "c1", 2L)
            assertTrue("control: taken back in $beats/4", back.allScenes[1].isEmpty)
            assertEquals("the part taken back in $beats/4", beats * 4, back.sceneSteps(1))
        }
    }

    // --- C18-rythme-325

    private fun hats() = Project(drums = DrumPattern().toggle(2, 0).toggle(2, 4))

    @Test
    fun aPadsOwnLoopIsAnEditOfTheSceneShown() {
        val p = hats()
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.withLaneLength(2, 12))))
    }

    @Test
    fun control_aHitAndThePatternsLengthAreEditsOfTheSceneShown() {
        val p = hats()
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.toggle(0, 4))))
        assertTrue(editedShownScene(p, p.copy(drums = p.drums.withSteps(32))))
        assertFalse(editedShownScene(p, p.copy(tempoBpm = p.tempoBpm + 10)))
        assertFalse(editedShownScene(p, p.copy(drums = p.drums.withPadPan(2, 0.5f))))
    }

    // --- « Drop 808 »

    @Test
    fun the808LayersNameIsReadInTheAppsLanguage() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            for (s in Scene.SECTIONS + Scene.DRUM_LABELS) {
                assertEquals("$lang", "${Scene.sectionName(s)} 808", Scene.shownLabel("$s 808"))
                if (s !in Scene.DRUM_LABELS) assertEquals("$lang", "${Scene.sectionName(s)} 2 808", Scene.shownLabel("$s 2 808"))
            }
            assertEquals("$lang", "${tr("Drop")} B 808", Scene.shownLabel("Drop B 808"))
        }
    }

    /** A name of the user's own is never translated, ending in 808 or not. */
    @Test
    fun aNameTypedByTheUserStaysAsItIs() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            listOf("Mon refrain 808", "Refrain sale 808", "808", "Ma Montée", "Couplet 808 808").forEach { assertEquals("$lang", it, Scene.shownLabel(it)) }
        }
    }
}
