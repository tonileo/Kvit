package hr.kvit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitCalculatorTest {

    @Test
    fun equalSplit_evenlyDivisible() {
        val result = splitEqually(9000, listOf(1, 2, 3), payerId = 1)
        assertEquals(mapOf(1L to 3000L, 2L to 3000L, 3L to 3000L), result)
    }

    @Test
    fun equalSplit_remainderGoesToPayer() {
        val result = splitEqually(10000, listOf(1, 2, 3), payerId = 2)
        assertEquals(mapOf(1L to 3333L, 2L to 3334L, 3L to 3333L), result)
        assertEquals(10000L, result.values.sum())
    }

    @Test
    fun equalSplit_payerNotInSplit_remainderGoesToFirst() {
        val result = splitEqually(10000, listOf(1, 2, 3), payerId = 9)
        assertEquals(3334L, result[1])
        assertEquals(10000L, result.values.sum())
    }

    @Test(expected = IllegalArgumentException::class)
    fun equalSplit_emptyMembers_throws() {
        splitEqually(100, emptyList(), payerId = 1)
    }

    @Test
    fun manualSplit_validWhenSumMatches() {
        assertTrue(isValidManualSplit(1000, mapOf(1L to 600L, 2L to 400L)))
    }

    @Test
    fun manualSplit_invalidWhenSumDiffers() {
        assertFalse(isValidManualSplit(1000, mapOf(1L to 600L, 2L to 300L)))
    }

    @Test
    fun manualSplit_invalidWithNegativeShare() {
        assertFalse(isValidManualSplit(1000, mapOf(1L to 1200L, 2L to -200L)))
    }
}
