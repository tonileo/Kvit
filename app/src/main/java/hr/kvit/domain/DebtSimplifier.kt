package hr.kvit.domain

data class Transfer(
    val fromMemberId: Long,
    val toMemberId: Long,
    val amountCents: Long
)

fun simplifyDebts(balances: Map<Long, Long>): List<Transfer> {
    require(balances.values.sum() == 0L) { "Zbroj bilanci mora biti 0" }

    val debtors = balances.filterValues { it < 0 }
        .mapValues { -it.value }
        .toMutableMap()
    val creditors = balances.filterValues { it > 0 }.toMutableMap()

    val transfers = mutableListOf<Transfer>()

    while (debtors.isNotEmpty() && creditors.isNotEmpty()) {
        val debtor = debtors.entries.sortedWith(compareByDescending<Map.Entry<Long, Long>> { it.value }.thenBy { it.key }).first()
        val creditor = creditors.entries.sortedWith(compareByDescending<Map.Entry<Long, Long>> { it.value }.thenBy { it.key }).first()

        val amount = minOf(debtor.value, creditor.value)
        transfers += Transfer(debtor.key, creditor.key, amount)

        val debtorLeft = debtor.value - amount
        val creditorLeft = creditor.value - amount

        if (debtorLeft == 0L) debtors.remove(debtor.key) else debtors[debtor.key] = debtorLeft
        if (creditorLeft == 0L) creditors.remove(creditor.key) else creditors[creditor.key] = creditorLeft
    }

    return transfers
}
