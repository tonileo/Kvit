package hr.kvit.domain

import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.ExpenseShareEntity
import hr.kvit.data.local.relation.ExpenseWithShares
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {

    private fun expense(payer: Long, amount: Long, shares: Map<Long, Long>) =
        ExpenseWithShares(
            expense = ExpenseEntity(
                groupId = 1, description = "t", amountCents = amount,
                paidByMemberId = payer, date = 0
            ),
            shares = shares.map { (m, s) -> ExpenseShareEntity(expenseId = 0, memberId = m, shareCents = s) }
        )

    @Test
    fun onePaysForAll() {
        val shares = splitEqually(9000, listOf(1, 2, 3), 1)
        val balances = calculateBalances(listOf(1, 2, 3), listOf(expense(1, 9000, shares)))
        assertEquals(mapOf(1L to 6000L, 2L to -3000L, 3L to -3000L), balances)
    }

    @Test
    fun unequalSplit() {
        val balances = calculateBalances(
            listOf(1, 2),
            listOf(expense(1, 1000, mapOf(1L to 700L, 2L to 300L)))
        )
        assertEquals(mapOf(1L to 300L, 2L to -300L), balances)
    }

    @Test
    fun everyoneSquare_whenPayingEqualAmountsForEachOther() {
        val balances = calculateBalances(
            listOf(1, 2),
            listOf(
                expense(1, 1000, mapOf(1L to 500L, 2L to 500L)),
                expense(2, 1000, mapOf(1L to 500L, 2L to 500L))
            )
        )
        assertEquals(mapOf(1L to 0L, 2L to 0L), balances)
    }

    @Test
    fun balancesSumToZero_withRemainder() {
        val shares = splitEqually(10000, listOf(1, 2, 3), 1)
        val balances = calculateBalances(listOf(1, 2, 3), listOf(expense(1, 10000, shares)))
        assertEquals(0L, balances.values.sum())
    }

    @Test
    fun noExpenses_allZero() {
        assertEquals(mapOf(1L to 0L, 2L to 0L), calculateBalances(listOf(1, 2), emptyList()))
    }
}
