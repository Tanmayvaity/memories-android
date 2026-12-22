package com.example.memories.core.util

import androidx.compose.ui.graphics.Color
import com.example.memories.core.domain.model.DEFAULT_TAG_COLOR
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorUtilTest {

    @Test
    fun hexSurvivesARoundTrip() {
        listOf("#B4542A", "#000000", "#00000F", "#FFFFFF").forEach {
            assertEquals(it, it.toTagColor().toHexString())
        }
    }

    @Test
    fun toHexString_dropsAlpha() {
        assertEquals("#3F6B4A", Color(0x803F6B4A).toHexString())
    }

    @Test
    fun toTagColor_fallsBackToTheDefaultWhenInvalid() {
        listOf("", "red", "#FFF", "#GGGGGG", "#FF112233").forEach {
            assertEquals(DEFAULT_TAG_COLOR.toTagColor(), it.toTagColor())
        }
    }
}
