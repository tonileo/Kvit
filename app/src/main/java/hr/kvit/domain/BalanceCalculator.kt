package hr.kvit.domain

import hr.kvit.data.local.entity.PaidTransferEntity
import hr.kvit.data.local.relation.ExpenseWithShares

fun calculateBalances(
    memberIds: List<Long>,
    expenses: List<ExpenseWithShares>,
    payments: List<PaidTransferEntity> = emptyList()
): Map<Long, Long> {
    val balances = memberIds.associateWith { 0L }.toMutableMap()

    for (item in expenses) {
        val payerId = item.expense.paidByMemberId
        balances[payerId] = (balances[payerId] ?: 0L) + item.expense.amountCents
        for (share in item.shares) {
            balances[share.memberId] = (balances[share.memberId] ?: 0L) - share.shareCents
        }
    }

    for (payment in payments) {
        balances[payment.fromMemberId] = (balances[payment.fromMemberId] ?: 0L) + payment.amountCents
        balances[payment.toMemberId] = (balances[payment.toMemberId] ?: 0L) - payment.amountCents
    }

    return balances
}
