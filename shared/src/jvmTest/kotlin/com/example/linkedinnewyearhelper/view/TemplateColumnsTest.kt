package com.example.linkedinnewyearhelper.view

import androidx.compose.ui.unit.dp
import com.example.linkedinnewyearhelper.view.view.connections.sideBySide
import com.example.linkedinnewyearhelper.view.view.connections.templateColumnWidth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TemplateColumnsTest {
    @Test
    fun `EN and FR sit side by side from 112 dp, the table is compact below`() {
        assertTrue(sideBySide(112.dp))
        assertFalse(sideBySide(111.dp))
        assertFalse(sideBySide(111.9.dp))
    }

    @Test
    fun `template columns share what the 280 dp Connection column leaves, clamped to 56 to 180 dp`() {
        assertEquals(112.dp, templateColumnWidth(280.dp + 336.dp, 3))
        assertEquals(180.dp, templateColumnWidth(1000.dp, 1))
        assertEquals(56.dp, templateColumnWidth(800.dp, 10)) // 52 dp before the clamp
        assertEquals(59.2.dp, templateColumnWidth(872.dp, 10))
        assertEquals(0.dp, templateColumnWidth(872.dp, 0))
    }
}
