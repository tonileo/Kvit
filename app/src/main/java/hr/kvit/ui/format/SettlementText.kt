package hr.kvit.ui.format

import hr.kvit.ui.groupdetail.TransferItem
import java.util.Locale

fun buildSettlementText(
    groupName: String,
    currency: String,
    transfers: List<TransferItem>,
    locale: Locale = Locale.getDefault(),
): String {
    val header = "Obračun – $groupName"
    if (transfers.isEmpty()) return "$header\nSvi su kvit."
    val lines = transfers.map {
        "${it.fromName} → ${it.toName}: ${formatMoney(it.amountCents, currency, locale)}"
    }
    return (listOf(header) + lines).joinToString("\n")
}
