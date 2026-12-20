package hr.kvit.ui.format

import java.math.BigDecimal
import java.util.Locale

fun formatMoney(cents: Long, currency: String, locale: Locale = Locale.getDefault()): String {
    val value = BigDecimal(cents).movePointLeft(2)
    return "${String.format(locale, "%,.2f", value)} $currency".trim()
}
