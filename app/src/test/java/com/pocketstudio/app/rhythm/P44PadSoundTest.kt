package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** S-n9-4: « Mon fichier « Low tom » ne coche pas la tuile « Tom grave » de l'appli. », on the pad's sheet. */
@RunWith(RobolectricTestRunner::class)
class P44PadSoundTest {
    private val list = listOf("Rim · Kit", "Tom grave · Kit", "Cloche · Kit")

    private fun on(sound: String): PadSheetUi = padSheetUi(
        Project().let { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", sound)) else l })) }, 0, list,
    )

    @Before
    fun english() { I18n.lang = Lang.EN }

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun myFileNamedLikeTheTranslationTicksNothing() {
        assertEquals("control: the app's words", "Low tom", tr("Tom grave"))
        assertEquals(-1, on("Low tom").current)
    }

    @Test
    fun control_theSoundOfTheAppIsTicked() {
        assertEquals(1, on(DefaultNames.ofLibrary("Tom grave")).current)
        assertEquals(1, on("Tom grave").current)
        I18n.lang = Lang.FR
        assertEquals(1, on(DefaultNames.ofLibrary("Tom grave")).current)
    }
}
