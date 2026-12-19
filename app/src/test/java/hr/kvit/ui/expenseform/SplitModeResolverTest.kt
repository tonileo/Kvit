package hr.kvit.ui.expenseform

import org.junit.Assert.assertEquals
import org.junit.Test

class SplitModeResolverTest {

    @Test
    fun equalShares_resolveToEqual() {
        val shares = mapOf(1L to 3333L, 2L to 3333L, 3L to 3334L)
        assertEquals(SplitMode.EQUAL, resolveSplitMode(10000L, 3L, shares))
    }

    @Test
    fun remainderOnOtherMember_resolvesToManual() {
        val shares = mapOf(1L to 3334L, 2L to 3333L, 3L to 3333L)
        assertEquals(SplitMode.MANUAL, resolveSplitMode(10000L, 3L, shares))
    }

    @Test
    fun unevenShares_resolveToManual() {
        val shares = mapOf(1L to 7000L, 2L to 3000L)
        assertEquals(SplitMode.MANUAL, resolveSplitMode(10000L, 1L, shares))
    }

    @Test
    fun noShares_resolveToEqual() {
        assertEquals(SplitMode.EQUAL, resolveSplitMode(10000L, 1L, emptyMap()))
    }
}
