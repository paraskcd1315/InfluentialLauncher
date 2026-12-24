// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome

import com.paraskcd.influentiallauncher.tvhome.application.HeldKeyPace
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeldKeyPaceTest {
    private val pace = HeldKeyPace()

    @Test
    fun aTapWhoseReleaseComesLateMovesOnce() {
        assertTrue(pace.accepts(0, downAt = 1000, eventAt = 1000, now = 1010))
        listOf(1400L, 1450L, 1500L, 1550L, 1600L).forEachIndexed { index, at ->
            assertFalse(pace.accepts(index + 1, downAt = 1000, eventAt = at, now = at + 5))
        }
    }

    @Test
    fun aRealHoldRepeatsAtASteadyPace() {
        pace.accepts(0, downAt = 1000, eventAt = 1000, now = 1000)

        assertTrue(pace.accepts(8, downAt = 1000, eventAt = 1700, now = 1700))
        assertFalse(pace.accepts(9, downAt = 1000, eventAt = 1750, now = 1750))
        assertTrue(pace.accepts(11, downAt = 1000, eventAt = 1850, now = 1850))
    }

    @Test
    fun repeatsThatWaitedBehindASlowFrameAreDropped() {
        pace.accepts(0, downAt = 1000, eventAt = 1000, now = 1000)

        assertFalse(pace.accepts(9, downAt = 1000, eventAt = 1800, now = 2400))
    }

    @Test
    fun everyNewPressMoves() {
        assertTrue(pace.accepts(0, downAt = 1000, eventAt = 1000, now = 1000))
        assertTrue(pace.accepts(0, downAt = 1080, eventAt = 1080, now = 1700))
    }
}
