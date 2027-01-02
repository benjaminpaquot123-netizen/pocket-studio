package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Lot REP-ASSISTANT, REV-L1209: the model's list of the kit's voices and the pads' names never drift apart. */
class RepAssistantKitVoicesTest {
    @Before
    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun theModelNamesTheKitsVoicesAsThePadsDo() = assertEquals(DrumKitInfo.names, DefaultNames.KIT_VOICES.toList())
}
