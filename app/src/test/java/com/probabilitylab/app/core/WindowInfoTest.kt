package com.probabilitylab.app.core

import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.core.window.dashboardColumns
import com.probabilitylab.app.core.window.navigationRailWidth
import com.probabilitylab.app.core.window.widthClassFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowInfoTest {

    @Test
    fun phoneWidthsAreCompact() {
        assertEquals(WindowWidthClass.COMPACT, widthClassFor(320.dp))
        assertEquals(WindowWidthClass.COMPACT, widthClassFor(599.dp))
    }

    @Test
    fun eightInchTabletPortraitIsMedium() {
        assertEquals(WindowWidthClass.MEDIUM, widthClassFor(600.dp))
        assertEquals(WindowWidthClass.MEDIUM, widthClassFor(800.dp))
    }

    @Test
    fun tenInchAndLargerTabletsAreExpanded() {
        assertEquals(WindowWidthClass.EXPANDED, widthClassFor(840.dp))
        assertEquals(WindowWidthClass.EXPANDED, widthClassFor(1280.dp))
    }

    @Test
    fun landscapeRotationChangesWidthClass() {
        val portrait = widthClassFor(360.dp)
        val landscape = widthClassFor(800.dp)
        assertTrue(portrait == WindowWidthClass.COMPACT)
        assertFalse(landscape == WindowWidthClass.COMPACT)
    }

    @Test
    fun dashboardColumnsAdaptToWidth() {
        assertEquals(1, dashboardColumns(360.dp))
        assertEquals(2, dashboardColumns(700.dp))
        assertEquals(2, dashboardColumns(1100.dp))
    }

    @Test
    fun navigationRailExpandsOnLargeWindows() {
        assertEquals(80.dp, navigationRailWidth(700.dp))
        assertEquals(220.dp, navigationRailWidth(1000.dp))
    }
}
