package hr.kvit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtSimplifierTest {

    @Test
    fun allSquare_noTransfers() {
        assertTrue(simplifyDebts(mapOf(1L to 0L, 2L to 0L, 3L to 0L)).isEmpty())
    }

    @Test
    fun onePaysForAll_othersPayHim() {
        val result = simplifyDebts(mapOf(1L to 6000L, 2L to -3000L, 3L to -3000L))
        assertEquals(
            listOf(Transfer(2, 1, 3000), Transfer(3, 1, 3000)),
            result
        )
    }

    @Test
    fun largestDebtorPaysLargestCreditor() {
        val result = simplifyDebts(mapOf(1L to 500L, 2L to 300L, 3L to -600L, 4L to -200L))
        assertEquals(
            listOf(Transfer(3, 1, 500), Transfer(4, 2, 200), Transfer(3, 2, 100)),
            result
        )
    }

    @Test
    fun atMostNMinusOneTransfers_andAllSettled() {
        val balances = mapOf(1L to 1234L, 2L to -500L, 3L to 77L, 4L to -811L, 5L to 1L, 6L to -1L)
        val result = simplifyDebts(balances)
        assertTrue(result.size <= balances.size - 1)

        val net = balances.toMutableMap()
        for (t in result) {
            net[t.fromMemberId] = net.getValue(t.fromMemberId) + t.amountCents
            net[t.toMemberId] = net.getValue(t.toMemberId) - t.amountCents
        }
        assertTrue(net.values.all { it == 0L })
    }

    @Test
    fun transfersArePositive() {
        val result = simplifyDebts(mapOf(1L to 100L, 2L to -100L))
        assertEquals(listOf(Transfer(2, 1, 100)), result)
    }

    @Test(expected = IllegalArgumentException::class)
    fun nonZeroSum_throws() {
        simplifyDebts(mapOf(1L to 100L, 2L to -50L))
    }
}
