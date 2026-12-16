package hr.kvit.domain

import hr.kvit.data.local.relation.ExpenseWithShares

fun calculateBalances(
    memberIds: List<Long>,
    expenses: List<ExpenseWithShares>
): Map<Long, Long> {
    val balances = memberIds.associateWith { 0L }.toMutableMap()

    for (item in expenses) {
        val payerId = item.expense.paidByMemberId
        balances[payerId] = (balances[payerId] ?: 0L) + item.expense.amountCents
        for (share in item.shares) {
            balances[share.memberId] = (balances[share.memberId] ?: 0L) - share.shareCents
        }
    }

    return balances
}
