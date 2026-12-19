package hr.kvit.ui.expenseform

import hr.kvit.domain.splitEqually

fun resolveSplitMode(amountCents: Long, payerId: Long, shares: Map<Long, Long>): SplitMode {
    if (shares.isEmpty()) return SplitMode.EQUAL
    val equal = splitEqually(amountCents, shares.keys.toList(), payerId)
    return if (equal == shares) SplitMode.EQUAL else SplitMode.MANUAL
}
