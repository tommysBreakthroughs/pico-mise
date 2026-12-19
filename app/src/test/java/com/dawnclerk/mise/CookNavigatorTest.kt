package com.dawnclerk.mise

import com.dawnclerk.mise.logic.CookNavigator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CookNavigatorTest {

    @Test
    fun nextNeverPassesTheLastStep() {
        assertEquals(1, CookNavigator.next(0, 5))
        assertEquals(4, CookNavigator.next(3, 5))
        assertEquals(4, CookNavigator.next(4, 5))
        assertEquals(0, CookNavigator.next(0, 0))
    }

    @Test
    fun previousNeverGoesBelowZero() {
        assertEquals(0, CookNavigator.previous(0))
        assertEquals(3, CookNavigator.previous(4))
    }

    @Test
    fun lastStepIsDetectedCorrectly() {
        assertFalse(CookNavigator.isLast(3, 5))
        assertTrue(CookNavigator.isLast(4, 5))
        assertFalse(CookNavigator.isLast(0, 0))
    }

    @Test
    fun clampProtectsAgainstStaleStepIndices() {
        assertEquals(0, CookNavigator.clamp(-4, 5))
        assertEquals(4, CookNavigator.clamp(99, 5))
        assertEquals(2, CookNavigator.clamp(2, 5))
        assertEquals(0, CookNavigator.clamp(2, 0))
    }
}
