package com.appdimens.dynamic.core

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResizeMathTest {

    /** Every candidate is `min + i * step`; a running Float sum drifts away from it. */
    @Test
    fun longRangesDoNotDrift() {
        for ((lo, step) in listOf(10f to 0.1f, 8f to 0.3f, 12f to 0.7f, 0f to 1.1f)) {
            val hi = (lo + 4000 * step.toDouble()).toFloat()
            val steps = buildResizeStepsPx(lo, hi, step)
            for (i in 0 until steps.size - 1) {
                assertEquals("$lo + $i * $step", (lo + i * step.toDouble()).toFloat(), steps[i], 0f)
            }
            assertEquals(hi, steps.last(), 0f)
        }
    }

    @Test
    fun stepsAscendWithinTheRange() {
        for (step in listOf(0.1f, 0.25f, 0.3f, 1f, 7f, 500f)) {
            val steps = buildResizeStepsPx(12f, 200f, step)
            assertEquals(12f, steps.first(), 0f)
            assertEquals(200f, steps.last(), 0f)
            assertTrue((1 until steps.size).all { steps[it] > steps[it - 1] })
        }
    }

    @Test
    fun edgesOfTheRange() {
        assertArrayEquals(floatArrayOf(12f, 15f, 18f, 20f), buildResizeStepsPx(12f, 20f, 3f), 0f)
        assertArrayEquals(floatArrayOf(12f, 16f, 20f), buildResizeStepsPx(20f, 12f, 4f), 0f)
        assertArrayEquals(floatArrayOf(12f), buildResizeStepsPx(12f, 20f, 0f), 0f)
        assertArrayEquals(floatArrayOf(16f), buildResizeStepsPx(16f, 16f, 1f), 0f)
        assertEquals(1, buildResizeStepsPx(Float.NaN, 20f, 1f).size)
        val capped = buildResizeStepsPx(0f, 6000f, 1f)
        assertEquals(4096, capped.size)
        assertEquals(4095f, capped.last(), 0f)
    }
}
