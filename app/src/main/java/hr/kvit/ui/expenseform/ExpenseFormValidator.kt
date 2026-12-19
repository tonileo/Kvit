package hr.kvit.ui.expenseform

import hr.kvit.domain.isValidManualSplit
import java.math.BigDecimal

data class ExpenseFormErrors(
    val description: String? = null,
    val amount: String? = null,
    val participants: String? = null,
    val manualShares: String? = null,
) {
    val hasErrors: Boolean
        get() = description != null || amount != null || participants != null || manualShares != null
}

fun parseAmountToCents(input: String): Long? {
    val amount = input.trim().replace(',', '.').toBigDecimalOrNull() ?: return null
    if (amount.stripTrailingZeros().scale() > 2) return null
    return try {
        amount.movePointRight(2).longValueExact()
    } catch (e: ArithmeticException) {
        null
    }
}

fun formatCents(cents: Long): String {
    val value = BigDecimal(cents).movePointLeft(2)
    return String.format(java.util.Locale.getDefault(), "%.2f", value)
}

fun validateExpenseForm(state: ExpenseFormUiState): ExpenseFormErrors {
    val amountCents = parseAmountToCents(state.amountInput)

    val descriptionError = if (state.description.isBlank()) "Unesi opis troška" else null

    val amountError = when {
        state.amountInput.isBlank() -> "Unesi iznos"
        amountCents == null -> "Iznos nije ispravan (najviše 2 decimale)"
        amountCents <= 0 -> "Iznos mora biti veći od 0"
        else -> null
    }

    val participantsError = if (state.participantIds.isEmpty()) "Odaberi barem jednog člana" else null

    val manualError = if (
        state.splitMode == SplitMode.MANUAL &&
        amountError == null &&
        participantsError == null
    ) {
        validateManualShares(state, amountCents!!)
    } else {
        null
    }

    return ExpenseFormErrors(
        description = descriptionError,
        amount = amountError,
        participants = participantsError,
        manualShares = manualError,
    )
}

private fun validateManualShares(state: ExpenseFormUiState, amountCents: Long): String? {
    val shares = state.participantIds.associateWith { id ->
        val input = state.manualShareInputs[id].orEmpty()
        if (input.isBlank()) 0L else parseAmountToCents(input) ?: return "Neispravan iznos udjela"
    }
    if (isValidManualSplit(amountCents, shares)) return null
    val diff = amountCents - shares.values.sum()
    return if (diff > 0) {
        "Nedostaje ${formatCents(diff)} do ukupnog iznosa"
    } else {
        "Udjeli premašuju iznos za ${formatCents(-diff)}"
    }
}
